package com.example.agencyos.presentation

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.core.database.AgencyOSDatabase
import com.example.agencyos.core.preferences.PreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchResult(
    val type: String, // CLIENT, PROJECT, TASK, INVOICE, PAYMENT, SERVICE, PACKAGE, CREDENTIAL
    val id: Long,
    val title: String,
    val subtitle: String
)

data class DashboardAlert(
    val id: String,
    val type: String, // DEADLINE, PAYMENT, FOLLOWUP, RENEWAL
    val title: String,
    val message: String,
    val timestamp: Long
)

enum class UserRole {
    SUPER_ADMIN, ADMIN, SALES, ACCOUNTS, PM
}

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AgencyOSDatabase,
    private val preferences: PreferenceRepository
) : ViewModel() {

    private val TAG = "MainViewModel"

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    // Role simulation
    private val _simulatedRole = MutableStateFlow(UserRole.SUPER_ADMIN)
    val simulatedRole = _simulatedRole.asStateFlow()

    // Alerts
    private val _alerts = MutableStateFlow<List<DashboardAlert>>(emptyList())
    val alerts = _alerts.asStateFlow()

    // Preferences
    val darkModeEnabled = preferences.darkModeEnabled
    val languageLocale = preferences.languageLocale
    val currency = preferences.currency
    val dateFormat = preferences.dateFormat
    val invoicePrefix = preferences.invoicePrefix
    val invoiceTaxRate = preferences.invoiceTaxRate
    val biometricsEnabled = preferences.biometricsEnabled
    val passcodeEnabled = preferences.passcodeEnabled

    val notifyTasks = preferences.notifyTasks
    val notifyPayments = preferences.notifyPayments
    val notifyFollowups = preferences.notifyFollowups
    val notifyRenewals = preferences.notifyRenewals

    init {
        viewModelScope.launch {
            searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    executeSearch(query)
                }
        }
        loadAlerts()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSimulatedRole(role: UserRole) {
        _simulatedRole.value = role
        loadAlerts() // Re-filter or update alerts if needed
    }

    // Role-based Access Check
    fun hasAccess(permission: String): Boolean {
        val role = _simulatedRole.value
        return when (permission) {
            "VIEW_FINANCE", "MANAGE_INVOICES", "VIEW_LEDGER" -> {
                role == UserRole.SUPER_ADMIN || role == UserRole.ADMIN || role == UserRole.ACCOUNTS
            }
            "MANAGE_CRM", "VIEW_LEADS" -> {
                role == UserRole.SUPER_ADMIN || role == UserRole.ADMIN || role == UserRole.SALES
            }
            "MANAGE_PROJECTS", "TRACK_TIME" -> {
                role == UserRole.SUPER_ADMIN || role == UserRole.ADMIN || role == UserRole.PM
            }
            "SYSTEM_SETTINGS", "BACKUP_RESTORE" -> {
                role == UserRole.SUPER_ADMIN || role == UserRole.ADMIN
            }
            else -> true
        }
    }

    private fun executeSearch(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            try {
                val dbHelper = database.openHelper.writableDatabase
                val q = "%$query%"
                val sql = """
                    SELECT 'CLIENT' as type, id, name as title, email as subtitle FROM clients WHERE name LIKE ? OR email LIKE ?
                    UNION ALL
                    SELECT 'PROJECT' as type, id, name as title, status as subtitle FROM projects WHERE name LIKE ?
                    UNION ALL
                    SELECT 'TASK' as type, id, name as title, status as subtitle FROM tasks WHERE name LIKE ? OR description LIKE ?
                    UNION ALL
                    SELECT 'INVOICE' as type, id, invoice_number as title, status as subtitle FROM invoices WHERE invoice_number LIKE ?
                    UNION ALL
                    SELECT 'PAYMENT' as type, id, reference_number as title, payment_method as subtitle FROM payments WHERE reference_number LIKE ?
                    UNION ALL
                    SELECT 'SERVICE' as type, id, name as title, description as subtitle FROM services WHERE name LIKE ?
                    UNION ALL
                    SELECT 'PACKAGE' as type, id, name as title, description as subtitle FROM packages WHERE name LIKE ?
                    UNION ALL
                    SELECT 'CREDENTIAL' as type, id, label as title, 'Encrypted Key' as subtitle FROM credentials WHERE label LIKE ?
                """.trimIndent()

                val args = arrayOf(q, q, q, q, q, q, q, q, q, q)
                val cursor = dbHelper.query(sql, args)
                val list = mutableListOf<SearchResult>()
                cursor.use { c ->
                    while (c.moveToNext()) {
                        val typeStr = c.getString(c.getColumnIndexOrThrow("type"))
                        val idVal = c.getLong(c.getColumnIndexOrThrow("id"))
                        val titleVal = c.getString(c.getColumnIndexOrThrow("title"))
                        val subtitleVal = c.getString(c.getColumnIndexOrThrow("subtitle")) ?: ""
                        list.add(SearchResult(typeStr, idVal, titleVal, subtitleVal))
                    }
                }
                _searchResults.value = list
            } catch (e: Exception) {
                Log.e(TAG, "Global search query failed", e)
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun loadAlerts() {
        viewModelScope.launch {
            val dbHelper = database.openHelper.writableDatabase
            val list = mutableListOf<DashboardAlert>()
            val now = System.currentTimeMillis()

            // 1. Task Deadlines (due within 3 days or overdue)
            if (preferences.notifyTasks.first()) {
                try {
                    val cursor = dbHelper.query("SELECT id, name, due_date FROM tasks WHERE status != 'COMPLETED' AND due_date IS NOT NULL")
                    cursor.use { c ->
                        while (c.moveToNext()) {
                            val id = c.getLong(c.getColumnIndexOrThrow("id"))
                            val name = c.getString(c.getColumnIndexOrThrow("name"))
                            val dueDate = c.getLong(c.getColumnIndexOrThrow("due_date"))
                            if (dueDate < now) {
                                list.add(DashboardAlert("task_$id", "DEADLINE", "Task Overdue", "Task \"$name\" is overdue!", dueDate))
                            } else if (dueDate - now < 3 * 24 * 3600 * 1000L) {
                                list.add(DashboardAlert("task_$id", "DEADLINE", "Task Deadline", "Task \"$name\" is due soon.", dueDate))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to load task alert renewals", e)
                }
            }

            // 2. Unpaid Overdue Invoices
            if (preferences.notifyPayments.first()) {
                try {
                    val cursor = dbHelper.query("SELECT id, invoice_number, balance_due, due_date FROM invoices WHERE status != 'PAID' AND balance_due > 0")
                    cursor.use { c ->
                        while (c.moveToNext()) {
                            val id = c.getLong(c.getColumnIndexOrThrow("id"))
                            val invNo = c.getString(c.getColumnIndexOrThrow("invoice_number"))
                            val bal = c.getDouble(c.getColumnIndexOrThrow("balance_due"))
                            val dueDate = c.getLong(c.getColumnIndexOrThrow("due_date"))
                            if (dueDate < now) {
                                list.add(DashboardAlert("inv_$id", "PAYMENT", "Payment Overdue", "Invoice $invNo has INR $bal overdue.", dueDate))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to load invoice alerts", e)
                }
            }

            // 3. Follow-up Reminders (CRM leads)
            if (preferences.notifyFollowups.first()) {
                try {
                    val cursor = dbHelper.query("SELECT id, name, status FROM clients WHERE status = 'LEAD'")
                    cursor.use { c ->
                        while (c.moveToNext()) {
                            val id = c.getLong(c.getColumnIndexOrThrow("id"))
                            val name = c.getString(c.getColumnIndexOrThrow("name"))
                            list.add(DashboardAlert("crm_$id", "FOLLOWUP", "CRM Lead follow-up", "Follow up with lead: $name", now))
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to load crm follow-up alerts", e)
                }
            }

            // 4. Domain & Hosting Expiries (within 30 days)
            if (preferences.notifyRenewals.first()) {
                try {
                    val cursor = dbHelper.query("SELECT id, domain_name, expiry_date FROM domains WHERE expiry_date IS NOT NULL")
                    cursor.use { c ->
                        while (c.moveToNext()) {
                            val id = c.getLong(c.getColumnIndexOrThrow("id"))
                            val domName = c.getString(c.getColumnIndexOrThrow("domain_name"))
                            val exp = c.getLong(c.getColumnIndexOrThrow("expiry_date"))
                            if (exp - now < 30 * 24 * 3600 * 1000L) {
                                list.add(DashboardAlert("dom_$id", "RENEWAL", "Domain Expiration", "Domain $domName expires in less than 30 days.", exp))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to load domain alerts", e)
                }

                try {
                    val cursor = dbHelper.query("SELECT id, provider_name, renewal_date FROM hosting_configs WHERE renewal_date IS NOT NULL")
                    cursor.use { c ->
                        while (c.moveToNext()) {
                            val id = c.getLong(c.getColumnIndexOrThrow("id"))
                            val name = c.getString(c.getColumnIndexOrThrow("provider_name"))
                            val exp = c.getLong(c.getColumnIndexOrThrow("renewal_date"))
                            if (exp - now < 30 * 24 * 3600 * 1000L) {
                                list.add(DashboardAlert("host_$id", "RENEWAL", "Hosting Renewal", "Hosting subscription ($name) is up for renewal.", exp))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to load hosting alerts", e)
                }
            }

            _alerts.value = list
        }
    }

    // Setters for configurations
    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkModeEnabled(enabled) }
    }

    fun updateLanguageLocale(locale: String) {
        viewModelScope.launch { preferences.setLanguageLocale(locale) }
    }

    fun updateCurrency(value: String) {
        viewModelScope.launch { preferences.setCurrency(value) }
    }

    fun updateDateFormat(value: String) {
        viewModelScope.launch { preferences.setDateFormat(value) }
    }

    fun updateInvoicePrefix(value: String) {
        viewModelScope.launch { preferences.setInvoicePrefix(value) }
    }

    fun updateInvoiceTaxRate(value: String) {
        viewModelScope.launch { preferences.setInvoiceTaxRate(value) }
    }

    fun toggleBiometrics(enabled: Boolean) {
        viewModelScope.launch { preferences.setBiometricsEnabled(enabled) }
    }

    fun togglePasscode(enabled: Boolean) {
        viewModelScope.launch { preferences.setPasscodeEnabled(enabled) }
    }

    fun toggleNotifyTasks(enabled: Boolean) {
        viewModelScope.launch { 
            preferences.setNotifyTasks(enabled)
            loadAlerts()
        }
    }

    fun toggleNotifyPayments(enabled: Boolean) {
        viewModelScope.launch { 
            preferences.setNotifyPayments(enabled)
            loadAlerts()
        }
    }

    fun toggleNotifyFollowups(enabled: Boolean) {
        viewModelScope.launch { 
            preferences.setNotifyFollowups(enabled)
            loadAlerts()
        }
    }

    fun toggleNotifyRenewals(enabled: Boolean) {
        viewModelScope.launch { 
            preferences.setNotifyRenewals(enabled)
            loadAlerts()
        }
    }
}

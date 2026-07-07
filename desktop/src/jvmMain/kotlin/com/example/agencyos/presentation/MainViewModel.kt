package com.example.agencyos.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.desktop.DesktopDatabase
import com.example.agencyos.desktop.DesktopStringProvider
import com.example.agencyos.core.preferences.PreferenceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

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

class MainViewModel(
    private val preferences: PreferenceRepository
) : ViewModel() {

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
        viewModelScope.launch {
            languageLocale.collect { locale ->
                DesktopStringProvider.isHindi = (locale == "hi")
            }
        }
        loadAlerts()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSimulatedRole(role: UserRole) {
        _simulatedRole.value = role
        loadAlerts()
    }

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
        _isSearching.value = true
        val list = mutableListOf<SearchResult>()

        // Search Clients
        DesktopDatabase.clients.value.filter { it.name.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true) }
            .forEach { list.add(SearchResult("CLIENT", it.id, it.name, it.email)) }

        // Search Projects
        DesktopDatabase.projects.value.filter { it.name.contains(query, ignoreCase = true) }
            .forEach { list.add(SearchResult("PROJECT", it.id, it.name, it.status)) }

        // Search Tasks
        DesktopDatabase.tasks.value.filter { it.name.contains(query, ignoreCase = true) }
            .forEach { list.add(SearchResult("TASK", it.id, it.name, it.status)) }

        // Search Invoices
        DesktopDatabase.invoices.value.filter { it.invoiceNumber.contains(query, ignoreCase = true) }
            .forEach { list.add(SearchResult("INVOICE", it.id, it.invoiceNumber, it.status)) }

        // Search Credentials
        DesktopDatabase.credentials.value.filter { it.label.contains(query, ignoreCase = true) }
            .forEach { list.add(SearchResult("CREDENTIAL", it.id, it.label, "Secure Key")) }

        _searchResults.value = list
        _isSearching.value = false
    }

    fun loadAlerts() {
        val list = mutableListOf<DashboardAlert>()
        val now = System.currentTimeMillis()

        // Task Deadlines
        DesktopDatabase.tasks.value.forEach { task ->
            task.dueDate?.let { dueDate ->
                if (dueDate < now) {
                    list.add(DashboardAlert("task_${task.id}", "DEADLINE", "Task Overdue", "Task \"${task.name}\" is overdue!", dueDate))
                } else if (dueDate - now < 3 * 24 * 3600 * 1000L) {
                    list.add(DashboardAlert("task_${task.id}", "DEADLINE", "Task Deadline", "Task \"${task.name}\" is due soon.", dueDate))
                }
            }
        }

        // Unpaid Invoices
        DesktopDatabase.invoices.value.filter { it.status != "PAID" }.forEach { inv ->
            list.add(DashboardAlert("inv_${inv.id}", "PAYMENT", "Payment Overdue", "Invoice ${inv.invoiceNumber} has outstanding balance due.", now))
        }

        // CRM Follow-ups
        DesktopDatabase.clients.value.filter { it.stage == LeadStage.LEAD }.forEach { client ->
            list.add(DashboardAlert("crm_${client.id}", "FOLLOWUP", "CRM Lead follow-up", "Follow up with lead: ${client.name}", now))
        }

        _alerts.value = list
    }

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

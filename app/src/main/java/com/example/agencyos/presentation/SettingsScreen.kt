package com.example.agencyos.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateToCompanySettings: () -> Unit,
    onNavigateToBackupRestore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val darkMode by viewModel.darkModeEnabled.collectAsState(initial = false)
    val language by viewModel.languageLocale.collectAsState(initial = "en")
    val currencyVal by viewModel.currency.collectAsState(initial = "INR")
    val dateFormatVal by viewModel.dateFormat.collectAsState(initial = "dd/MM/yyyy")
    val prefixVal by viewModel.invoicePrefix.collectAsState(initial = "INV-")
    val taxRateVal by viewModel.invoiceTaxRate.collectAsState(initial = "18.0")
    val biometrics by viewModel.biometricsEnabled.collectAsState(initial = false)
    val passcode by viewModel.passcodeEnabled.collectAsState(initial = false)
    val simulatedRole by viewModel.simulatedRole.collectAsState()

    val notifyTasksVal by viewModel.notifyTasks.collectAsState(initial = true)
    val notifyPaymentsVal by viewModel.notifyPayments.collectAsState(initial = true)
    val notifyFollowupsVal by viewModel.notifyFollowups.collectAsState(initial = true)
    val notifyRenewalsVal by viewModel.notifyRenewals.collectAsState(initial = true)

    var tempPrefix by remember { mutableStateOf("") }
    var tempTaxRate by remember { mutableStateOf("") }

    LaunchedEffect(prefixVal, taxRateVal) {
        tempPrefix = prefixVal
        tempTaxRate = taxRateVal
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Application Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // 1. Appearance Section
        item {
            SettingsSectionHeader("Appearance")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Dark Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Switch app color palette theme", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = darkMode,
                            onCheckedChange = { viewModel.toggleDarkMode(it) }
                        )
                    }

                    Divider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("App Language", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Select default display language", fontSize = 11.sp, color = Color.Gray)
                        }
                        var showLangDropdown by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { showLangDropdown = true }) {
                                Text(if (language == "hi") "हिन्दी (Hindi)" else "English")
                            }
                            DropdownMenu(expanded = showLangDropdown, onDismissRequest = { showLangDropdown = false }) {
                                DropdownMenuItem(text = { Text("English") }, onClick = { viewModel.updateLanguageLocale("en"); showLangDropdown = false })
                                DropdownMenuItem(text = { Text("हिन्दी (Hindi)") }, onClick = { viewModel.updateLanguageLocale("hi"); showLangDropdown = false })
                            }
                        }
                    }
                }
            }
        }

        // 2. Localization & Formats Section
        item {
            SettingsSectionHeader("Localization & Formats")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Currency Symbol", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Invoicing & Ledger currency base", fontSize = 11.sp, color = Color.Gray)
                        }
                        var showCurrDropdown by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { showCurrDropdown = true }) {
                                Text(currencyVal)
                            }
                            DropdownMenu(expanded = showCurrDropdown, onDismissRequest = { showCurrDropdown = false }) {
                                listOf("INR (₹)", "USD ($)", "EUR (€)", "GBP (£)").forEach { cur ->
                                    DropdownMenuItem(text = { Text(cur) }, onClick = { viewModel.updateCurrency(cur.split(" ")[0]); showCurrDropdown = false })
                                }
                            }
                        }
                    }

                    Divider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Date Format", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Format of logs and reports dates", fontSize = 11.sp, color = Color.Gray)
                        }
                        var showDateDropdown by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { showDateDropdown = true }) {
                                Text(dateFormatVal)
                            }
                            DropdownMenu(expanded = showDateDropdown, onDismissRequest = { showDateDropdown = false }) {
                                listOf("dd/MM/yyyy", "MM/dd/yyyy", "yyyy-MM-dd").forEach { fmt ->
                                    DropdownMenuItem(text = { Text(fmt) }, onClick = { viewModel.updateDateFormat(fmt); showDateDropdown = false })
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Invoice Settings Section
        item {
            SettingsSectionHeader("Invoice Preferences")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = tempPrefix,
                        onValueChange = {
                            tempPrefix = it
                            viewModel.updateInvoicePrefix(it)
                        },
                        label = { Text("Default Invoice Prefix") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = tempTaxRate,
                        onValueChange = {
                            tempTaxRate = it
                            viewModel.updateInvoiceTaxRate(it)
                        },
                        label = { Text("Default GST / Tax Rate (%)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }

        // 4. Role & Permissions Simulation (Role-based access checks)
        item {
            SettingsSectionHeader("Simulated Security Role")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select role to test Access-Control permissions checks", fontSize = 11.sp, color = Color.Gray)
                    
                    var showRoleDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showRoleDropdown = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(simulatedRole.name)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }
                        DropdownMenu(expanded = showRoleDropdown, onDismissRequest = { showRoleDropdown = false }) {
                            UserRole.values().forEach { role ->
                                DropdownMenuItem(
                                    text = { Text(role.name) },
                                    onClick = {
                                        viewModel.setSimulatedRole(role)
                                        showRoleDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Notifications Preferences
        item {
            SettingsSectionHeader("Notification Rules")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotificationToggleItem("Tasks Deadlines", notifyTasksVal) { viewModel.toggleNotifyTasks(it) }
                    Divider()
                    NotificationToggleItem("Payments Overdue", notifyPaymentsVal) { viewModel.toggleNotifyPayments(it) }
                    Divider()
                    NotificationToggleItem("Leads Follow-ups", notifyFollowupsVal) { viewModel.toggleNotifyFollowups(it) }
                    Divider()
                    NotificationToggleItem("Domains & Hosting Expiries", notifyRenewalsVal) { viewModel.toggleNotifyRenewals(it) }
                }
            }
        }

        // 6. Integrations & Systems Section
        item {
            SettingsSectionHeader("System Operations")
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onNavigateToCompanySettings,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Configure Company Details & Branding")
                    }

                    OutlinedButton(
                        onClick = onNavigateToBackupRestore,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Database backup & restore module")
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun NotificationToggleItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

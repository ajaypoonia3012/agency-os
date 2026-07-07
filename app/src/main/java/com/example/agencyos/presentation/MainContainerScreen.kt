package com.example.agencyos.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agencyos.R
import com.example.agencyos.features.crm.presentation.ClientWorkspaceScreen
import com.example.agencyos.features.crm.presentation.ClientWorkspaceViewModel
import com.example.agencyos.features.crm.presentation.CrmDashboardScreen
import com.example.agencyos.features.crm.presentation.CrmDashboardViewModel
import com.example.agencyos.features.project.presentation.ProjectViewModel
import com.example.agencyos.features.project.presentation.ProjectsTabContent
import com.example.agencyos.features.project.presentation.TasksTabContent
import com.example.agencyos.features.finance.presentation.FinanceDashboardScreen
import com.example.agencyos.features.finance.presentation.FinanceViewModel
import com.example.agencyos.features.vault.presentation.VaultDashboardScreen
import com.example.agencyos.features.vault.presentation.VaultViewModel
import com.example.agencyos.features.company.presentation.CompanySettingsScreen
import com.example.agencyos.features.company.presentation.CompanySettingsViewModel

sealed class ScreenTab {
    object Dashboard : ScreenTab()
    object Workspaces : ScreenTab()
    object Finance : ScreenTab()
    object Reports : ScreenTab()
    object Search : ScreenTab()
    object Settings : ScreenTab()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    mainViewModel: MainViewModel,
    crmViewModel: CrmDashboardViewModel,
    workspaceViewModel: ClientWorkspaceViewModel,
    projectViewModel: ProjectViewModel,
    financeViewModel: FinanceViewModel,
    vaultViewModel: VaultViewModel,
    companyViewModel: CompanySettingsViewModel,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf<ScreenTab>(ScreenTab.Dashboard) }
    var selectedWorkspaceClientId by remember { mutableStateOf<Long?>(null) }
    var subWorkspaceTab by remember { mutableStateOf("CRM") } // CRM, Client Workspace, Projects, Tasks, Vault
    var showCompanyBrandingOverlay by remember { mutableStateOf(false) }
    var showBackupRestoreOverlay by remember { mutableStateOf(false) }

    val alerts by mainViewModel.alerts.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = activeTab == ScreenTab.Dashboard,
                    onClick = { activeTab = ScreenTab.Dashboard },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_dashboard)) }
                )
                NavigationBarItem(
                    selected = activeTab == ScreenTab.Workspaces,
                    onClick = { activeTab = ScreenTab.Workspaces },
                    icon = { Icon(Icons.Default.Build, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_workspaces)) }
                )
                NavigationBarItem(
                    selected = activeTab == ScreenTab.Finance,
                    onClick = { activeTab = ScreenTab.Finance },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_financials)) }
                )
                NavigationBarItem(
                    selected = activeTab == ScreenTab.Reports,
                    onClick = { activeTab = ScreenTab.Reports },
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text("Reports") }
                )
                NavigationBarItem(
                    selected = activeTab == ScreenTab.Search,
                    onClick = { activeTab = ScreenTab.Search },
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_search)) }
                )
                NavigationBarItem(
                    selected = activeTab == ScreenTab.Settings,
                    onClick = { activeTab = ScreenTab.Settings },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_settings)) }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (activeTab) {
                ScreenTab.Dashboard -> {
                    // Split screen in landscape, stack in portrait
                    if (isLandscape) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            AnalyticsDashboard(mainViewModel, modifier = Modifier.weight(1.5f))
                            Divider(modifier = Modifier.fillMaxHeight().width(1.dp))
                            AlertsPane(alerts = alerts, onClear = { mainViewModel.loadAlerts() }, modifier = Modifier.weight(1f))
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.weight(1f)) {
                                AnalyticsDashboard(mainViewModel)
                            }
                            Divider(modifier = Modifier.fillMaxWidth().height(1.dp))
                            Box(modifier = Modifier.height(200.dp)) {
                                AlertsPane(alerts = alerts, onClear = { mainViewModel.loadAlerts() })
                            }
                        }
                    }
                }

                ScreenTab.Workspaces -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Workspaces Sub-Navigation Tabs
                        ScrollableTabRow(
                            selectedTabIndex = when (subWorkspaceTab) {
                                "CRM" -> 0
                                "Client Workspace" -> 1
                                "Projects" -> 2
                                "Tasks" -> 3
                                "Vault" -> 4
                                else -> 0
                            },
                            edgePadding = 0.dp
                        ) {
                            Tab(selected = subWorkspaceTab == "CRM", onClick = { subWorkspaceTab = "CRM" }, text = { Text("CRM Leads") })
                            Tab(selected = subWorkspaceTab == "Client Workspace", enabled = selectedWorkspaceClientId != null, onClick = { subWorkspaceTab = "Client Workspace" }, text = { Text("Client Workspace") })
                            Tab(selected = subWorkspaceTab == "Projects", onClick = { subWorkspaceTab = "Projects" }, text = { Text("All Projects") })
                            Tab(selected = subWorkspaceTab == "Tasks", onClick = { subWorkspaceTab = "Tasks" }, text = { Text("All Tasks") })
                            Tab(selected = subWorkspaceTab == "Vault", onClick = { subWorkspaceTab = "Vault" }, text = { Text("Vault") })
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (subWorkspaceTab) {
                                "CRM" -> {
                                    if (mainViewModel.hasAccess("MANAGE_CRM")) {
                                        CrmDashboardScreen(
                                            viewModel = crmViewModel,
                                            onClientClick = { id ->
                                                selectedWorkspaceClientId = id
                                                subWorkspaceTab = "Client Workspace"
                                            }
                                        )
                                    } else {
                                        PermissionDeniedScreen()
                                    }
                                }
                                "Client Workspace" -> {
                                    selectedWorkspaceClientId?.let { id ->
                                        ClientWorkspaceScreen(
                                            viewModel = workspaceViewModel,
                                            projectViewModel = projectViewModel,
                                            financeViewModel = financeViewModel,
                                            clientId = id
                                        )
                                    }
                                }
                                "Projects" -> {
                                    if (mainViewModel.hasAccess("MANAGE_PROJECTS")) {
                                        ProjectsTabContent(
                                            clientId = selectedWorkspaceClientId ?: 1L,
                                            viewModel = projectViewModel,
                                            onProjectClick = { projId ->
                                                projectViewModel.loadProjectWorkspace(projId)
                                                subWorkspaceTab = "Tasks"
                                            }
                                        )
                                    } else {
                                        PermissionDeniedScreen()
                                    }
                                }
                                "Tasks" -> {
                                    if (mainViewModel.hasAccess("MANAGE_PROJECTS")) {
                                        val activeProjState by projectViewModel.activeProjectState.collectAsState()
                                        val activeProjId = (activeProjState as? com.example.agencyos.core.common.model.UiState.Success)?.data?.id ?: 1L
                                        TasksTabContent(
                                            projectId = activeProjId,
                                            viewModel = projectViewModel
                                        )
                                    } else {
                                        PermissionDeniedScreen()
                                    }
                                }
                                "Vault" -> {
                                    if (mainViewModel.hasAccess("SYSTEM_SETTINGS")) {
                                        VaultDashboardScreen(viewModel = vaultViewModel)
                                    } else {
                                        PermissionDeniedScreen()
                                    }
                                }
                            }
                        }
                    }
                }

                ScreenTab.Finance -> {
                    if (mainViewModel.hasAccess("VIEW_FINANCE")) {
                        FinanceDashboardScreen(viewModel = financeViewModel)
                    } else {
                        PermissionDeniedScreen()
                    }
                }

                ScreenTab.Reports -> {
                    if (mainViewModel.hasAccess("VIEW_LEDGER")) {
                        ReportsScreen(viewModel = mainViewModel)
                    } else {
                        PermissionDeniedScreen()
                    }
                }

                ScreenTab.Search -> {
                    GlobalSearchScreen(
                        viewModel = mainViewModel,
                        onNavigateToResult = { result ->
                            when (result.type) {
                                "CLIENT" -> {
                                    selectedWorkspaceClientId = result.id
                                    activeTab = ScreenTab.Workspaces
                                    subWorkspaceTab = "Client Workspace"
                                }
                                "PROJECT" -> {
                                    activeTab = ScreenTab.Workspaces
                                    subWorkspaceTab = "Projects"
                                }
                                "TASK" -> {
                                    activeTab = ScreenTab.Workspaces
                                    subWorkspaceTab = "Tasks"
                                }
                                "INVOICE", "PAYMENT" -> {
                                    activeTab = ScreenTab.Finance
                                }
                                "CREDENTIAL" -> {
                                    activeTab = ScreenTab.Workspaces
                                    subWorkspaceTab = "Vault"
                                }
                                else -> {}
                            }
                        }
                    )
                }

                ScreenTab.Settings -> {
                    SettingsScreen(
                        viewModel = mainViewModel,
                        onNavigateToCompanySettings = { showCompanyBrandingOverlay = true },
                        onNavigateToBackupRestore = { showBackupRestoreOverlay = true }
                    )
                }
            }

            // Company settings Dialog Overlay
            if (showCompanyBrandingOverlay) {
                AlertDialog(
                    onDismissRequest = { showCompanyBrandingOverlay = false },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showCompanyBrandingOverlay = false }) {
                            Text("Done")
                        }
                    },
                    text = {
                        Box(modifier = Modifier.fillMaxWidth().height(480.dp)) {
                            CompanySettingsScreen(viewModel = companyViewModel)
                        }
                    }
                )
            }

            // Backup & Restore Dialog Overlay
            if (showBackupRestoreOverlay) {
                AlertDialog(
                    onDismissRequest = { showBackupRestoreOverlay = false },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showBackupRestoreOverlay = false }) {
                            Text("Done")
                        }
                    },
                    text = {
                        Box(modifier = Modifier.fillMaxWidth().height(480.dp)) {
                            VaultDashboardScreen(viewModel = vaultViewModel)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AlertsPane(
    alerts: List<DashboardAlert>,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Dashboard Alerts", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(
                "Refresh",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onClear() }
            )
        }

        Spacer(Modifier.height(8.dp))

        if (alerts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.db_no_alerts), color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(alerts) { alert ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when (alert.type) {
                                "DEADLINE" -> Color(0xFFFFEBEE)
                                "PAYMENT" -> Color(0xFFFFF3E0)
                                "FOLLOWUP" -> Color(0xFFE8F5E9)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                alert.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = when (alert.type) {
                                    "DEADLINE" -> Color(0xFFC62828)
                                    "PAYMENT" -> Color(0xFFE65100)
                                    "FOLLOWUP" -> Color(0xFF2E7D32)
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(alert.message, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionDeniedScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.permission_denied),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Simulate another role in Settings to access this panel.",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

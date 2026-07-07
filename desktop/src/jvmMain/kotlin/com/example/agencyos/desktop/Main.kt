package com.example.agencyos.desktop

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.agencyos.core.ui.theme.AgencyOSTheme
import com.example.agencyos.features.crm.domain.usecase.GetClientsListUseCase
import com.example.agencyos.features.crm.domain.usecase.SaveClientLeadUseCase
import com.example.agencyos.features.crm.domain.usecase.GetClientTimelineUseCase
import com.example.agencyos.features.crm.domain.usecase.LogActivityUseCase
import com.example.agencyos.features.crm.presentation.ClientWorkspaceViewModel
import com.example.agencyos.features.crm.presentation.CrmDashboardViewModel
import com.example.agencyos.features.project.domain.usecase.GetProjectsUseCase
import com.example.agencyos.features.project.domain.usecase.GetTasksUseCase
import com.example.agencyos.features.project.domain.usecase.SaveProjectUseCase
import com.example.agencyos.features.project.domain.usecase.SaveTaskUseCase
import com.example.agencyos.features.project.presentation.ProjectViewModel
import com.example.agencyos.features.finance.domain.usecase.CalculateInvoiceUseCase
import com.example.agencyos.features.finance.domain.usecase.ApplyCatalogPackageUseCase
import com.example.agencyos.features.finance.domain.usecase.ConvertQuotationUseCase
import com.example.agencyos.features.finance.presentation.FinanceViewModel
import com.example.agencyos.features.vault.presentation.VaultViewModel
import com.example.agencyos.features.company.domain.usecase.GetCompanySettingsUseCase
import com.example.agencyos.features.company.domain.usecase.UpdateCompanySettingsUseCase
import com.example.agencyos.features.company.presentation.CompanySettingsViewModel
import com.example.agencyos.presentation.MainContainerScreen
import com.example.agencyos.presentation.MainViewModel

fun main() = application {
    // 1. Initialize Platform Services
    val preferences = DesktopPreferenceManager()
    val printer = DesktopPrinter()
    val cryptoEngine = com.example.agencyos.core.security.DesktopCryptoEngine()
    
    // 2. Initialize Repositories
    val crmRepo = DesktopCrmRepository()
    val projectRepo = DesktopProjectRepository()
    val financeRepo = DesktopFinanceRepository()
    val vaultRepo = DesktopVaultRepository(printer)
    val companyRepo = DesktopCompanyRepository()
    
    // 3. Initialize Use Cases
    val getClientsListUseCase = GetClientsListUseCase(crmRepo)
    val saveClientLeadUseCase = SaveClientLeadUseCase(crmRepo)
    val getClientTimelineUseCase = GetClientTimelineUseCase(crmRepo)
    val logActivityUseCase = LogActivityUseCase(crmRepo)
    
    val getProjectsUseCase = GetProjectsUseCase(projectRepo)
    val getTasksUseCase = GetTasksUseCase(projectRepo)
    val saveProjectUseCase = SaveProjectUseCase(projectRepo)
    val saveTaskUseCase = SaveTaskUseCase(projectRepo)
    
    val calculateInvoiceUseCase = CalculateInvoiceUseCase(financeRepo)
    val applyCatalogPackageUseCase = ApplyCatalogPackageUseCase(financeRepo)
    val convertQuotationUseCase = ConvertQuotationUseCase(financeRepo)
    
    val getCompanySettingsUseCase = GetCompanySettingsUseCase(companyRepo)
    val updateCompanySettingsUseCase = UpdateCompanySettingsUseCase(companyRepo)
    
    // 4. Initialize ViewModels
    val mainViewModel = MainViewModel(preferences)
    val crmViewModel = CrmDashboardViewModel(getClientsListUseCase, saveClientLeadUseCase, crmRepo, preferences)
    val workspaceViewModel = ClientWorkspaceViewModel(getClientTimelineUseCase, logActivityUseCase, crmRepo, preferences)
    val projectViewModel = ProjectViewModel(getProjectsUseCase, getTasksUseCase, saveProjectUseCase, saveTaskUseCase, projectRepo)
    val financeViewModel = FinanceViewModel(financeRepo, calculateInvoiceUseCase, applyCatalogPackageUseCase, convertQuotationUseCase)
    val vaultViewModel = VaultViewModel(vaultRepo, preferences, cryptoEngine)
    val companyViewModel = CompanySettingsViewModel(getCompanySettingsUseCase, updateCompanySettingsUseCase)

    Window(
        onCloseRequest = ::exitApplication,
        title = "AgencyOS Desktop",
        state = rememberWindowState(width = 1280.dp, height = 800.dp)
    ) {
        val darkMode by mainViewModel.darkModeEnabled.collectAsState(initial = false)
        AgencyOSTheme(darkTheme = darkMode) {
            MainContainerScreen(
                mainViewModel = mainViewModel,
                crmViewModel = crmViewModel,
                workspaceViewModel = workspaceViewModel,
                projectViewModel = projectViewModel,
                financeViewModel = financeViewModel,
                vaultViewModel = vaultViewModel,
                companyViewModel = companyViewModel
            )
        }
    }
}

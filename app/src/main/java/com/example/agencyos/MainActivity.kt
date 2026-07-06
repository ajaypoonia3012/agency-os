package com.example.agencyos

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agencyos.core.ui.theme.AgencyOSTheme
import com.example.agencyos.features.company.presentation.CompanySettingsViewModel
import com.example.agencyos.features.crm.presentation.ClientWorkspaceViewModel
import com.example.agencyos.features.crm.presentation.CrmDashboardViewModel
import com.example.agencyos.features.finance.presentation.FinanceViewModel
import com.example.agencyos.features.project.presentation.ProjectViewModel
import com.example.agencyos.features.vault.presentation.VaultViewModel
import com.example.agencyos.presentation.MainContainerScreen
import com.example.agencyos.presentation.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val darkMode by mainViewModel.darkModeEnabled.collectAsState(initial = false)
            val language by mainViewModel.languageLocale.collectAsState(initial = "en")

            LocalizedApp(language = language) {
                AgencyOSTheme(darkTheme = darkMode) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        val crmViewModel: CrmDashboardViewModel = hiltViewModel()
                        val workspaceViewModel: ClientWorkspaceViewModel = hiltViewModel()
                        val projectViewModel: ProjectViewModel = hiltViewModel()
                        val financeViewModel: FinanceViewModel = hiltViewModel()
                        val vaultViewModel: VaultViewModel = hiltViewModel()
                        val companyViewModel: CompanySettingsViewModel = hiltViewModel()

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
        }
    }
}

@Composable
fun LocalizedApp(
    language: String,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val locale = Locale(language)
    Locale.setDefault(locale)
    val config = Configuration(context.resources.configuration)
    config.setLocale(locale)
    val localizedContext = context.createConfigurationContext(config)
    CompositionLocalProvider(
        LocalContext provides localizedContext
    ) {
        content()
    }
}

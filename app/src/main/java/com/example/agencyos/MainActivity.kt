package com.example.agencyos

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.example.agencyos.core.ui.theme.AgencyOSTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agencyos.features.vault.presentation.VaultDashboardScreen
import com.example.agencyos.features.vault.presentation.VaultViewModel

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AgencyOSTheme {
                val viewModel: VaultViewModel = hiltViewModel()
                VaultDashboardScreen(viewModel = viewModel)
            }
        }
    }
}

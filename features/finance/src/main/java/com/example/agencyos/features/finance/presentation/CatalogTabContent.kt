package com.example.agencyos.features.finance.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CatalogTabContent(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val services by viewModel.servicesState.collectAsState()
    val packages by viewModel.packagesState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadCatalog()
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Service & Package Engine Catalog", style = MaterialTheme.typography.titleLarge)

        Text("Predefined Packages", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(0.5f)
        ) {
            items(packages) { pkg ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(pkg.name, style = MaterialTheme.typography.titleSmall)
                        if (pkg.description != null) {
                            Text(pkg.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        Text("Predefined Standard Services", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(0.5f)
        ) {
            items(services) { service ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(service.name, style = MaterialTheme.typography.titleSmall)
                        Text("Default Price: INR ${service.defaultPrice} | Tax: ${service.defaultTax}%", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

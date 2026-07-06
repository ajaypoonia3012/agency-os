package com.example.agencyos.features.crm.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.model.LeadStage

@Composable
fun CrmDashboardScreen(
    viewModel: CrmDashboardViewModel,
    onClientClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchResult by viewModel.searchResult.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedStageFilter by remember { mutableStateOf<LeadStage?>(null) }
    var showAddLeadDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Client CRM Directory", style = MaterialTheme.typography.headlineMedium)
                Button(onClick = { showAddLeadDialog = true }) {
                    Text("+ Add Lead")
                }
            }

            // Search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.searchClients(it)
                },
                label = { Text("Search by name, contact, phone, email, GST...") },
                modifier = Modifier.fillMaxWidth()
            )

            // Stage filters
            ScrollableTabRow(
                selectedTabIndex = selectedStageFilter?.ordinal?.plus(1) ?: 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedStageFilter == null,
                    onClick = { selectedStageFilter = null },
                    text = { Text("ALL") }
                )
                LeadStage.entries.forEach { stage ->
                    Tab(
                        selected = selectedStageFilter == stage,
                        onClick = { selectedStageFilter = stage },
                        text = { Text(stage.name) }
                    )
                }
            }

            // Client lists
            val displayList = if (searchQuery.isNotEmpty()) {
                searchResult
            } else {
                when (val state = uiState) {
                    is UiState.Success -> state.data
                    else -> emptyList()
                }
            }

            val filteredList = if (selectedStageFilter != null) {
                displayList.filter { it.status == selectedStageFilter }
            } else {
                displayList
            }

            if (uiState is UiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredList) { client ->
                        ClientDashboardItem(
                            client = client,
                            onClick = { onClientClick(client.id) }
                        )
                    }
                }
            }
        }

        if (showAddLeadDialog) {
            AddLeadDialog(
                onDismiss = { showAddLeadDialog = false },
                onAddLead = { name, source, estVal ->
                    viewModel.addLead(name, source, estVal)
                    showAddLeadDialog = false
                }
            )
        }
    }
}

@Composable
fun ClientDashboardItem(
    client: Client,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(client.name, style = MaterialTheme.typography.titleMedium)
                Text(client.status.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            if (client.website != null) {
                Text(client.website, style = MaterialTheme.typography.bodySmall)
            }
            if (client.estimatedValue != null && client.estimatedValue > 0.0) {
                Text("Est. Value: INR ${client.estimatedValue}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun AddLeadDialog(
    onDismiss: () -> Unit,
    onAddLead: (String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("Direct") }
    var estVal by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Client Lead") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Client Name") })
                OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Lead Source") })
                OutlinedTextField(value = estVal, onValueChange = { estVal = it }, label = { Text("Est. Value") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = estVal.toDoubleOrNull() ?: 0.0
                    onAddLead(name, source, value)
                },
                enabled = name.isNotEmpty()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

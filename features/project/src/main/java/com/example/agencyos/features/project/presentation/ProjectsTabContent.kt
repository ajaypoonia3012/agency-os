package com.example.agencyos.features.project.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agencyos.features.project.domain.model.Project
import com.example.agencyos.features.project.domain.model.ProjectStatus

@Composable
fun ProjectsTabContent(
    clientId: Long,
    viewModel: ProjectViewModel,
    onProjectClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val projects by viewModel.projectsState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(clientId) {
        viewModel.loadProjectsForClient(clientId)
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Projects Directory", style = MaterialTheme.typography.titleLarge)
            Button(onClick = { showDialog = true }) {
                Text("+ New Project")
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(projects) { project ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onProjectClick(project.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(project.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                project.status.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (project.description != null) {
                            Text(
                                project.description,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Text(
                            "Budget: INR ${project.budget}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        if (showDialog) {
            AddProjectDialog(
                onDismiss = { showDialog = false },
                onSave = { name, desc, budget ->
                    viewModel.addProject(clientId, name, desc, budget)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun AddProjectDialog(
    onDismiss: () -> Unit,
    onSave: (String, String?, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Project Name") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bVal = budget.toDoubleOrNull() ?: 0.0
                    onSave(name, desc.takeIf { it.isNotEmpty() }, bVal)
                },
                enabled = name.isNotEmpty()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

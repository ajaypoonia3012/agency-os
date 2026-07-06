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
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Budget: ${project.currency} ${project.budget}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "Revenue: ${project.currency} ${project.estimatedRevenue}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddProjectDialog(
                onDismiss = { showDialog = false },
                onSave = { name, desc, budget, templateId ->
                    if (templateId != null) {
                        viewModel.createProjectFromTemplate(
                            clientId = clientId,
                            templateId = templateId,
                            name = name,
                            budget = budget,
                            estimatedCost = budget * 0.4,
                            estimatedRevenue = budget
                        )
                    } else {
                        viewModel.addProject(clientId, name, desc, budget)
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun AddProjectDialog(
    onDismiss: () -> Unit,
    onSave: (String, String?, Double, Long?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }
    var useTemplate by remember { mutableStateOf(false) }
    var selectedTemplateId by remember { mutableStateOf<Long?>(null) }

    val templates = listOf(
        Pair(1L, "Website Development Blueprint"),
        Pair(2L, "Standard SEO Strategy"),
        Pair(3L, "Google Ads PPC Blueprint"),
        Pair(4L, "Meta Ads Blueprint"),
        Pair(5L, "Branding & Logo Package")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Project Name") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget") })

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Checkbox(checked = useTemplate, onCheckedChange = { useTemplate = it })
                    Text("Initialize from Template blueprint", style = MaterialTheme.typography.bodyMedium)
                }

                if (useTemplate) {
                    Text("Select Template Blueprint:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    templates.forEach { (id, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTemplateId = id }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = selectedTemplateId == id, onClick = { selectedTemplateId = id })
                            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bVal = budget.toDoubleOrNull() ?: 0.0
                    onSave(name, desc.takeIf { it.isNotEmpty() }, bVal, selectedTemplateId.takeIf { useTemplate })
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

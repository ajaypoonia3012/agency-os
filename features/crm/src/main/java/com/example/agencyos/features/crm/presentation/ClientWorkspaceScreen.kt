package com.example.agencyos.features.crm.presentation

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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.features.crm.domain.model.Activity
import com.example.agencyos.features.crm.domain.model.ActivityType
import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.model.ClientContact
import com.example.agencyos.features.crm.domain.model.LeadStage

import com.example.agencyos.features.project.presentation.ProjectViewModel
import com.example.agencyos.features.project.presentation.ProjectsTabContent
import com.example.agencyos.features.project.presentation.TasksTabContent
import com.example.agencyos.features.finance.presentation.FinanceViewModel
import com.example.agencyos.features.finance.presentation.InvoicesTabContent
import com.example.agencyos.features.finance.presentation.QuotationsTabContent
import com.example.agencyos.features.finance.presentation.CatalogTabContent

@Composable
fun ClientWorkspaceScreen(
    viewModel: ClientWorkspaceViewModel,
    projectViewModel: ProjectViewModel,
    financeViewModel: FinanceViewModel,
    clientId: Long,
    modifier: Modifier = Modifier
) {
    val clientState by viewModel.clientState.collectAsState()
    val timelineState by viewModel.timelineState.collectAsState()
    val contactsState by viewModel.contactsState.collectAsState()
    val projects by projectViewModel.projectsState.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabNames = listOf("Overview", "Contacts", "Timeline", "Projects", "Tasks", "Invoices", "Quotations", "Catalog")

    LaunchedEffect(clientId) {
        viewModel.loadWorkspace(clientId)
        projectViewModel.loadProjectsForClient(clientId)
    }

    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (val state = clientState) {
            is UiState.Loading -> CircularProgressIndicator()
            is UiState.Error -> Text("Error loading workspace: ${state.message}", color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                val client = state.data
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Card
                    WorkspaceHeaderCard(
                        client = client,
                        onStageChange = { viewModel.updateStage(it) }
                    )

                    // Tabs
                    TabRow(selectedTabIndex = selectedTabIndex) {
                        tabNames.forEachIndexed { index, name ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { selectedTabIndex = index },
                                text = { Text(name) }
                            )
                        }
                    }

                    // Tab Contents
                    Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        when (selectedTabIndex) {
                            0 -> OverviewTabContent(client = client)
                            1 -> ContactsTabContent(
                                contacts = contactsState,
                                onAddContact = { name, role, phone, email ->
                                    viewModel.addContact(name, role, phone, email, null)
                                }
                            )
                            2 -> TimelineTabContent(
                                timeline = timelineState,
                                onLogNote = { content ->
                                    viewModel.logActivity(ActivityType.NOTE, content)
                                }
                            )
                            3 -> ProjectsTabContent(
                                clientId = clientId,
                                viewModel = projectViewModel,
                                onProjectClick = { projectId ->
                                    projectViewModel.loadProjectWorkspace(projectId)
                                    selectedTabIndex = 4
                                }
                            )
                            4 -> {
                                val activeProjState by projectViewModel.activeProjectState.collectAsState()
                                when (val activeProj = activeProjState) {
                                    is UiState.Success -> {
                                        TasksTabContent(
                                            projectId = activeProj.data.id,
                                            viewModel = projectViewModel
                                        )
                                    }
                                    else -> {
                                        if (projects.isNotEmpty()) {
                                            LaunchedEffect(projects) {
                                                projectViewModel.loadProjectWorkspace(projects.first().id)
                                            }
                                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                                        } else {
                                            Text("Please create a project in the Projects tab first.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.align(Alignment.Center))
                                        }
                                    }
                                }
                            }
                            5 -> InvoicesTabContent(clientId = clientId, viewModel = financeViewModel)
                            6 -> QuotationsTabContent(clientId = clientId, viewModel = financeViewModel)
                            7 -> CatalogTabContent(viewModel = financeViewModel)
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
fun WorkspaceHeaderCard(
    client: Client,
    onStageChange: (LeadStage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(client.name, style = MaterialTheme.typography.headlineSmall)
                if (client.website != null) {
                    Text(client.website, style = MaterialTheme.typography.bodySmall)
                }
            }

            Box {
                Button(onClick = { expanded = true }) {
                    Text("Stage: ${client.status.name}")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    LeadStage.entries.forEach { stage ->
                        DropdownMenuItem(
                            text = { Text(stage.name) },
                            onClick = {
                                onStageChange(stage)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OverviewTabContent(client: Client) {
    Card(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Client Overview", style = MaterialTheme.typography.titleLarge)
            Text("GST Number: ${client.gstNumber ?: "N/A"}")
            Text("PAN Number: ${client.panNumber ?: "N/A"}")
            Text("Pipeline Stage: ${client.status.name}")
            if (client.leadSource != null) {
                Text("Lead Source: ${client.leadSource}")
            }
            if (client.estimatedValue != null) {
                Text("Estimated Pipeline Value: INR ${client.estimatedValue}")
            }
        }
    }
}

@Composable
fun ContactsTabContent(
    contacts: List<ClientContact>,
    onAddContact: (String, String, String, String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Contact Persons", style = MaterialTheme.typography.titleLarge)
            Button(onClick = { showDialog = true }) {
                Text("+ Contact")
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(contacts) { contact ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(contact.name, style = MaterialTheme.typography.titleMedium)
                        Text("Role: ${contact.role} • Phone: ${contact.phone} • Email: ${contact.email}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        if (showDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Add Contact Person") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role (e.g. Owner)") })
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onAddContact(name, role, phone, email)
                            name = ""
                            role = ""
                            phone = ""
                            email = ""
                            showDialog = false
                        },
                        enabled = name.isNotEmpty() && phone.isNotEmpty()
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun TimelineTabContent(
    timeline: List<Activity>,
    onLogNote: (String) -> Unit
) {
    var note by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Activity Timeline Feed", style = MaterialTheme.typography.titleLarge)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Log a follow-up call note or task action...") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onLogNote(note)
                        note = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = note.isNotEmpty()
                ) {
                    Text("Log Action")
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(timeline) { activity ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(activity.type.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(activity.createdAt)), style = MaterialTheme.typography.bodySmall)
                        }
                        Text(activity.content, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

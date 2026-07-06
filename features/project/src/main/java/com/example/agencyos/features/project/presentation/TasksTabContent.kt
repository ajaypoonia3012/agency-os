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
import com.example.agencyos.features.project.domain.model.Task
import com.example.agencyos.features.project.domain.model.TaskPriority
import com.example.agencyos.features.project.domain.model.TaskStatus

@Composable
fun TasksTabContent(
    projectId: Long,
    viewModel: ProjectViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasksState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        viewModel.loadProjectWorkspace(projectId)
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Kanban Task Board", style = MaterialTheme.typography.titleLarge)
            Button(onClick = { showDialog = true }) {
                Text("+ Add Task")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskStatus.entries.forEach { status ->
                val columnTasks = tasks.filter { it.status == status }
                KanbanColumn(
                    status = status,
                    tasks = columnTasks,
                    onMoveTask = { task, nextStatus ->
                        viewModel.updateTaskStatus(task, nextStatus)
                    },
                    onStartTimer = { viewModel.startTimer(it) },
                    onStopTimer = { id, desc -> viewModel.stopTimer(id, desc) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showDialog) {
            AddTaskDialog(
                onDismiss = { showDialog = false },
                onSave = { title, desc, priority, est ->
                    viewModel.addTask(title, desc, priority, est)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun KanbanColumn(
    status: TaskStatus,
    tasks: List<Task>,
    onMoveTask: (Task, TaskStatus) -> Unit,
    onStartTimer: (Long) -> Unit,
    onStopTimer: (Long, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxHeight()) {
        Column(modifier = Modifier.padding(8.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(status.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 4.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(tasks) { task ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                            Text(task.title, style = MaterialTheme.typography.titleSmall)
                            if (task.description != null) {
                                Text(task.description, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Hours: ${String.format("%.1f", task.actualHours)} / ${task.estimatedHours} hrs",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (task.isTimerRunning) {
                                    Button(
                                        onClick = { onStopTimer(task.id, "Session complete") },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("Stop Timer", style = MaterialTheme.typography.labelSmall)
                                    }
                                } else {
                                    OutlinedButton(onClick = { onStartTimer(task.id) }) {
                                        Text("Start Timer", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val prevStatus = getPreviousStatus(status)
                                val nextStatus = getNextStatus(status)

                                if (prevStatus != null) {
                                    TextButton(onClick = { onMoveTask(task, prevStatus) }) {
                                        Text("<", style = MaterialTheme.typography.bodyLarge)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(32.dp))
                                }

                                if (nextStatus != null) {
                                    TextButton(onClick = { onMoveTask(task, nextStatus) }) {
                                        Text(">", style = MaterialTheme.typography.bodyLarge)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(32.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (String, String?, TaskPriority, Double) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var estHours by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Kanban Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                OutlinedTextField(value = estHours, onValueChange = { estHours = it }, label = { Text("Estimated Hours") })

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Priority: ")
                    TaskPriority.entries.forEach { p ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { priority = p }.padding(end = 8.dp)) {
                            RadioButton(selected = priority == p, onClick = { priority = p })
                            Text(p.name, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val estVal = estHours.toDoubleOrNull() ?: 0.0
                    onSave(title, desc.takeIf { it.isNotEmpty() }, priority, estVal)
                },
                enabled = title.isNotEmpty()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun getPreviousStatus(status: TaskStatus): TaskStatus? {
    return when (status) {
        TaskStatus.TODO -> null
        TaskStatus.IN_PROGRESS -> TaskStatus.TODO
        TaskStatus.REVIEW -> TaskStatus.IN_PROGRESS
        TaskStatus.DONE -> TaskStatus.REVIEW
    }
}

fun getNextStatus(status: TaskStatus): TaskStatus? {
    return when (status) {
        TaskStatus.TODO -> TaskStatus.IN_PROGRESS
        TaskStatus.IN_PROGRESS -> TaskStatus.REVIEW
        TaskStatus.REVIEW -> TaskStatus.DONE
        TaskStatus.DONE -> null
    }
}

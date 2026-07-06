package com.example.agencyos.features.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.agencyos.core.common.model.UiState
import com.example.agencyos.features.auth.domain.model.Role
import com.example.agencyos.features.auth.domain.model.User

@Composable
fun UserManagementScreen(
    viewModel: UserManagementViewModel,
    companyId: Long,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val operationState by viewModel.operationState.collectAsState()

    var username by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(Role.SALES) }

    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("User Management", style = MaterialTheme.typography.headlineMedium)

            // Add user form
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Add New User", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it },
                        label = { Text("PIN / Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Role selection row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Role:")
                        Role.entries.forEach { role ->
                            Button(
                                onClick = { selectedRole = role },
                                modifier = Modifier.weight(1f),
                                enabled = selectedRole != role
                            ) {
                                Text(role.name.take(5)) // short name
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.createUser(username, pin, displayName, selectedRole, companyId)
                            username = ""
                            pin = ""
                            displayName = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = username.isNotEmpty() && pin.isNotEmpty() && displayName.isNotEmpty()
                    ) {
                        Text("Create Member")
                    }
                }
            }

            // User list
            when (val state = uiState) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                is UiState.Error -> Text("Error loading users: ${state.message}", color = MaterialTheme.colorScheme.error)
                is UiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.data) { user ->
                            UserListItem(
                                user = user,
                                onToggleActive = { viewModel.toggleUserActive(user) },
                                onDelete = { viewModel.deleteUser(user) }
                            )
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun UserListItem(
    user: User,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(user.displayName, style = MaterialTheme.typography.titleMedium)
                Text("@${user.username} • ${user.role.displayName}", style = MaterialTheme.typography.bodyMedium)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Switch(checked = user.isActive, onCheckedChange = { onToggleActive() })
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete User",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

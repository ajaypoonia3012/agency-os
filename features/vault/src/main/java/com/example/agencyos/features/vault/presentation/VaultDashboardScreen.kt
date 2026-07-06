package com.example.agencyos.features.vault.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agencyos.core.database.entity.CredentialEntity
import com.example.agencyos.core.database.entity.ProjectEntity
import com.example.agencyos.features.vault.domain.model.BluetoothPrinter
import com.example.agencyos.features.vault.domain.model.OcrParsedContact
import com.example.agencyos.core.common.result.Result

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultDashboardScreen(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabNames = listOf("Vault", "Printer", "OCR Scanner", "Backup")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Integrations & Security Vault",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                )
        ) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabNames.forEachIndexed { index, name ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(name, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                when (selectedTabIndex) {
                    0 -> CredentialsVaultTab(viewModel)
                    1 -> ThermalPrinterTab(viewModel)
                    2 -> OcrScannerTab(viewModel)
                    3 -> BackupRestoreTab(viewModel)
                }
            }
        }
    }
}

@Composable
fun CredentialsVaultTab(viewModel: VaultViewModel) {
    val projects by viewModel.projects.collectAsState()
    val credentials by viewModel.credentials.collectAsState()
    val credentialTypes by viewModel.credentialTypes.collectAsState()
    val context = LocalContext.current

    var selectedProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var projectDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(projects) {
        if (projects.isNotEmpty() && selectedProject == null) {
            selectedProject = projects.first()
            viewModel.loadCredentials(projects.first().id)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { projectDropdownExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(selectedProject?.name ?: "Select Project")
                }
                DropdownMenu(
                    expanded = projectDropdownExpanded,
                    onDismissRequest = { projectDropdownExpanded = false }
                ) {
                    projects.forEach { project ->
                        DropdownMenuItem(
                            text = { Text(project.name) },
                            onClick = {
                                selectedProject = project
                                viewModel.loadCredentials(project.id)
                                projectDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Button(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(Modifier.width(4.dp))
                Text("New key")
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search credentials...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        val filteredCredentials = credentials.filter {
            it.label.contains(searchQuery, ignoreCase = true)
        }

        if (filteredCredentials.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No credentials saved for this project.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredCredentials) { cred ->
                    CredentialRow(cred, viewModel, context)
                }
            }
        }
    }

    if (showAddDialog && selectedProject != null) {
        AddCredentialDialog(
            projectId = selectedProject!!.id,
            credentialTypes = credentialTypes,
            viewModel = viewModel,
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun CredentialRow(cred: CredentialEntity, viewModel: VaultViewModel, context: Context) {
    var revealedUsername by remember { mutableStateOf(false) }
    var revealedPassword by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(cred.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))

            // Username field
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Username: ", fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (revealedUsername) viewModel.decryptField(cred.encryptedUsername) else "••••••••",
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { revealedUsername = !revealedUsername }) {
                    Icon(
                        imageVector = if (revealedUsername) Icons.Default.Close else Icons.Default.Lock,
                        contentDescription = null
                    )
                }
                IconButton(onClick = {
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText("Username", viewModel.decryptField(cred.encryptedUsername)))
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Copy")
                }
            }

            // Password field
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Password: ", fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (revealedPassword) viewModel.decryptField(cred.encryptedPassword) else "••••••••",
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { revealedPassword = !revealedPassword }) {
                    Icon(
                        imageVector = if (revealedPassword) Icons.Default.Close else Icons.Default.Lock,
                        contentDescription = null
                    )
                }
                IconButton(onClick = {
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText("Password", viewModel.decryptField(cred.encryptedPassword)))
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Copy")
                }
            }
        }
    }
}

@Composable
fun AddCredentialDialog(
    projectId: Long,
    credentialTypes: List<com.example.agencyos.core.database.entity.CredentialTypeEntity>,
    viewModel: VaultViewModel,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var selectedType by remember { mutableStateOf(credentialTypes.firstOrNull()) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    val strength = viewModel.calculatePasswordStrength(password)
    val strengthLabel = listOf("Too short", "Weak", "Fair", "Strong")[strength - 1]
    val strengthColor = listOf(Color.Red, Color.Red, Color.Yellow, Color.Green)[strength - 1]

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    viewModel.saveCredential(
                        projectId = projectId,
                        credentialTypeId = selectedType?.id ?: 1L,
                        label = label,
                        usernamePlain = username,
                        passwordPlain = password,
                        notesPlain = notes.takeIf { it.isNotEmpty() }
                    )
                    onDismiss()
                },
                enabled = label.isNotBlank() && username.isNotBlank() && password.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text("Add Credential Key") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { typeDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedType?.name ?: "Select Credential Type")
                    }
                    DropdownMenu(
                        expanded = typeDropdownExpanded,
                        onDismissRequest = { typeDropdownExpanded = false }
                    ) {
                        credentialTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    selectedType = type
                                    typeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (e.g. SFTP)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { password = viewModel.generateSecurePassword() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Generate")
                    }
                }

                if (password.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Strength: ", fontWeight = FontWeight.SemiBold)
                        Text(strengthLabel, color = strengthColor, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (Optional)") }, modifier = Modifier.fillMaxWidth())
            }
        }
    )
}

@Composable
fun ThermalPrinterTab(viewModel: VaultViewModel) {
    val printers by viewModel.pairedPrinters.collectAsState()
    val isMock by viewModel.mockPrinterEnabled.collectAsState()
    val printStatus by viewModel.printStatus.collectAsState()
    var selectedPrinter by remember { mutableStateOf<BluetoothPrinter?>(null) }
    var printContent by remember { mutableStateOf("=== AGENCYOS RECEIPT ===\nProduct: Web Development\nAmount: INR 75,000\nThank you!") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mock Bluetooth Printer", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Switch(checked = isMock, onCheckedChange = { viewModel.toggleMockPrinter(it) })
        }

        Text("Select paired printer:", fontWeight = FontWeight.SemiBold)

        if (printers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("No paired Bluetooth devices discovered.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(printers) { printer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selectedPrinter?.macAddress == printer.macAddress) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedPrinter = printer }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(printer.name, fontWeight = FontWeight.Bold)
                            Text(printer.macAddress, style = MaterialTheme.typography.bodySmall)
                        }
                        if (printer.isBonded) {
                            Text("Paired", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = printContent,
            onValueChange = { printContent = it },
            label = { Text("Receipt raw content") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                viewModel.testPrint(selectedPrinter?.macAddress ?: "MOCK-MAC", printContent)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = isMock || selectedPrinter != null
        ) {
            Text("Print Receipt Test")
        }

        printStatus?.let { res ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                when (res) {
                    is Result.Loading -> CircularProgressIndicator()
                    is Result.Success -> Text("Receipt printed successfully!", color = Color.Green, fontWeight = FontWeight.Bold)
                    is Result.Error -> Text("Printing failed: ${res.exception.message}", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OcrScannerTab(viewModel: VaultViewModel) {
    val ocrContact by viewModel.ocrContact.collectAsState()
    val ocrStatus by viewModel.ocrStatus.collectAsState()
    var mockImageUri by remember { mutableStateOf("content://media/external/images/media/12345") }

    var clientName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }

    LaunchedEffect(ocrContact) {
        ocrContact?.let {
            clientName = it.clientName
            phone = it.phone
            email = it.email
            website = it.website
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Scan Business Card (ML Kit OCR)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = mockImageUri,
            onValueChange = { mockImageUri = it },
            label = { Text("Image Uri") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.runOcrOnCard(mockImageUri) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Process OCR Card")
        }

        ocrStatus?.let { res ->
            if (res is Result.Loading || res is Result.Error) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    when (res) {
                        is Result.Loading -> CircularProgressIndicator()
                        is Result.Error -> Text("OCR failed: ${res.exception.message}", color = Color.Red, fontWeight = FontWeight.Bold)
                        else -> {}
                    }
                }
            }
        }

        if (ocrContact != null) {
            Spacer(Modifier.height(8.dp))
            Text("Parsed Contact Details:", fontWeight = FontWeight.Bold)

            OutlinedTextField(value = clientName, onValueChange = { clientName = it }, label = { Text("Lead Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    viewModel.saveOcrLead(clientName, phone, email, website)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Lead to CRM")
            }
        }
    }
}

@Composable
fun BackupRestoreTab(viewModel: VaultViewModel) {
    val backupStatus by viewModel.backupStatus.collectAsState()
    val restoreStatus by viewModel.restoreStatus.collectAsState()
    var backupPath by remember { mutableStateOf("/sdcard/Documents/AgencyOS/backup_2026.zip") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Database Backup & Restore", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = backupPath,
            onValueChange = { backupPath = it },
            label = { Text("Backup ZIP path") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.triggerBackup(backupPath) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Create Backup")
            }

            Button(
                onClick = { viewModel.triggerRestore(backupPath) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Restore Database")
            }
        }

        backupStatus?.let { res ->
            when (res) {
                is Result.Loading -> CircularProgressIndicator()
                is Result.Success -> Text("Backup created successfully!\nSize: ${res.data.fileSize} bytes\n(Clients: ${res.data.clientCount}, Projects: ${res.data.projectCount}, Invoices: ${res.data.invoiceCount})", color = Color.Green)
                is Result.Error -> Text("Backup failed: ${res.exception.message}", color = Color.Red)
            }
        }

        restoreStatus?.let { res ->
            when (res) {
                is Result.Loading -> CircularProgressIndicator()
                is Result.Success -> Text("Database restored successfully!", color = Color.Green)
                is Result.Error -> Text("Restore failed: ${res.exception.message}", color = Color.Red)
            }
        }
    }
}

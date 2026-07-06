package com.example.agencyos.features.finance.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agencyos.features.finance.domain.model.Invoice
import com.example.agencyos.features.finance.domain.model.InvoiceItem

@Composable
fun InvoicesTabContent(
    clientId: Long,
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val invoices by viewModel.invoicesState.collectAsState()
    var showAddInvoiceDialog by remember { mutableStateOf(false) }
    var showRecordPaymentDialog by remember { mutableStateOf(false) }

    LaunchedEffect(clientId) {
        viewModel.loadClientFinance(clientId)
        viewModel.loadCatalog()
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
            Text("Invoices & Billing", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showRecordPaymentDialog = true }) {
                    Text("Record Payment")
                }
                Button(onClick = { showAddInvoiceDialog = true }) {
                    Text("+ Add Invoice")
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            items(invoices) { invoice ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Invoice: ${invoice.invoiceNumber}", style = MaterialTheme.typography.titleMedium)
                            Text(invoice.status.name, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Due Date: ${invoice.dueDate ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Grand Total: INR ${invoice.grandTotal}", style = MaterialTheme.typography.bodyMedium)
                            Text("Balance Due: INR ${invoice.balanceDue}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        if (showAddInvoiceDialog) {
            AddInvoiceDialog(
                viewModel = viewModel,
                onDismiss = { showAddInvoiceDialog = false },
                onSave = { items ->
                    viewModel.createInvoice(clientId, items)
                    showAddInvoiceDialog = false
                }
            )
        }

        if (showRecordPaymentDialog) {
            RecordPaymentDialog(
                onDismiss = { showRecordPaymentDialog = false },
                onSave = { method, amount, ref ->
                    viewModel.recordPayment(clientId, method, amount, ref)
                    showRecordPaymentDialog = false
                }
            )
        }
    }
}

@Composable
fun AddInvoiceDialog(
    viewModel: FinanceViewModel,
    onDismiss: () -> Unit,
    onSave: (List<InvoiceItem>) -> Unit
) {
    val services by viewModel.servicesState.collectAsState()
    val packages by viewModel.packagesState.collectAsState()
    var selectedService by remember { mutableStateOf<com.example.agencyos.features.finance.domain.model.Service?>(null) }
    var selectedPackage by remember { mutableStateOf<com.example.agencyos.features.finance.domain.model.Package?>(null) }
    val lineItems = remember { mutableStateListOf<InvoiceItem>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Invoice") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Select Predefined Package:")
                packages.forEach { pkg ->
                    Button(onClick = {
                        viewModel.applyPackageToInvoice(pkg.id) { items ->
                            lineItems.clear()
                            lineItems.addAll(items)
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(pkg.name)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Or Select Service Category:")
                services.forEach { service ->
                    OutlinedButton(onClick = {
                        lineItems.add(
                            InvoiceItem(
                                serviceId = service.id,
                                name = service.name,
                                description = service.description,
                                hsnSac = service.hsnSac,
                                rate = service.defaultPrice,
                                taxRate = service.defaultTax
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("${service.name} (INR ${service.defaultPrice})")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(lineItems) },
                enabled = lineItems.isNotEmpty()
            ) {
                Text("Generate")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun RecordPaymentDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, String?) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("UPI") }
    var ref by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount Paid") })
                OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Transaction Reference") })
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Method: ")
                    listOf("UPI", "CASH", "BANK_TRANSFER").forEach { m ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = method == m, onClick = { method = m })
                            Text(m, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amtVal = amount.toDoubleOrNull() ?: 0.0
                    onSave(method, amtVal, ref.takeIf { it.isNotEmpty() })
                },
                enabled = amount.isNotEmpty()
            ) {
                Text("Record")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

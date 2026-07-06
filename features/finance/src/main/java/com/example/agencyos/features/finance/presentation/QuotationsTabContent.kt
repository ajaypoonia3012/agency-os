package com.example.agencyos.features.finance.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agencyos.features.finance.domain.model.Quotation
import com.example.agencyos.features.finance.domain.model.QuotationItem

@Composable
fun QuotationsTabContent(
    clientId: Long,
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val quotations by viewModel.quotationsState.collectAsState()
    var showAddQuoteDialog by remember { mutableStateOf(false) }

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
            Text("Quotations Catalog", style = MaterialTheme.typography.titleLarge)
            Button(onClick = { showAddQuoteDialog = true }) {
                Text("+ Add Quotation")
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            items(quotations) { quote ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(quote.subject, style = MaterialTheme.typography.titleMedium)
                            Text(quote.status.name, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Grand Total: INR ${quote.grandTotal}", style = MaterialTheme.typography.bodyMedium)
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(onClick = {
                                viewModel.convertQuotationToInvoice(clientId, quote.id)
                            }) {
                                Text("Convert to Invoice")
                            }
                        }
                    }
                }
            }
        }

        if (showAddQuoteDialog) {
            AddQuotationDialog(
                viewModel = viewModel,
                onDismiss = { showAddQuoteDialog = false },
                onSave = { subject, items ->
                    viewModel.createQuotation(clientId, subject, items)
                    showAddQuoteDialog = false
                }
            )
        }
    }
}

@Composable
fun AddQuotationDialog(
    viewModel: FinanceViewModel,
    onDismiss: () -> Unit,
    onSave: (String, List<QuotationItem>) -> Unit
) {
    val services by viewModel.servicesState.collectAsState()
    var subject by remember { mutableStateOf("") }
    val lineItems = remember { mutableStateListOf<QuotationItem>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Quotation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Quotation Subject") })

                Spacer(modifier = Modifier.height(8.dp))
                Text("Select Service Category:")
                services.forEach { service ->
                    OutlinedButton(onClick = {
                        lineItems.add(
                            QuotationItem(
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
                onClick = { onSave(subject, lineItems) },
                enabled = subject.isNotEmpty() && lineItems.isNotEmpty()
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

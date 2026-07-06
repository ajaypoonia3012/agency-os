package com.example.agencyos.features.company.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.agencyos.features.company.domain.model.Company

@Composable
fun CompanySettingsScreen(
    viewModel: CompanySettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val saveState by viewModel.saveState.collectAsState()

    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (val state = uiState) {
            is UiState.Loading -> CircularProgressIndicator()
            is UiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                val company = state.data ?: Company(
                    name = "Jaipur Digital Agency",
                    phone = "+91 99999 88888",
                    email = "contact@jaipurdigital.com",
                    address = "Jaipur, Rajasthan, India"
                )
                CompanySettingsContent(
                    company = company,
                    onSave = { updated -> viewModel.saveSettings(updated) },
                    saveInProgress = saveState is UiState.Loading
                )
            }
            else -> {}
        }
    }
}

@Composable
fun CompanySettingsContent(
    company: Company,
    onSave: (Company) -> Unit,
    saveInProgress: Boolean
) {
    var name by remember { mutableStateOf(company.name) }
    var phone by remember { mutableStateOf(company.phone) }
    var email by remember { mutableStateOf(company.email) }
    var address by remember { mutableStateOf(company.address) }
    var website by remember { mutableStateOf(company.website ?: "") }
    var gst by remember { mutableStateOf(company.gstNumber ?: "") }
    var pan by remember { mutableStateOf(company.panNumber ?: "") }
    
    var bankName by remember { mutableStateOf(company.bankName ?: "") }
    var bankAcc by remember { mutableStateOf(company.bankAccountNumber ?: "") }
    var bankIfsc by remember { mutableStateOf(company.bankIfsc ?: "") }
    var upi by remember { mutableStateOf(company.upiId ?: "") }
    
    var invoicePrefix by remember { mutableStateOf(company.invoicePrefix) }
    var primaryColor by remember { mutableStateOf(company.primaryColor) }
    var secondaryColor by remember { mutableStateOf(company.secondaryColor) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Company Profile & Settings", style = MaterialTheme.typography.headlineMedium)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("General Profile", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tax & Financial Details", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = gst, onValueChange = { gst = it }, label = { Text("GST Number") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pan, onValueChange = { pan = it }, label = { Text("PAN Number") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text("Bank Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bankAcc, onValueChange = { bankAcc = it }, label = { Text("Account Number") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bankIfsc, onValueChange = { bankIfsc = it }, label = { Text("IFSC Code") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = upi, onValueChange = { upi = it }, label = { Text("UPI ID") }, modifier = Modifier.fillMaxWidth())
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Branding & Invoice Theme", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = invoicePrefix, onValueChange = { invoicePrefix = it }, label = { Text("Invoice Number Prefix") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = primaryColor, onValueChange = { primaryColor = it }, label = { Text("Primary Color Hex") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = secondaryColor, onValueChange = { secondaryColor = it }, label = { Text("Secondary Color Hex") }, modifier = Modifier.fillMaxWidth())
            }
        }

        Button(
            onClick = {
                onSave(
                    company.copy(
                        name = name,
                        phone = phone,
                        email = email,
                        address = address,
                        website = website.takeIf { it.isNotEmpty() },
                        gstNumber = gst.takeIf { it.isNotEmpty() },
                        panNumber = pan.takeIf { it.isNotEmpty() },
                        bankName = bankName.takeIf { it.isNotEmpty() },
                        bankAccountNumber = bankAcc.takeIf { it.isNotEmpty() },
                        bankIfsc = bankIfsc.takeIf { it.isNotEmpty() },
                        upiId = upi.takeIf { it.isNotEmpty() },
                        invoicePrefix = invoicePrefix,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            enabled = !saveInProgress && name.isNotEmpty()
        ) {
            if (saveInProgress) {
                CircularProgressIndicator()
            } else {
                Text("Save Settings")
            }
        }
    }
}

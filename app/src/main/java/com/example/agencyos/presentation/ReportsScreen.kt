package com.example.agencyos.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agencyos.core.common.result.Result

data class ReportRow(
    val date: String,
    val refId: String,
    val clientName: String,
    val type: String, // Revenue, Outstanding, GST, Renewal, Task
    val amount: Double,
    val tax: Double,
    val status: String,
    val representative: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var selectedReportType by remember { mutableStateOf("Revenue") }
    val reportTypes = listOf(
        "Revenue", "Invoices", "Payments", "Outstanding", "Profit", 
        "GST / Taxes", "Clients", "Projects", "Services & Packages", 
        "Employees", "Follow-ups", "Tasks & Deadlines", "Hosting & Domains"
    )

    // Filter states
    var filterClient by remember { mutableStateOf("All Clients") }
    var filterProject by remember { mutableStateOf("All Projects") }
    var filterStatus by remember { mutableStateOf("All Statuses") }
    var filterRep by remember { mutableStateOf("All Reps") }

    // Mock data rows for reporting
    val mockReportRows = remember {
        listOf(
            ReportRow("2026-07-01", "INV-2026-001", "Acme Corp", "Revenue", 45000.0, 8100.0, "PAID", "Ajay P."),
            ReportRow("2026-07-02", "INV-2026-002", "Globe Technologies", "Outstanding", 65000.0, 11700.0, "PARTIAL", "Sara W."),
            ReportRow("2026-07-03", "PAY-2026-088", "Delta Inc", "Revenue", 12000.0, 2160.0, "PAID", "John D."),
            ReportRow("2026-07-04", "RENEW-DOM-04", "Cyberdyne Systems", "Renewal", 2400.0, 432.0, "ACTIVE", "Ajay P."),
            ReportRow("2026-07-05", "INV-2026-003", "Wayne Enterprises", "Outstanding", 120000.0, 21600.0, "SENT", "Sara W."),
            ReportRow("2026-07-06", "PAY-2026-089", "Stark Industries", "Revenue", 95000.0, 17100.0, "PAID", "Dev K.")
        )
    }

    // Filter log rows based on selections
    val filteredRows = mockReportRows.filter { row ->
        (filterClient == "All Clients" || row.clientName == filterClient) &&
        (filterStatus == "All Statuses" || row.status == filterStatus) &&
        (filterRep == "All Reps" || row.representative == filterRep) &&
        (selectedReportType == "Revenue" && (row.type == "Revenue" || row.type == "Outstanding") ||
         selectedReportType == "Outstanding" && row.type == "Outstanding" ||
         selectedReportType == "GST / Taxes" && (row.tax > 0) ||
         selectedReportType == "Hosting & Domains" && row.type == "Renewal" ||
         selectedReportType == "Invoices" && row.refId.startsWith("INV") ||
         selectedReportType == "Payments" && row.refId.startsWith("PAY") ||
         selectedReportType == "Profit" || selectedReportType == "Clients" ||
         selectedReportType == "Projects" || selectedReportType == "Services & Packages" ||
         selectedReportType == "Employees" || selectedReportType == "Follow-ups" ||
         selectedReportType == "Tasks & Deadlines")
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Financial & Operational Reports",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        // Report Type Selector Dropdown
        var showReportDropdown by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { showReportDropdown = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Report Category: $selectedReportType", fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
            }
            DropdownMenu(
                expanded = showReportDropdown,
                onDismissRequest = { showReportDropdown = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                reportTypes.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = {
                            selectedReportType = type
                            showReportDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Advanced Filter panel
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Report Filters", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    // Client filter dropdown
                    var showClientDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(onClick = { showClientDropdown = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(4.dp)) {
                            Text(filterClient, fontSize = 11.sp)
                        }
                        DropdownMenu(expanded = showClientDropdown, onDismissRequest = { showClientDropdown = false }) {
                            listOf("All Clients", "Acme Corp", "Globe Technologies", "Delta Inc", "Cyberdyne Systems", "Wayne Enterprises", "Stark Industries").forEach { c ->
                                DropdownMenuItem(text = { Text(c, fontSize = 12.sp) }, onClick = { filterClient = c; showClientDropdown = false })
                            }
                        }
                    }

                    // Status filter dropdown
                    var showStatusDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(onClick = { showStatusDropdown = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(4.dp)) {
                            Text(filterStatus, fontSize = 11.sp)
                        }
                        DropdownMenu(expanded = showStatusDropdown, onDismissRequest = { showStatusDropdown = false }) {
                            listOf("All Statuses", "PAID", "PARTIAL", "SENT", "ACTIVE").forEach { s ->
                                DropdownMenuItem(text = { Text(s, fontSize = 12.sp) }, onClick = { filterStatus = s; showStatusDropdown = false })
                            }
                        }
                    }

                    // Representative filter dropdown
                    var showRepDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(onClick = { showRepDropdown = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(4.dp)) {
                            Text(filterRep, fontSize = 11.sp)
                        }
                        DropdownMenu(expanded = showRepDropdown, onDismissRequest = { showRepDropdown = false }) {
                            listOf("All Reps", "Ajay P.", "Sara W.", "John D.", "Dev K.").forEach { r ->
                                DropdownMenuItem(text = { Text(r, fontSize = 12.sp) }, onClick = { filterRep = r; showRepDropdown = false })
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Action Buttons: Export
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${filteredRows.size} Records Found", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            
            var isExported by remember { mutableStateOf(false) }
            Button(
                onClick = { isExported = true },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isExported) "CSV Exported!" else "Export CSV")
            }
        }

        Spacer(Modifier.height(12.dp))

        // Data Table
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Table Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Date", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.5f))
                    Text("Ref/Client", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(3f))
                    Text("Amount", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(2f))
                    Text("Status", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.5f))
                }

                Divider(color = Color.LightGray)

                if (filteredRows.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No matching records found.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(filteredRows) { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(row.date, fontSize = 12.sp, modifier = Modifier.weight(1.5f))
                                Column(modifier = Modifier.weight(3f)) {
                                    Text(row.refId, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(row.clientName, fontSize = 11.sp, color = Color.Gray)
                                }
                                Column(modifier = Modifier.weight(2f)) {
                                    Text("₹ ${row.amount.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    if (row.tax > 0) {
                                        Text("Tax: ₹ ${row.tax.toInt()}", fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .background(
                                            if (row.status == "PAID") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        row.status,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (row.status == "PAID") Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                }
                            }
                            Divider(color = Color.LightGray.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

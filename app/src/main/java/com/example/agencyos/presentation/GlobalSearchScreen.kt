package com.example.agencyos.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    viewModel: MainViewModel,
    onNavigateToResult: (SearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val query by viewModel.searchQuery.collectAsState()
    val results by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Unified Global Search",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        // Search Input Field
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Search clients, invoices, credentials...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (isSearching) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(Modifier.height(16.dp))

        if (query.isBlank()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = "Type search query to search across clients, projects, tasks, invoices, payments, services, packages, and credentials",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${results.size} matches found",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            if (results.isEmpty() && !isSearching) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No matching records found.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(results) { res ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToResult(res) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = res.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = res.subtitle,
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }

                                // Type Tag
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = when (res.type) {
                                                "CLIENT" -> MaterialTheme.colorScheme.primaryContainer
                                                "PROJECT" -> MaterialTheme.colorScheme.secondaryContainer
                                                "TASK" -> MaterialTheme.colorScheme.tertiaryContainer
                                                "INVOICE" -> Color(0xFFFFF3E0)
                                                "PAYMENT" -> Color(0xFFE8F5E9)
                                                "SERVICE", "PACKAGE" -> Color(0xFFF3E5F5)
                                                "CREDENTIAL" -> Color(0xFFFFEBEE)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = res.type,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (res.type) {
                                            "CLIENT" -> MaterialTheme.colorScheme.onPrimaryContainer
                                            "PROJECT" -> MaterialTheme.colorScheme.onSecondaryContainer
                                            "TASK" -> MaterialTheme.colorScheme.onTertiaryContainer
                                            "INVOICE" -> Color(0xFFE65100)
                                            "PAYMENT" -> Color(0xFF2E7D32)
                                            "SERVICE", "PACKAGE" -> Color(0xFF4A148C)
                                            "CREDENTIAL" -> Color(0xFFC62828)
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

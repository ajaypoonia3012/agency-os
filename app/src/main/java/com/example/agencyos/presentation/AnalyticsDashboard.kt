package com.example.agencyos.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agencyos.R
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalyticsDashboard(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var selectedDashboardIndex by remember { mutableStateOf(0) }
    val dashboardNames = listOf("Executive", "Company", "Client", "Project", "Finance", "Services", "Employees")

    Column(modifier = modifier.fillMaxSize().padding(8.dp)) {
        ScrollableTabRow(
            selectedTabIndex = selectedDashboardIndex,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            dashboardNames.forEachIndexed { index, name ->
                Tab(
                    selected = selectedDashboardIndex == index,
                    onClick = { selectedDashboardIndex = index },
                    text = { Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when (selectedDashboardIndex) {
                0 -> ExecutiveDashboardView()
                1 -> CompanyDashboardView()
                2 -> ClientDashboardView()
                3 -> ProjectDashboardView()
                4 -> FinanceDashboardView()
                5 -> ServicesDashboardView()
                6 -> EmployeesDashboardView()
            }
        }
    }
}

// --- Dashboard Subviews ---

@Composable
fun ExecutiveDashboardView() {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                "Executive Summary",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricCard("Revenue", "INR 4,82,000", "+14% MoM", Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
                MetricCard("Outstanding", "INR 98,500", "5 Overdue", Modifier.weight(1f), MaterialTheme.colorScheme.errorContainer)
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricCard("Active Workspaces", "12 Projects", "8 Milestones Due", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
                MetricCard("Conversion Rate", "68.4%", "+2.3% improvement", Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer)
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Revenue monthly trend (Last 6 Months)", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    LineChart(
                        data = listOf(1.2f, 1.8f, 2.5f, 2.1f, 3.4f, 4.8f),
                        labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun"),
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Outstanding vs Collections", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    GroupedBarChart(
                        collections = listOf(2.5f, 3.2f, 4.1f, 3.8f, 4.2f, 4.8f),
                        outstanding = listOf(0.8f, 1.1f, 0.9f, 1.2f, 1.0f, 0.9f),
                        labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun"),
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CompanyDashboardView() {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Company Growth & Efficiency", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricCard("Company Margins", "48.2%", "Healthy Range", Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
                MetricCard("Efficiency Score", "89/100", "+5 pts increase", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Monthly Growth Rate (%)", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    LineChart(
                        data = listOf(5f, 8f, 12f, 6f, 15f, 18f),
                        labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun"),
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        strokeColor = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}

@Composable
fun ClientDashboardView() {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Client & Leads conversion analytics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("Total Clients", "45 Registered", "+4 new this month", Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
                MetricCard("Active Leads", "18 Pipeline", "4 in Negotiation", Modifier.weight(1f), Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer)
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Lead conversion pipeline", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(Modifier.height(16.dp))
                    PieChart(
                        slices = listOf(40f, 30f, 20f, 10f),
                        labels = listOf("Lead Captured", "Contacted", "Proposal Sent", "Closed Won"),
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.tertiary,
                            Color(0xFF4CAF50)
                        ),
                        modifier = Modifier.size(180.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectDashboardView() {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Workspaces & Project Progress", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("Project Completion", "84.3%", "16 projects finished", Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
                MetricCard("Estimated vs. Actual", "112%", "Slightly over hours", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Task distribution by status", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(Modifier.height(16.dp))
                    DoughnutChart(
                        slices = listOf(25f, 35f, 15f, 25f),
                        labels = listOf("Todo", "In Progress", "Blocked", "Completed"),
                        colors = listOf(
                            Color.Gray,
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.error,
                            Color(0xFF4CAF50)
                        ),
                        modifier = Modifier.size(180.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FinanceDashboardView() {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Financial Health Ledger", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("Net Margin", "INR 1,24,000", "After project costs", Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
                MetricCard("GST / SGST Tax Collected", "INR 36,480", "Q2 liabilities", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Collections ledger growth", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    LineChart(
                        data = listOf(2.1f, 2.9f, 3.4f, 4.2f, 4.8f, 5.4f),
                        labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun"),
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        strokeColor = Color(0xFF4CAF50)
                    )
                }
            }
        }
    }
}

@Composable
fun ServicesDashboardView() {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Service & Package Performance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Top performing services", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    HorizontalBarChart(
                        values = listOf(45f, 35f, 25f, 15f),
                        labels = listOf("Web Development", "SEO Optimization", "Branding Design", "Google PPC Ads"),
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmployeesDashboardView() {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Employee Performance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tasks completed by representative", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    HorizontalBarChart(
                        values = listOf(38f, 32f, 24f, 18f),
                        labels = listOf("Ajay P. (Sales)", "John D. (Accounts)", "Sara W. (PM)", "Dev K. (Super Admin)"),
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        barColor = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}

// --- Shared Helper Components ---

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// --- Canvas Chart Implementations ---

@Composable
fun LineChart(
    data: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    strokeColor: Color = MaterialTheme.colorScheme.primary
) {
    val textPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 32f
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val maxVal = (data.maxOrNull() ?: 1.0f) * 1.1f
        val stepX = width / (data.size - 1)

        val points = data.mapIndexed { index, value ->
            val x = index * stepX
            val y = height - (value / maxVal) * (height - 60f) - 30f
            Offset(x, y)
        }

        // Draw background gradient fill
        val fillPath = Path().apply {
            moveTo(0f, height - 30f)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(width, height - 30f)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(strokeColor.copy(alpha = 0.3f), Color.Transparent)
            )
        )

        // Draw line
        val strokePath = Path().apply {
            points.firstOrNull()?.let { moveTo(it.x, it.y) }
            points.forEach { lineTo(it.x, it.y) }
        }
        drawPath(
            path = strokePath,
            color = strokeColor,
            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Draw nodes
        points.forEach { point ->
            drawCircle(color = strokeColor, radius = 8f, center = point)
            drawCircle(color = Color.White, radius = 4f, center = point)
        }

        // Draw x-axis labels
        labels.forEachIndexed { index, label ->
            val x = index * stepX
            drawContext.canvas.nativeCanvas.drawText(
                label,
                x.coerceAtLeast(40f).coerceAtMost(width - 40f),
                height,
                textPaint
            )
        }
    }
}

@Composable
fun GroupedBarChart(
    collections: List<Float>,
    outstanding: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error

    val textPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 30f
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val maxVal = (collections.maxOrNull() ?: 1.0f).coerceAtLeast(outstanding.maxOrNull() ?: 1.0f) * 1.1f
        
        val stepX = width / collections.size
        val barWidth = stepX * 0.3f

        for (i in collections.indices) {
            val startX = i * stepX + stepX * 0.15f
            
            // Draw collections bar (green/primary)
            val h1 = (collections[i] / maxVal) * (height - 60f)
            drawRect(
                color = primaryColor,
                topLeft = Offset(startX, height - h1 - 30f),
                size = Size(barWidth, h1)
            )

            // Draw outstanding bar (red/error)
            val h2 = (outstanding[i] / maxVal) * (height - 60f)
            drawRect(
                color = errorColor,
                topLeft = Offset(startX + barWidth + 10f, height - h2 - 30f),
                size = Size(barWidth, h2)
            )

            // Label
            drawContext.canvas.nativeCanvas.drawText(
                labels[i],
                startX + barWidth,
                height,
                textPaint
            )
        }
    }
}

@Composable
fun PieChart(
    slices: List<Float>,
    labels: List<String>,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val total = slices.sum()

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val radius = size.minDimension / 2
        var startAngle = -90f

        slices.forEachIndexed { index, value ->
            val sweepAngle = (value / total) * 360f
            drawArc(
                color = colors[index % colors.size],
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset((width - radius * 2) / 2, (height - radius * 2) / 2),
                size = Size(radius * 2, radius * 2)
            )
            startAngle += sweepAngle
        }
    }

    // Legend
    Spacer(Modifier.height(8.dp))
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        slices.forEachIndexed { index, value ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.size(12.dp).background(colors[index % colors.size], RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(8.dp))
                Text(labels[index], fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("${value.toInt()}%", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun DoughnutChart(
    slices: List<Float>,
    labels: List<String>,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val total = slices.sum()

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val radius = size.minDimension / 2
        val strokeWidth = radius * 0.35f
        var startAngle = -90f

        slices.forEachIndexed { index, value ->
            val sweepAngle = (value / total) * 360f
            drawArc(
                color = colors[index % colors.size],
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset((width - radius * 2) / 2 + strokeWidth / 2, (height - radius * 2) / 2 + strokeWidth / 2),
                size = Size(radius * 2 - strokeWidth, radius * 2 - strokeWidth),
                style = Stroke(width = strokeWidth)
            )
            startAngle += sweepAngle
        }
    }

    // Legend
    Spacer(Modifier.height(8.dp))
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        slices.forEachIndexed { index, value ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.size(12.dp).background(colors[index % colors.size], RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(8.dp))
                Text(labels[index], fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("${value.toInt()}%", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun HorizontalBarChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val maxVal = (values.maxOrNull() ?: 1.0f) * 1.1f

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        values.forEachIndexed { index, valItem ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(labels[index], fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("${valItem.toInt()}", fontSize = 11.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                ) {
                    val progress = valItem / maxVal
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .background(barColor, RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

package com.example.afinal.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Statistics") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(
                    title = "Today",
                    amount = uiState.totalToday,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primaryContainer
                )
                StatCard(
                    title = "This Month",
                    amount = uiState.totalMonth,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.secondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chart Title
            Text("Last 7 Days", style = MaterialTheme.typography.titleMedium)

            // Canvas Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                if (uiState.weeklyData.isNotEmpty()) {
                    BarChart(data = uiState.weeklyData)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Category Breakdown
            Text("Expenses by Category", style = MaterialTheme.typography.titleMedium)

            if (uiState.categoryData.isNotEmpty()) {
                CategoryStatsSection(data = uiState.categoryData)
            } else {
                Text("No data available", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
        }
    }
}

@Composable
fun CategoryStatsSection(data: List<Pair<String, Double>>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            DonutChart(data = data)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        data.forEachIndexed { index, (category, amount) ->
            val color = getChartColor(index)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(color, androidx.compose.foundation.shape.CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(category, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    "$${String.format("%.2f", amount)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DonutChart(data: List<Pair<String, Double>>) {
    val total = data.sumOf { it.second }
    
    Canvas(modifier = Modifier.size(180.dp)) {
        var startAngle = -90f
        val strokeWidth = 30.dp.toPx()
        
        data.forEachIndexed { index, (_, amount) ->
            val sweepAngle = (amount.toFloat() / total.toFloat()) * 360f
            val color = getChartColor(index)
            
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
            )
            
            startAngle += sweepAngle
        }
    }
}

fun getChartColor(index: Int): Color {
    val colors = listOf(
        Color(0xFF4CAF50), // Green
        Color(0xFF2196F3), // Blue
        Color(0xFFFFC107), // Amber
        Color(0xFFF44336), // Red
        Color(0xFF9C27B0), // Purple
        Color(0xFF00BCD4), // Cyan
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF607D8B)  // Blue Grey
    )
    return colors[index % colors.size]
}

@Composable
fun StatCard(
    title: String,
    amount: Double,
    modifier: Modifier = Modifier,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = Color.Black.copy(alpha = 0.6f))
            Text("$${String.format("%.2f", amount)}", style = MaterialTheme.typography.headlineSmall, color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BarChart(data: List<Pair<String, Double>>) { // Pair<Day, Amount>
    val primaryColor = MaterialTheme.colorScheme.primary
    val density = LocalDensity.current
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val maxAmount = data.maxOfOrNull { it.second } ?: 1.0
        // Avoid division by zero
        val safeMax = if (maxAmount <= 0) 1.0 else maxAmount
        
        val barWidth = size.width / (data.size * 2f)
        val spacing = size.width / (data.size * 2f)
        
        val bottomY = size.height - 40f // Leave space for text

        data.forEachIndexed { index, (day, amount) ->
            val x = index * (barWidth + spacing) + spacing / 2
            val barHeight = (amount / safeMax) * (bottomY - 20f) // Top padding 20f
            val topY = bottomY - barHeight.toFloat()

            // Draw Bar
            drawRect(
                color = primaryColor,
                topLeft = Offset(x, topY),
                size = Size(barWidth, barHeight.toFloat())
            )

            // Draw Text (using native canvas for text drawing)
            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    day,
                    x + barWidth / 2,
                    size.height,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.GRAY
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = density.run { 12.dp.toPx() }
                    }
                )
            }
        }
    }
}

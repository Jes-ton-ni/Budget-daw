@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.seatech.mybudgettracker.presentation.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.seatech.mybudgettracker.domain.model.FinancialSummary
import com.seatech.mybudgettracker.presentation.components.ChartItem
import com.seatech.mybudgettracker.presentation.components.ChartPoint
import com.seatech.mybudgettracker.presentation.components.DonutChart
import com.seatech.mybudgettracker.presentation.components.EmptyState
import com.seatech.mybudgettracker.presentation.components.FinancialBarChart
import com.seatech.mybudgettracker.presentation.components.TrendLineChart
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.utils.CurrencyFormatter

private val tabs = listOf("Daily", "Monthly", "Yearly", "Categories", "Growth", "Summary")

@Composable
fun ReportsScreen(viewModel: ReportsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Reports & analytics", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Every Peso. Every Purpose.",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppColors.PesoWiseGreen
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Snapshot header
            state.summary?.let { SnapshotCard(it, state.rangeLabel, state.currencyCode) }
            Spacer(Modifier.height(14.dp))

            // Report tabs
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                tabs.forEachIndexed { index, label ->
                    val selected = state.tab == index
                    Column(
                        modifier = Modifier
                            .clickable { viewModel.selectTab(index) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) AppColors.PesoWiseGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .height(3.dp)
                                .width(if (selected) 44.dp else 0.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) AppColors.PesoWiseGreen else Color.Transparent)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Period selector for period-based reports
            if (state.tab in listOf(0, 3, 5)) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    listOf("7D" to "7 days", "30D" to "30 days", "90D" to "90 days", "MONTH" to "This month", "YEAR" to "This year")
                        .forEach { (value, label) ->
                            FilterChip(
                                selected = state.range == value,
                                onClick = { viewModel.setRange(value) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppColors.PesoWiseGreen.copy(alpha = 0.14f),
                                    selectedLabelColor = AppColors.PesoWiseGreen
                                ),
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                }
                Spacer(Modifier.height(12.dp))
            }

            when (state.tab) {
                0 -> {
                    ReportCard(
                        title = "Daily cash flow",
                        subtitle = "Income, expenses and net savings for each day in ${state.rangeLabel.lowercase()}"
                    ) {
                        BarLegend()
                        val items = state.daily.map { ChartItem(it.label, it.incomeCents, it.expenseCents, it.netCents) }
                        FinancialBarChart(items, state.currencyCode)
                    }
                }
                1 -> {
                    ReportCard(title = "Monthly performance", subtitle = "Last 12 months compared") {
                        BarLegend()
                        FinancialBarChart(
                            state.monthly.map { ChartItem(it.label, it.incomeCents, it.expenseCents, it.netCents) },
                            state.currencyCode
                        )
                    }
                }
                2 -> {
                    ReportCard(
                        title = "Year at a glance",
                        subtitle = "${state.yearly.firstOrNull()?.year ?: ""} monthly comparison"
                    ) {
                        BarLegend()
                        FinancialBarChart(
                            state.yearly.map { ChartItem(it.label, it.incomeCents, it.expenseCents, it.netCents) },
                            state.currencyCode
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    state.summary?.let { SummaryMetrics(it, state.currencyCode) }
                }
                3 -> {
                    ReportCard(title = "Where your money went", subtitle = "Expense distribution by category") {
                        DonutChart(state.categories, state.currencyCode)
                    }
                }
                4 -> {
                    ReportCard(title = "Savings trajectory", subtitle = "Accumulated net savings over the last 12 months") {
                        TrendLineChart(state.growth.map { ChartPoint(it.label, it.netCents) }, state.currencyCode)
                    }
                }
                5 -> {
                    state.summary?.let { SummaryMetrics(it, state.currencyCode) }
                        ?: EmptyState("No data in this period.")
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SnapshotCard(summary: FinancialSummary, rangeLabel: String, currency: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(AppColors.PesoWiseGreen, Color(0xFF045C43))))
            .padding(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "FINANCIAL SNAPSHOT",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(rangeLabel, color = Color.White, fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row {
                SnapshotMetric("Income", CurrencyFormatter.compact(summary.totalIncomeCents, currency), Color.White, Modifier.weight(1f))
                SnapshotMetric("Expenses", CurrencyFormatter.compact(summary.totalExpensesCents, currency), Color(0xFFFFB3B3), Modifier.weight(1f))
                SnapshotMetric(
                    "Net savings",
                    CurrencyFormatter.compact(summary.netSavingsCents, currency),
                    AppColors.PesoWiseGold,
                    Modifier.weight(1f),
                    center = true
                )
            }
        }
    }
}

@Composable
private fun SnapshotMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    center: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ReportCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun BarLegend() {
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        LegendItem("Income", AppColors.Income)
        LegendItem("Expenses", AppColors.Expense)
        LegendItem("Net", AppColors.Savings)
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SummaryMetrics(summary: FinancialSummary, currency: String) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Total income", CurrencyFormatter.format(summary.totalIncomeCents, currency), Icons.Default.TrendingDown, AppColors.Income, modifier = Modifier.weight(1f))
            MetricTile("Total expenses", CurrencyFormatter.format(summary.totalExpensesCents, currency), Icons.Default.TrendingUp, AppColors.Expense, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Net savings", CurrencyFormatter.format(summary.netSavingsCents, currency), Icons.Default.Savings, AppColors.Savings, modifier = Modifier.weight(1f))
            MetricTile("Savings rate", "%.1f%%".format(summary.savingsRatePercent), Icons.Default.Percent, AppColors.PesoWiseGreen, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Highest spend day", summary.highestSpendingDayLabel, Icons.Default.CalendarMonth, AppColors.Warning, modifier = Modifier.weight(1f))
            MetricTile("Top category", summary.highestCategory, Icons.Default.Category, AppColors.Warning, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Avg. daily", CurrencyFormatter.format(summary.averageDailyExpenseCents, currency), Icons.Default.Today, AppColors.Expense, modifier = Modifier.weight(1f))
            MetricTile("Avg. monthly", CurrencyFormatter.format(summary.averageMonthlyExpenseCents, currency), Icons.Default.CalendarMonth, AppColors.Expense, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, icon: ImageVector, tint: Color, modifier: Modifier = Modifier) {
    Card(
        modifier.clip(RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (value.startsWith("-")) AppColors.Expense else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Start,
                maxLines = 2
            )
        }
    }
}

package com.seatech.mybudgettracker.presentation.savings

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.seatech.mybudgettracker.presentation.components.ChartPoint
import com.seatech.mybudgettracker.presentation.components.CurrencyTextField
import com.seatech.mybudgettracker.presentation.components.EmptyState
import com.seatech.mybudgettracker.presentation.components.ProgressBar
import com.seatech.mybudgettracker.presentation.components.SectionTitle
import com.seatech.mybudgettracker.presentation.components.SummaryCard
import com.seatech.mybudgettracker.presentation.components.TrendLineChart
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import com.seatech.mybudgettracker.utils.DateUtils
import java.util.Calendar

@Composable
fun SavingsScreen(viewModel: SavingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val allocations by viewModel.allocations.collectAsState()
    val context = LocalContext.current
    var showGoalDialog by remember { mutableStateOf(false) }
    var editingGoalId by remember { mutableStateOf(0L) }
    var goalName by remember { mutableStateOf("") }
    var targetInput by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf(System.currentTimeMillis() + 90L * 86_400_000L) }
    var notes by remember { mutableStateOf("") }
    var selectedGoalId by remember { mutableStateOf(0L) }
    var allocationInput by remember { mutableStateOf("") }

    LaunchedEffect(state.message) { if (state.message != null) viewModel.clearMessage() }

    Scaffold(floatingActionButton = {
        FloatingActionButton(
            onClick = {
                editingGoalId = 0L
                goalName = ""; targetInput = ""; notes = ""
                targetDate = System.currentTimeMillis() + 90L * 86_400_000L
                showGoalDialog = true
            },
            containerColor = AppColors.Emerald,
            contentColor = Color.White
        ) { Icon(Icons.Default.Add, contentDescription = "New savings goal") }
    }) { padding ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp)
        ) {
            Text("Savings overview", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Net savings = all income − all expenses. Goal allocations are tracked separately and are never expenses.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard(
                    "Total net savings",
                    CurrencyFormatter.format(state.overview?.totalNetCents ?: 0L, state.currencyCode),
                    Icons.Default.Add,
                    AppColors.Savings,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    "Savings rate",
                    "%.1f%%".format(state.overview?.savingsRatePercent ?: 0f),
                    Icons.Default.Add,
                    AppColors.Emerald,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard("This month", CurrencyFormatter.format(state.overview?.monthlyNetCents ?: 0L, state.currencyCode), Icons.Default.Add, AppColors.Income, Modifier.weight(1f))
                SummaryCard("Today", CurrencyFormatter.format(state.overview?.dailyNetCents ?: 0L, state.currencyCode), Icons.Default.Add, AppColors.Warning, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            SummaryCard(
                "This year",
                CurrencyFormatter.format(state.overview?.yearlyNetCents ?: 0L, state.currencyCode),
                Icons.Default.Add,
                AppColors.Savings,
                modifier = Modifier.fillMaxWidth(),
                subtitle = "Monthly growth: ${CurrencyFormatter.format(state.overview?.monthlyGrowthCents ?: 0L, state.currencyCode)}"
            )
            Spacer(Modifier.height(16.dp))

            SectionTitle("Savings growth (12 months)")
            Card(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(12.dp)) {
                    TrendLineChart(
                        points = (state.overview?.growthSeries ?: emptyList()).map {
                            ChartPoint(it.label, it.netCents)
                        },
                        currencyCode = state.currencyCode
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            SectionTitle("Savings goals (${state.goals.size})")
            if (state.goals.isEmpty()) {
                EmptyState("No goals yet. Tap + to create one, e.g. New Laptop — ₱40,000.")
            }
            state.goals.forEach { goal ->
                val percent = goal.percent.coerceIn(0f, 100f)
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(goal.goal.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = {
                                editingGoalId = goal.goal.id
                                goalName = goal.goal.name
                                targetInput = CurrencyFormatter.format(goal.goal.targetCents).replace(CurrencyFormatter.symbol("PHP"), "").trim()
                                notes = goal.goal.notes
                                targetDate = goal.goal.targetDate
                                showGoalDialog = true
                            }) { Text("Edit") }
                            IconButton(onClick = { viewModel.archiveGoal(goal.goal.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Archive goal", tint = AppColors.Expense)
                            }
                        }
                        Text(
                            "${CurrencyFormatter.format(goal.goal.savedCents, state.currencyCode)} of ${
                                CurrencyFormatter.format(goal.goal.targetCents, state.currencyCode)
                            } • ${percent.toInt()}%",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Remaining: ${CurrencyFormatter.format(goal.remainingCents, state.currencyCode)}  •  Target: ${DateUtils.formatDate(goal.goal.targetDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        ProgressBar(percent, AppColors.Emerald)
                        Spacer(Modifier.height(8.dp))
                        Row {
                            TextButton(onClick = {
                                selectedGoalId = goal.goal.id
                                viewModel.selectGoal(goal.goal.id)
                                allocationInput = ""
                            }) { Text("Add money") }
                            TextButton(onClick = {
                                selectedGoalId = goal.goal.id
                                viewModel.selectGoal(goal.goal.id)
                            }) { Text("History") }
                        }
                        if (selectedGoalId == goal.goal.id) {
                            Spacer(Modifier.height(6.dp))
                            CurrencyTextField("Amount to allocate", allocationInput, { allocationInput = it }, state.currencyCode)
                            Row {
                                Button(onClick = {
                                    viewModel.addAllocation(goal.goal.id, allocationInput, "")
                                    allocationInput = ""
                                }) { Text("Save allocation") }
                                Spacer(Modifier.width(8.dp))
                                TextButton(onClick = { selectedGoalId = 0L }) { Text("Close") }
                            }
                            allocations.take(5).forEach { allocation ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                    Text(DateUtils.formatDate(allocation.date), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                    Text(CurrencyFormatter.format(allocation.amountCents, state.currencyCode), style = MaterialTheme.typography.bodySmall)
                                    IconButton(onClick = { viewModel.deleteAllocation(allocation) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove allocation", modifier = Modifier.height(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }

    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text(if (editingGoalId == 0L) "New savings goal" else "Edit savings goal") },
            text = {
                Column {
                    OutlinedTextField(value = goalName, onValueChange = { goalName = it }, label = { Text("Goal name") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    CurrencyTextField("Target amount", targetInput, { targetInput = it }, state.currencyCode)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = targetDate }
                        DatePickerDialog(
                            context,
                            { _, year, month, day -> targetDate = Calendar.getInstance().apply { set(year, month, day) }.timeInMillis },
                            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }) { Text("Target date: ${DateUtils.formatDate(targetDate)}") }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveGoal(goalName, targetInput, targetDate, notes, editingGoalId)
                    showGoalDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showGoalDialog = false }) { Text("Cancel") } }
        )
    }
}


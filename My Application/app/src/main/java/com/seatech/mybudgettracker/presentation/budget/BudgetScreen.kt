package com.seatech.mybudgettracker.presentation.budget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.seatech.mybudgettracker.domain.model.BudgetLevel
import com.seatech.mybudgettracker.presentation.components.BudgetLevelBanner
import com.seatech.mybudgettracker.presentation.components.ConfirmDialog
import com.seatech.mybudgettracker.presentation.components.CurrencyTextField
import com.seatech.mybudgettracker.presentation.components.MonthSelector
import com.seatech.mybudgettracker.presentation.components.ProgressBar
import com.seatech.mybudgettracker.presentation.components.SectionTitle
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.utils.CurrencyFormatter

@Composable
fun BudgetScreen(viewModel: BudgetViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var monthlyInput by remember { mutableStateOf("") }
    var editingCategory by remember { mutableStateOf<String?>(null) }
    var categoryInput by remember { mutableStateOf("") }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(state.monthlyBudgetCents) {
        monthlyInput = if (state.monthlyBudgetCents > 0)
            CurrencyFormatter.format(state.monthlyBudgetCents).replace(CurrencyFormatter.symbol("PHP"), "").trim()
        else ""
    }
    LaunchedEffect(state.message) {
        if (state.message != null) viewModel.clearMessage()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        MonthSelector(
            label = state.monthLabel,
            onPrevious = { viewModel.moveMonth(-1) },
            onNext = { viewModel.moveMonth(1) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(12.dp))

        Card(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp)) {
                SectionTitle("Monthly budget")
                CurrencyTextField(
                    "Budget amount",
                    monthlyInput,
                    { monthlyInput = it },
                    state.currencyCode
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = { viewModel.saveMonthlyBudget(monthlyInput) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save monthly budget")
                }
                Spacer(Modifier.height(16.dp))
                Row {
                    Column(Modifier.weight(1f)) {
                        Text("Spent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(CurrencyFormatter.format(state.spentCents, state.currencyCode), fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Remaining", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            CurrencyFormatter.format(state.monthlyBudgetCents - state.spentCents, state.currencyCode),
                            fontWeight = FontWeight.Bold,
                            color = if (state.spentCents > state.monthlyBudgetCents) AppColors.Expense else AppColors.Emerald
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                ProgressBar(
                    state.usagePercent,
                    when (state.level) {
                        BudgetLevel.EXCEEDED -> AppColors.Expense
                        BudgetLevel.WARNING, BudgetLevel.APPROACHING -> AppColors.Warning
                        else -> AppColors.Emerald
                    }
                )
                Spacer(Modifier.height(4.dp))
                Text("${state.usagePercent.toInt()}% used", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(8.dp))
                BudgetLevelBanner(
                    state.level, state.usagePercent, state.spentCents,
                    state.monthlyBudgetCents, state.currencyCode
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle("Category budgets")
        state.rows.forEach { row ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(row.category, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {
                            editingCategory = row.category
                            categoryInput = if (row.budgetCents > 0)
                                CurrencyFormatter.format(row.budgetCents).replace(CurrencyFormatter.symbol("PHP"), "").trim()
                            else ""
                        }) { Text("Edit") }
                        if (row.budgetId != null) {
                            TextButton(onClick = { pendingDeleteId = row.budgetId }) { Text("Remove") }
                        }
                    }
                    Text(
                        "${CurrencyFormatter.format(row.spentCents, state.currencyCode)} spent of ${
                            if (row.budgetCents > 0) CurrencyFormatter.format(row.budgetCents, state.currencyCode) else "no budget"
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    ProgressBar(
                        row.usagePercent,
                        when {
                            row.budgetCents <= 0 -> MaterialTheme.colorScheme.outline
                            row.usagePercent >= 100f -> AppColors.Expense
                            row.usagePercent >= 75f -> AppColors.Warning
                            else -> AppColors.Emerald
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(80.dp))
    }

    editingCategory?.let { category ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { editingCategory = null },
            title = { Text("Budget for $category") },
            text = {
                CurrencyTextField("Amount", categoryInput, { categoryInput = it }, state.currencyCode)
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveCategoryBudget(category, categoryInput)
                    editingCategory = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingCategory = null }) { Text("Cancel") } }
        )
    }

    pendingDeleteId?.let { id ->
        ConfirmDialog(
            title = "Remove category budget?",
            message = "The spending records will not be affected.",
            onConfirm = { viewModel.deleteCategoryBudget(id) },
            onDismiss = { pendingDeleteId = null }
        )
    }
}

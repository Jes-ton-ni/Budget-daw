package com.seatech.mybudgettracker.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.seatech.mybudgettracker.navigation.Routes
import com.seatech.mybudgettracker.navigation.navigateToTab
import com.seatech.mybudgettracker.presentation.components.AddFloatingButton
import com.seatech.mybudgettracker.presentation.components.BudgetLevelBanner
import com.seatech.mybudgettracker.presentation.components.EmptyState
import com.seatech.mybudgettracker.presentation.components.MonthSelector
import com.seatech.mybudgettracker.presentation.components.ProgressBar
import com.seatech.mybudgettracker.presentation.components.QuickActionButton
import com.seatech.mybudgettracker.presentation.components.SectionTitle
import com.seatech.mybudgettracker.presentation.components.SummaryCard
import com.seatech.mybudgettracker.presentation.components.TransactionRow
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.utils.CurrencyFormatter

@Composable
fun DashboardScreen(navController: NavController, viewModel: DashboardViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val summary = state.summary
    val currency = state.currencyCode

    Scaffold(floatingActionButton = { AddFloatingButton { navController.navigate(Routes.editTransaction(0L)) } }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                MonthSelector(
                    label = state.monthLabel,
                    onPrevious = { viewModel.moveMonth(-1) },
                    onNext = { viewModel.moveMonth(1) }
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
            Spacer(Modifier.height(12.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(AppColors.Navy, AppColors.NavyDark)))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Total balance", color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        CurrencyFormatter.format(summary?.balanceCents ?: 0L, currency),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
                    )
                    if (state.fundCount > 0) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Across ${state.fundCount} fund${if (state.fundCount == 1) "" else "s"}",
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text("Income this month", color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
                            Text(
                                CurrencyFormatter.format(summary?.monthlyIncomeCents ?: 0L, currency),
                                color = AppColors.EmeraldLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Expenses this month", color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
                            Text(
                                CurrencyFormatter.format(summary?.monthlyExpensesCents ?: 0L, currency),
                                color = Color(0xFFFF9A9A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCard(
                    "Total savings",
                    CurrencyFormatter.format(summary?.netSavingsCents ?: 0L, currency),
                    Icons.Default.Savings,
                    AppColors.Savings,
                    modifier = Modifier.weight(1f),
                    subtitle = "Net income − expenses"
                )
                SummaryCard(
                    "Today's expenses",
                    CurrencyFormatter.format(summary?.todayExpensesCents ?: 0L, currency),
                    Icons.Default.CalendarMonth,
                    AppColors.Expense,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))

            androidx.compose.material3.Card(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("Monthly budget", actionText = "Edit") { navController.navigateToTab(Routes.BUDGET) }
                    Text(
                        CurrencyFormatter.format(summary?.remainingBudgetCents ?: 0L, currency),
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if ((summary?.remainingBudgetCents ?: 0L) < 0) AppColors.Expense else AppColors.Emerald
                    )
                    Text("remaining of ${CurrencyFormatter.format(summary?.monthlyBudgetCents ?: 0L, currency)}", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(12.dp))
                    ProgressBar(
                        progress = summary?.budgetUsagePercent ?: 0f,
                        color = when (summary?.budgetLevel) {
                            com.seatech.mybudgettracker.domain.model.BudgetLevel.EXCEEDED -> AppColors.Expense
                            com.seatech.mybudgettracker.domain.model.BudgetLevel.WARNING,
                            com.seatech.mybudgettracker.domain.model.BudgetLevel.APPROACHING -> AppColors.Warning
                            else -> AppColors.Emerald
                        }
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("${(summary?.budgetUsagePercent ?: 0f).toInt()}% consumed", style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                    summary?.let {
                        Spacer(Modifier.height(10.dp))
                        BudgetLevelBanner(it.budgetLevel, it.budgetUsagePercent, it.monthlyExpensesCents, it.monthlyBudgetCents, currency)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            androidx.compose.material3.Card(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { navController.navigateToTab(Routes.FUNDS) },
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
                            .background(AppColors.PesoWiseGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = AppColors.PesoWiseGreen, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Funds", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("${state.fundCount} account(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(CurrencyFormatter.format(state.fundTotalCents, currency), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))

            SectionTitle("Quick actions")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionButton("Add\nexpense", Icons.Default.TrendingUp, AppColors.Expense,
                    { navController.navigate(Routes.editTransaction(0L)) }, Modifier.weight(1f))
                QuickActionButton("Add\nincome", Icons.Default.TrendingDown, AppColors.Income,
                    { navController.navigate(Routes.editTransaction(0L, "INCOME")) }, Modifier.weight(1f))
                QuickActionButton("Set\nbudget", Icons.Default.AccountBalanceWallet, AppColors.Savings,
                    { navController.navigateToTab(Routes.BUDGET) }, Modifier.weight(1f))
                QuickActionButton("Reports", Icons.Default.Assessment, AppColors.Emerald,
                    { navController.navigateToTab(Routes.REPORTS) }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))

            SectionTitle("Recent transactions", actionText = "View all") { navController.navigateToTab(Routes.TRANSACTIONS) }
            val recent = summary?.recentTransactions.orEmpty()
            if (recent.isEmpty()) {
                EmptyState("No transactions yet. Tap + to record your first purchase or income.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recent.forEach { TransactionRow(it, currency, onClick = { navController.navigate(Routes.editTransaction(it.id)) }) }
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

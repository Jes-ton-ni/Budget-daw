package com.seatech.mybudgettracker.domain.model

data class DashboardSummary(
    val balanceCents: Long,
    val monthlyIncomeCents: Long,
    val monthlyExpensesCents: Long,
    val netSavingsCents: Long,
    val todayExpensesCents: Long,
    val monthlyBudgetCents: Long,
    val remainingBudgetCents: Long,
    val budgetUsagePercent: Float,
    val budgetLevel: BudgetLevel,
    val recentTransactions: List<Transaction>
)

data class DailyPoint(
    val date: Long,
    val label: String,
    val incomeCents: Long,
    val expenseCents: Long,
    val netCents: Long
)

data class MonthlyPoint(
    val year: Int,
    val month: Int,
    val label: String,
    val incomeCents: Long,
    val expenseCents: Long,
    val netCents: Long
)

data class CategoryShare(
    val category: String,
    val amountCents: Long,
    val percent: Float
)

data class FinancialSummary(
    val totalIncomeCents: Long,
    val totalExpensesCents: Long,
    val netSavingsCents: Long,
    val highestSpendingDayLabel: String,
    val highestSpendingDayCents: Long,
    val highestCategory: String,
    val highestCategoryCents: Long,
    val averageDailyExpenseCents: Long,
    val averageMonthlyExpenseCents: Long,
    val savingsRatePercent: Float
)

data class SavingsOverview(
    val dailyNetCents: Long,
    val monthlyNetCents: Long,
    val yearlyNetCents: Long,
    val totalNetCents: Long,
    val savingsRatePercent: Float,
    val monthlyGrowthCents: Long,
    val growthSeries: List<MonthlyPoint>
)

package com.seatech.mybudgettracker.domain.usecase

import com.seatech.mybudgettracker.domain.model.BudgetLevel
import com.seatech.mybudgettracker.domain.model.CategoryShare
import com.seatech.mybudgettracker.domain.model.DashboardSummary
import com.seatech.mybudgettracker.domain.model.FinancialSummary
import com.seatech.mybudgettracker.domain.model.MonthlyPoint
import com.seatech.mybudgettracker.domain.model.SavingsOverview
import com.seatech.mybudgettracker.domain.model.Transaction
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.utils.DateUtils
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

object BudgetCalculator {
    fun usagePercent(spentCents: Long, budgetCents: Long): Float =
        if (budgetCents <= 0L) 0f else (spentCents.toFloat() / budgetCents.toFloat()) * 100f

    fun remaining(spentCents: Long, budgetCents: Long): Long = budgetCents - spentCents

    fun level(spentCents: Long, budgetCents: Long): BudgetLevel {
        if (budgetCents <= 0L) return BudgetLevel.NONE
        val percent = usagePercent(spentCents, budgetCents)
        return when {
            percent >= 100f -> BudgetLevel.EXCEEDED
            percent >= 90f -> BudgetLevel.WARNING
            percent >= 75f -> BudgetLevel.APPROACHING
            else -> BudgetLevel.NORMAL
        }
    }
}

object SavingsCalculator {
    /** signed contribution of a transaction to net savings */
    fun signedCents(transaction: Transaction): Long =
        if (transaction.type == TransactionType.INCOME) transaction.amountCents else -transaction.amountCents

    fun netSavings(transactions: List<Transaction>): Long = transactions.sumOf { signedCents(it) }

    fun totalIncome(transactions: List<Transaction>): Long =
        transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }

    fun totalExpenses(transactions: List<Transaction>): Long =
        transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }

    /** Returns 0 when there is no income, so zero-income months never divide by zero. */
    fun savingsRatePercent(netCents: Long, incomeCents: Long): Float =
        if (incomeCents <= 0L) 0f else (netCents.toFloat() / incomeCents.toFloat()) * 100f
}

class DashboardCalculator @Inject constructor() {
    fun calculate(
        transactions: List<Transaction>,
        year: Int,
        month: Int,
        monthlyBudgetCents: Long,
        openingBalanceCents: Long,
        fundBalanceCents: Long? = null,
        now: Long = System.currentTimeMillis()
    ): DashboardSummary {
        val monthStart = DateUtils.startOfMonth(year, month)
        val monthEnd = DateUtils.endOfMonth(year, month)
        val monthly = transactions.filter { it.date in monthStart..monthEnd }
        val income = SavingsCalculator.totalIncome(monthly)
        val expenses = SavingsCalculator.totalExpenses(monthly)
        val todayKey = DateUtils.dayKey(now)
        val todayExpenses = transactions.filter {
            it.type == TransactionType.EXPENSE && DateUtils.dayKey(it.date) == todayKey
        }.sumOf { it.amountCents }
        val netAll = SavingsCalculator.netSavings(transactions)

        return DashboardSummary(
            // When funds exist, total balance is the sum of fund balances.
            // The legacy opening-balance calculation is only a fallback for installs
            // that have no funds yet.
            balanceCents = fundBalanceCents ?: (openingBalanceCents + netAll),
            monthlyIncomeCents = income,
            monthlyExpensesCents = expenses,
            netSavingsCents = netAll,
            todayExpensesCents = todayExpenses,
            monthlyBudgetCents = monthlyBudgetCents,
            remainingBudgetCents = BudgetCalculator.remaining(expenses, monthlyBudgetCents),
            budgetUsagePercent = BudgetCalculator.usagePercent(expenses, monthlyBudgetCents),
            budgetLevel = BudgetCalculator.level(expenses, monthlyBudgetCents),
            recentTransactions = transactions.sortedByDescending { it.date }.take(6)
        )
    }
}

class SavingsCalculatorUseCase @Inject constructor() {
    fun calculate(
        transactions: List<Transaction>,
        now: Long = System.currentTimeMillis()
    ): SavingsOverview {
        val today = DateUtils.startOfDay(now)..DateUtils.endOfDay(now)
        val currentYearMonth = DateUtils.yearMonthOf(now)
        val monthRange = DateUtils.monthRange(currentYearMonth.year, currentYearMonth.monthValue)
        val yearRange = DateUtils.yearRange(currentYearMonth.year)

        val dailyNet = SavingsCalculator.netSavings(transactions.filter { it.date in today })
        val monthlyNet = SavingsCalculator.netSavings(transactions.filter { it.date in monthRange })
        val yearlyNet = SavingsCalculator.netSavings(transactions.filter { it.date in yearRange })
        val totalNet = SavingsCalculator.netSavings(transactions)
        val monthlyIncome = SavingsCalculator.totalIncome(transactions.filter { it.date in monthRange })

        val previousMonth = YearMonth.now().minusMonths(1)
        val previousRange = DateUtils.monthRange(previousMonth.year, previousMonth.monthValue)
        val previousNet = SavingsCalculator.netSavings(transactions.filter { it.date in previousRange })

        return SavingsOverview(
            dailyNetCents = dailyNet,
            monthlyNetCents = monthlyNet,
            yearlyNetCents = yearlyNet,
            totalNetCents = totalNet,
            savingsRatePercent = SavingsCalculator.savingsRatePercent(totalNet, SavingsCalculator.totalIncome(transactions)),
            monthlyGrowthCents = monthlyNet - previousNet,
            growthSeries = growthSeries(transactions, currentYearMonth.year, currentYearMonth.monthValue, 12)
        )
    }

    fun growthSeries(
        transactions: List<Transaction>,
        endYear: Int,
        endMonth: Int,
        months: Int
    ): List<MonthlyPoint> {
        val start = YearMonth.of(endYear, endMonth).minusMonths(months - 1L)
        var running = transactions.filter {
            it.date < DateUtils.startOfMonth(start.year, start.monthValue)
        }.sumOf { SavingsCalculator.signedCents(it) }

        return (0 until months).map { index ->
            val ym = start.plusMonths(index.toLong())
            val range = DateUtils.monthRange(ym.year, ym.monthValue)
            val inMonth = transactions.filter { it.date in range }
            val income = SavingsCalculator.totalIncome(inMonth)
            val expense = SavingsCalculator.totalExpenses(inMonth)
            running += income - expense
            MonthlyPoint(
                year = ym.year,
                month = ym.monthValue,
                label = ym.format(java.time.format.DateTimeFormatter.ofPattern("MMM")) ,
                incomeCents = income,
                expenseCents = expense,
                netCents = running
            )
        }
    }
}

class ReportsCalculator @Inject constructor() {

    fun dailySeries(transactions: List<Transaction>, start: Long, end: Long): List<com.seatech.mybudgettracker.domain.model.DailyPoint> {
        val startDate = DateUtils.localDateOf(start)
        val endDate = DateUtils.localDateOf(end)
        val days = minOf(java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1, 370)
        val byDay = transactions.groupBy { DateUtils.dayKey(it.date) }
        return (0 until days).map { offset ->
            val date = startDate.plusDays(offset)
            val list = byDay[date.toString()].orEmpty()
            val income = SavingsCalculator.totalIncome(list)
            val expense = SavingsCalculator.totalExpenses(list)
            com.seatech.mybudgettracker.domain.model.DailyPoint(
                date = date.atStartOfDay(ZoneIdCompat.zone).toInstant().toEpochMilli(),
                label = date.format(java.time.format.DateTimeFormatter.ofPattern("MMM d")),
                incomeCents = income,
                expenseCents = expense,
                netCents = income - expense
            )
        }
    }

    fun monthlySeries(transactions: List<Transaction>, endYear: Int, endMonth: Int, months: Int): List<MonthlyPoint> {
        val start = YearMonth.of(endYear, endMonth).minusMonths(months - 1L)
        return (0 until months).map { index ->
            val ym = start.plusMonths(index.toLong())
            val range = DateUtils.monthRange(ym.year, ym.monthValue)
            val list = transactions.filter { it.date in range }
            MonthlyPoint(
                year = ym.year,
                month = ym.monthValue,
                label = ym.format(java.time.format.DateTimeFormatter.ofPattern("MMM yy")),
                incomeCents = SavingsCalculator.totalIncome(list),
                expenseCents = SavingsCalculator.totalExpenses(list),
                netCents = SavingsCalculator.netSavings(list)
            )
        }
    }

    fun categoryBreakdown(transactions: List<Transaction>): List<CategoryShare> {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
        val total = expenses.sumOf { it.amountCents }
        if (total <= 0L) return emptyList()
        return expenses.groupBy { it.category }
            .map { (name, list) ->
                val amount = list.sumOf { it.amountCents }
                CategoryShare(name, amount, amount * 100f / total.toFloat())
            }
            .sortedByDescending { it.amountCents }
    }

    fun financialSummary(
        transactions: List<Transaction>,
        start: Long,
        end: Long,
        monthsInPeriod: Int
    ): FinancialSummary {
        val income = SavingsCalculator.totalIncome(transactions)
        val expenses = SavingsCalculator.totalExpenses(transactions)
        val days = maxOf(1, java.time.temporal.ChronoUnit.DAYS.between(
            DateUtils.localDateOf(start), DateUtils.localDateOf(end)
        ) + 1)
        val byDay = transactions.filter { it.type == TransactionType.EXPENSE }
            .groupBy { DateUtils.dayKey(it.date) }
            .mapValues { (_, list) -> list.sumOf { it.amountCents } }
        val highestDay = byDay.maxByOrNull { it.value }
        val highestCategory = categoryBreakdown(transactions).firstOrNull()
        return FinancialSummary(
            totalIncomeCents = income,
            totalExpensesCents = expenses,
            netSavingsCents = income - expenses,
            highestSpendingDayLabel = highestDay?.key ?: "—",
            highestSpendingDayCents = highestDay?.value ?: 0L,
            highestCategory = highestCategory?.category ?: "—",
            highestCategoryCents = highestCategory?.amountCents ?: 0L,
            averageDailyExpenseCents = expenses / days,
            averageMonthlyExpenseCents = expenses / maxOf(1, monthsInPeriod),
            savingsRatePercent = SavingsCalculator.savingsRatePercent(income - expenses, income)
        )
    }
}

private object ZoneIdCompat {
    val zone: java.time.ZoneId get() = java.time.ZoneId.systemDefault()
}

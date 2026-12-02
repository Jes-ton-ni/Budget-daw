package com.seatech.mybudgettracker

import com.seatech.mybudgettracker.domain.model.BudgetLevel
import com.seatech.mybudgettracker.domain.model.Transaction
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.domain.usecase.BudgetCalculator
import com.seatech.mybudgettracker.domain.usecase.DashboardCalculator
import com.seatech.mybudgettracker.domain.usecase.ReportsCalculator
import com.seatech.mybudgettracker.domain.usecase.SavingsCalculator
import com.seatech.mybudgettracker.domain.usecase.SavingsCalculatorUseCase
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import com.seatech.mybudgettracker.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class FinancialCalculatorTest {

    private fun tx(
        id: Long,
        description: String,
        pesos: Long,
        cents: Long = 0,
        type: TransactionType,
        category: String = "Other",
        date: Long
    ) = Transaction(
        id = id,
        description = description,
        amountCents = pesos * 100 + cents,
        type = type,
        category = category,
        date = date,
        paymentMethod = "Cash",
        notes = "",
        createdAt = date
    )

    private val march = YearMonth.of(2025, 3)
    private val marchStart = DateUtils.startOfMonth(march.year, march.monthValue)
    private val marchEnd = DateUtils.endOfMonth(march.year, march.monthValue)
    private val aprilStart = DateUtils.startOfMonth(2025, 4)

    @Test
    fun incomeExpenseAndNetSavings_areCalculatedInCentavos() {
        val transactions = listOf(
            tx(1, "Salary", 20_000, type = TransactionType.INCOME, date = marchStart + 1),
            tx(2, "Bonus", 1_500, 50, TransactionType.INCOME, date = marchStart + 2),
            tx(3, "Groceries", 2_500, 25, TransactionType.EXPENSE, date = marchStart + 3),
            tx(4, "Rent", 6_000, type = TransactionType.EXPENSE, date = marchStart + 4)
        )
        assertEquals(21_500_50L, SavingsCalculator.totalIncome(transactions))
        assertEquals(8_500_25L, SavingsCalculator.totalExpenses(transactions))
        assertEquals(13_000_25L, SavingsCalculator.netSavings(transactions))
    }

    @Test
    fun zeroIncomeMonth_hasZeroSavingsRateAndNoDivisionError() {
        val expenses = listOf(
            tx(1, "Food", 500, type = TransactionType.EXPENSE, date = marchStart + 1)
        )
        val net = SavingsCalculator.netSavings(expenses)
        assertEquals(-50_000L, net)
        assertEquals(0f, SavingsCalculator.savingsRatePercent(net, 0L), 0.001f)
    }

    @Test
    fun budgetConsumptionLevels_matchWarnings() {
        assertEquals(BudgetLevel.NONE, BudgetCalculator.level(1_000_00L, 0L))
        assertEquals(BudgetLevel.NORMAL, BudgetCalculator.level(4_999_00L, 10_000_00L))
        assertEquals(BudgetLevel.APPROACHING, BudgetCalculator.level(7_500_00L, 10_000_00L))
        assertEquals(BudgetLevel.WARNING, BudgetCalculator.level(9_000_00L, 10_000_00L))
        assertEquals(BudgetLevel.EXCEEDED, BudgetCalculator.level(10_000_00L, 10_000_00L))
        assertEquals(75f, BudgetCalculator.usagePercent(7_500_00L, 10_000_00L), 0.001f)
        assertEquals(2_500_00L, BudgetCalculator.remaining(7_500_00L, 10_000_00L))
    }

    @Test
    fun dashboardRespectsMonthBoundariesAndOpeningBalance() {
        val transactions = listOf(
            tx(1, "March salary", 30_000, type = TransactionType.INCOME, date = marchStart + 10),
            tx(2, "March expense", 4_000, type = TransactionType.EXPENSE, date = marchEnd - 1),
            tx(3, "April salary", 30_000, type = TransactionType.INCOME, date = aprilStart + 1)
        )
        val summary = DashboardCalculator().calculate(
            transactions = transactions,
            year = 2025,
            month = 3,
            monthlyBudgetCents = 20_000_00L,
            openingBalanceCents = 5_000_00L,
            now = marchStart + 15
        )
        assertEquals(30_000_00L, summary.monthlyIncomeCents)
        assertEquals(4_000_00L, summary.monthlyExpensesCents)
        assertEquals(5_000_00L + 60_000_00L - 4_000_00L, summary.balanceCents)
        assertEquals(20f, summary.budgetUsagePercent, 0.001f)
        assertEquals(16_000_00L, summary.remainingBudgetCents)
    }

    @Test
    fun editedHistoricalTransaction_changesReportsImmediately() {
        val before = listOf(tx(1, "Food", 1_000, type = TransactionType.EXPENSE, date = marchStart + 1))
        val after = before.map { it.copy(amountCents = 2_500_00L) }
        val calculator = ReportsCalculator()
        assertEquals(100_000L, calculator.categoryBreakdown(before).first().amountCents)
        assertEquals(250_000L, calculator.categoryBreakdown(after).first().amountCents)
    }

    @Test
    fun categoryPercentagesComeFromActualExpenses() {
        val expenses = listOf(
            tx(1, "Lunch", 300, type = TransactionType.EXPENSE, category = "Food", date = marchStart + 1),
            tx(2, "Groceries", 100, type = TransactionType.EXPENSE, category = "Groceries", date = marchStart + 2),
            tx(3, "Jeepney", 100, type = TransactionType.EXPENSE, category = "Transportation", date = marchStart + 3)
        )
        val shares = ReportsCalculator().categoryBreakdown(expenses)
        assertEquals(3, shares.size)
        assertEquals("Food", shares.first().category)
        assertEquals(60f, shares.first().percent, 0.001f)
    }

    @Test
    fun savingsGrowthAccumulatesPreviousPeriodsIncludingNegativeMonths() {
        val transactions = listOf(
            tx(1, " January income", 10_000, type = TransactionType.INCOME, date = DateUtils.startOfMonth(2025, 1) + 1),
            tx(2, "January expense", 3_000, type = TransactionType.EXPENSE, date = DateUtils.startOfMonth(2025, 1) + 2),
            tx(3, "February expense", 2_000, type = TransactionType.EXPENSE, date = DateUtils.startOfMonth(2025, 2) + 1),
            tx(4, "March income", 5_000, type = TransactionType.INCOME, date = marchStart + 1)
        )
        val series = SavingsCalculatorUseCase().growthSeries(transactions, 2025, 3, 3)
        assertEquals(700_000L, series[0].netCents)
        assertEquals(500_000L, series[1].netCents)
        assertEquals(1_000_000L, series[2].netCents)
    }

    @Test
    fun dateRangeExcludesTransactionsOutsideMonth() {
        val transactions = listOf(
            tx(1, "Before", 100, type = TransactionType.INCOME, date = marchStart - 1),
            tx(2, "Inside", 200, type = TransactionType.INCOME, date = marchStart + 1),
            tx(3, "After", 300, type = TransactionType.INCOME, date = aprilStart)
        )
        val inMonth = transactions.filter { it.date in marchStart..marchEnd }
        assertEquals(1, inMonth.size)
        assertEquals("Inside", inMonth.first().description)
        assertTrue(DateUtils.dayKey(marchStart) == "2025-03-01")
    }

    @Test
    fun currencyFormatterUsesIntegerCentavos() {
        assertEquals(1_234_56L, CurrencyFormatter.parseToCents("1,234.56"))
        assertEquals(0L, CurrencyFormatter.parseToCents("0")!!)
        assertEquals(null, CurrencyFormatter.parseToCents("abc"))
        assertEquals(null, CurrencyFormatter.parseToCents("12.345"))
        assertTrue(CurrencyFormatter.format(1_234_56L).contains("1,234.56"))
    }
}

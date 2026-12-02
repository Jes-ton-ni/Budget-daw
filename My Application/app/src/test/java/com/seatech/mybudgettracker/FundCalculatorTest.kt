package com.seatech.mybudgettracker

import com.seatech.mybudgettracker.domain.model.Fund
import com.seatech.mybudgettracker.domain.model.FundType
import com.seatech.mybudgettracker.domain.model.Transaction
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.domain.usecase.DashboardCalculator
import com.seatech.mybudgettracker.domain.usecase.FundCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class FundCalculatorTest {

    private fun tx(pesos: Long, type: TransactionType, fundId: Long) = Transaction(
        description = "test", amountCents = pesos * 100, type = type,
        category = "Other", date = 1L, paymentMethod = "Cash", notes = "",
        fundId = fundId, createdAt = 1L
    )

    @Test
    fun fundBalanceUsesOpeningBalancePlusIncomeMinusExpenses() {
        val cash = Fund(id = 1L, name = "Cash", type = FundType.CASH, openingBalanceCents = 1_000_00L)
        val result = FundCalculator()(
            listOf(cash),
            listOf(tx(500, TransactionType.INCOME, 1L), tx(200, TransactionType.EXPENSE, 1L))
        )
        val balance = result.funds.first()
        assertEquals(1_300_00L, balance.balanceCents)
        assertEquals(500_00L, balance.incomeCents)
        assertEquals(200_00L, balance.expenseCents)
        assertEquals(2, balance.transactionCount)
    }

    @Test
    fun dashboardTotalBalanceCanComeFromFunds() {
        val result = DashboardCalculator().calculate(
            transactions = listOf(tx(1_000, TransactionType.INCOME, 1L)),
            year = 2026, month = 1,
            monthlyBudgetCents = 0L,
            openingBalanceCents = 5_000_00L,
            fundBalanceCents = 7_250_00L
        )
        assertEquals(7_250_00L, result.balanceCents)
    }

    @Test
    fun dashboardFallsBackToOpeningBalanceWhenNoFunds() {
        val result = DashboardCalculator().calculate(
            transactions = listOf(tx(1_000, TransactionType.INCOME, 0L)),
            year = 2026, month = 1,
            monthlyBudgetCents = 0L,
            openingBalanceCents = 5_000_00L
        )
        assertEquals(6_000_00L, result.balanceCents)
    }

    @Test
    fun unassignedTransactionsAreTrackedSeparately() {
        val bank = Fund(id = 2L, name = "Bank", type = FundType.BANK, openingBalanceCents = 5_000_00L)
        val result = FundCalculator()(
            listOf(bank),
            listOf(tx(300, TransactionType.EXPENSE, 2L), tx(100, TransactionType.INCOME, 0L))
        )
        assertEquals(4_700_00L, result.funds.first().balanceCents)
        assertEquals(1, result.unassigned.transactionCount)
        assertEquals(100_00L, result.unassigned.balanceCents)
        assertEquals(4_700_00L, result.totalBalanceCents)
    }
}

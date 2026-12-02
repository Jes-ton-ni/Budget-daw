package com.seatech.mybudgettracker.domain.usecase

import com.seatech.mybudgettracker.domain.model.Fund
import com.seatech.mybudgettracker.domain.model.FundBalance
import com.seatech.mybudgettracker.domain.model.FundsOverview
import com.seatech.mybudgettracker.domain.model.Transaction
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.domain.model.UnassignedFund
import javax.inject.Inject

class FundCalculator @Inject constructor() {

    operator fun invoke(funds: List<Fund>, transactions: List<Transaction>): FundsOverview {
        val byFund = transactions.groupBy { it.fundId }
        val balances = funds.map { fund ->
            val list = byFund[fund.id].orEmpty()
            val income = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
            val expense = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }
            FundBalance(
                fund = fund,
                incomeCents = income,
                expenseCents = expense,
                balanceCents = fund.openingBalanceCents + income - expense,
                transactionCount = list.size
            )
        }
        val unassignedList = byFund[0L].orEmpty()
        val unassigned = UnassignedFund(
            incomeCents = unassignedList.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents },
            expenseCents = unassignedList.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents },
            balanceCents = SavingsCalculator.netSavings(unassignedList),
            transactionCount = unassignedList.size
        )
        return FundsOverview(
            funds = balances,
            unassigned = unassigned,
            totalBalanceCents = balances.sumOf { it.balanceCents },
            totalIncomeCents = balances.sumOf { it.incomeCents },
            totalExpenseCents = balances.sumOf { it.expenseCents }
        )
    }
}

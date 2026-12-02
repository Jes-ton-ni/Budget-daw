package com.seatech.mybudgettracker.domain.model

enum class FundType { CASH, E_WALLET, BANK, CARD, OTHER }

data class Fund(
    val id: Long = 0,
    val name: String,
    val type: FundType,
    val openingBalanceCents: Long = 0L,
    val colorHex: String = "#087F5B",
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)

data class FundBalance(
    val fund: Fund,
    val incomeCents: Long,
    val expenseCents: Long,
    val balanceCents: Long,
    val transactionCount: Int
)

data class UnassignedFund(
    val incomeCents: Long,
    val expenseCents: Long,
    val balanceCents: Long,
    val transactionCount: Int
)

data class FundsOverview(
    val funds: List<FundBalance>,
    val unassigned: UnassignedFund,
    val totalBalanceCents: Long,
    val totalIncomeCents: Long,
    val totalExpenseCents: Long
)

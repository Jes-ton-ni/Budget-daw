package com.seatech.mybudgettracker.navigation

object Routes {
    const val DASHBOARD = "dashboard"
    const val TRANSACTIONS = "transactions"
    const val BUDGET = "budget"
    const val SAVINGS = "savings"
    const val REPORTS = "reports"
    const val FUNDS = "funds"
    const val SETTINGS = "settings"
    const val BACKUP = "backup"
    const val EDIT_TRANSACTION = "edit_transaction/{transactionId}?initialType={initialType}"

    fun editTransaction(id: Long = 0L, initialType: String = "") =
        "edit_transaction/$id?initialType=$initialType"
}

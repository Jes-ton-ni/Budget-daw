package com.seatech.mybudgettracker.data.database

import com.seatech.mybudgettracker.data.entities.CategoryEntity
import com.seatech.mybudgettracker.data.entities.FundEntity
import com.seatech.mybudgettracker.data.entities.PaymentMethodEntity

object DefaultData {
    val expenseCategories = listOf(
        "Food", "Groceries", "Transportation", "Fuel", "Electricity", "Water",
        "Internet", "Mobile Load", "Rent", "Shopping", "Healthcare", "Education",
        "Entertainment", "Personal Care", "Household", "Travel", "Other Expenses"
    )

    val incomeCategories = listOf(
        "Salary", "Allowance", "Business Income", "Freelance Income",
        "Bonuses", "Gifts", "Other Income"
    )

    val paymentMethods = listOf(
        "Cash", "GCash", "Maya", "Bank Transfer", "Credit Card", "Debit Card", "Other"
    )

    fun categoryEntities(): List<CategoryEntity> =
        incomeCategories.map { CategoryEntity(name = it, type = "INCOME") } +
            expenseCategories.map { CategoryEntity(name = it, type = "EXPENSE") }

    fun paymentMethodEntities(): List<PaymentMethodEntity> =
        paymentMethods.map { PaymentMethodEntity(name = it) }

    /** Stable IDs let migrated transactions keep pointing at the right default fund. */
    val defaultFunds: List<FundEntity> = listOf(
        FundEntity(id = 1, name = "Cash", type = "CASH", colorHex = "#087F5B"),
        FundEntity(id = 2, name = "GCash", type = "E_WALLET", colorHex = "#16865B"),
        FundEntity(id = 3, name = "Maya", type = "E_WALLET", colorHex = "#2F6FB0"),
        FundEntity(id = 4, name = "Bank Account", type = "BANK", colorHex = "#142B3A"),
        FundEntity(id = 5, name = "Credit Card", type = "CARD", colorHex = "#E08A2E"),
        FundEntity(id = 6, name = "Other Fund", type = "OTHER", colorHex = "#6E8B3D")
    )
}

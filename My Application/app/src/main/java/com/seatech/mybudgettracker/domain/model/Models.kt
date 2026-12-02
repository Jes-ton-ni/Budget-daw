package com.seatech.mybudgettracker.domain.model

enum class TransactionType { INCOME, EXPENSE }

data class Transaction(
    val id: Long = 0,
    val description: String,
    val amountCents: Long,
    val type: TransactionType,
    val category: String,
    val date: Long,
    val paymentMethod: String,
    val notes: String,
    val fundId: Long = 0L,
    val createdAt: Long,
    val updatedAt: Long = createdAt
)

data class Category(
    val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val isCustom: Boolean = false
)

data class PaymentMethod(
    val id: Long = 0,
    val name: String,
    val isCustom: Boolean = false
)

data class MonthlyBudget(
    val id: Long = 0,
    val year: Int,
    val month: Int,
    val amountCents: Long
)

data class CategoryBudget(
    val id: Long = 0,
    val year: Int,
    val month: Int,
    val category: String,
    val amountCents: Long
)

data class SavingsGoal(
    val id: Long = 0,
    val name: String,
    val targetCents: Long,
    val savedCents: Long,
    val targetDate: Long,
    val notes: String,
    val createdAt: Long,
    val isArchived: Boolean = false
)

data class SavingsAllocation(
    val id: Long = 0,
    val goalId: Long,
    val amountCents: Long,
    val date: Long,
    val notes: String
)

data class AppSettings(
    val biometricEnabled: Boolean = false,
    val themeMode: String = "SYSTEM",
    val currencyCode: String = "PHP",
    val notificationsEnabled: Boolean = true,
    val openingBalanceCents: Long = 0L,
    val lastDailySummaryDay: String = ""
)

enum class ThemeMode { LIGHT, DARK, SYSTEM }

enum class BudgetLevel { NONE, NORMAL, APPROACHING, WARNING, EXCEEDED }

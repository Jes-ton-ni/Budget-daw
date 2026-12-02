package com.seatech.mybudgettracker.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "monthly_budgets",
    indices = [Index("year", "month", unique = true)]
)
data class MonthlyBudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val year: Int,
    val month: Int,
    val amountCents: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "category_budgets",
    indices = [Index("year", "month"), Index("year", "month", "category", unique = true)]
)
data class CategoryBudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val year: Int,
    val month: Int,
    val category: String,
    val amountCents: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

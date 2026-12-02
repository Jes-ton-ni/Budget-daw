package com.seatech.mybudgettracker.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val targetCents: Long,
    val savedCents: Long = 0,
    val targetDate: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)

@Entity(tableName = "savings_allocations", indices = [Index("goalId"), Index("date")])
data class SavingsAllocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val goalId: Long,
    val amountCents: Long,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)

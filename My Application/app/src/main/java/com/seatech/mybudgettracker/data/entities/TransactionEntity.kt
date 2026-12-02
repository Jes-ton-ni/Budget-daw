package com.seatech.mybudgettracker.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [Index("date"), Index("type"), Index("category"), Index("isDeleted")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val description: String,
    val amountCents: Long,
    val type: String,
    val category: String,
    val date: Long,
    val paymentMethod: String,
    val notes: String,
    val fundId: Long = 0L,
    val createdAt: Long,
    val updatedAt: Long = createdAt,
    val isDeleted: Boolean = false
)

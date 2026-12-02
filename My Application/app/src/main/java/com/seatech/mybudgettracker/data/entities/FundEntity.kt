package com.seatech.mybudgettracker.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "funds", indices = [Index("type")])
data class FundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: String,
    val openingBalanceCents: Long = 0L,
    val colorHex: String = "#087F5B",
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)

package com.seatech.mybudgettracker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.seatech.mybudgettracker.data.entities.FundEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FundDao {

    @Query("SELECT * FROM funds WHERE isArchived = 0 ORDER BY id")
    fun observeFunds(): Flow<List<FundEntity>>

    @Query("SELECT * FROM funds ORDER BY id")
    suspend fun getAllFunds(): List<FundEntity>

    @Query("SELECT * FROM funds WHERE id = :id")
    suspend fun getFund(id: Long): FundEntity?

    @Upsert
    suspend fun upsertFund(fund: FundEntity): Long

    @Insert
    suspend fun insertAll(funds: List<FundEntity>)

    @Query("UPDATE funds SET isArchived = 1 WHERE id = :id")
    suspend fun archiveFund(id: Long)

    @Query("UPDATE transactions SET fundId = 0 WHERE fundId = :fundId")
    suspend fun unassignTransactions(fundId: Long)
}

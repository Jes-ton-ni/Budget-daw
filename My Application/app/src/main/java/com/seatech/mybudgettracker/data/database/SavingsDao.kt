package com.seatech.mybudgettracker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.seatech.mybudgettracker.data.entities.SavingsAllocationEntity
import com.seatech.mybudgettracker.data.entities.SavingsGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsDao {

    @Query("SELECT * FROM savings_goals WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun observeGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun getGoal(id: Long): SavingsGoalEntity?

    @Query("SELECT * FROM savings_goals")
    suspend fun getAllGoals(): List<SavingsGoalEntity>

    @Upsert
    suspend fun upsertGoal(goal: SavingsGoalEntity): Long

    @Insert
    suspend fun insertGoals(goals: List<SavingsGoalEntity>)

    @Query("UPDATE savings_goals SET isArchived = 1 WHERE id = :id")
    suspend fun archiveGoal(id: Long)

    @Query("SELECT * FROM savings_allocations WHERE goalId = :goalId ORDER BY date DESC")
    fun observeAllocations(goalId: Long): Flow<List<SavingsAllocationEntity>>

    @Query("SELECT * FROM savings_allocations")
    suspend fun getAllAllocations(): List<SavingsAllocationEntity>

    @Insert
    suspend fun insertAllocation(allocation: SavingsAllocationEntity)

    @Insert
    suspend fun insertAllocations(allocations: List<SavingsAllocationEntity>)

    @Query("DELETE FROM savings_allocations WHERE id = :id")
    suspend fun deleteAllocation(id: Long)

    @Query("UPDATE savings_goals SET savedCents = savedCents - :amountCents WHERE id = :goalId")
    suspend fun decrementGoalSaved(goalId: Long, amountCents: Long)
}

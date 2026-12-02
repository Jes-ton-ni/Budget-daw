package com.seatech.mybudgettracker.data.repository

import com.seatech.mybudgettracker.data.database.SavingsDao
import com.seatech.mybudgettracker.data.mappers.toDomain
import com.seatech.mybudgettracker.data.mappers.toEntity
import com.seatech.mybudgettracker.domain.model.SavingsAllocation
import com.seatech.mybudgettracker.domain.model.SavingsGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavingsRepository @Inject constructor(private val dao: SavingsDao) {

    fun observeGoals(): Flow<List<SavingsGoal>> = dao.observeGoals().map { list -> list.map { it.toDomain() } }

    suspend fun saveGoal(goal: SavingsGoal): SavingsGoal {
        val id = dao.upsertGoal(goal.toEntity())
        return goal.copy(id = if (id >= 0) id else goal.id)
    }

    suspend fun getGoal(id: Long): SavingsGoal? = dao.getGoal(id)?.toDomain()

    suspend fun archiveGoal(id: Long) = dao.archiveGoal(id)

    fun observeAllocations(goalId: Long): Flow<List<SavingsAllocation>> =
        dao.observeAllocations(goalId).map { list -> list.map { it.toDomain() } }

    /** Allocates money to a goal. This never creates a transaction/expense. */
    suspend fun addAllocation(goalId: Long, amountCents: Long, notes: String) {
        val goal = dao.getAllGoals().firstOrNull { it.id == goalId } ?: return
        val allocation = SavingsAllocation(
            goalId = goalId,
            amountCents = amountCents,
            date = System.currentTimeMillis(),
            notes = notes
        )
        dao.insertAllocation(allocation.toEntity())
        dao.upsertGoal(goal.copy(savedCents = goal.savedCents + amountCents))
    }

    suspend fun deleteAllocation(allocation: SavingsAllocation) {
        dao.deleteAllocation(allocation.id)
        dao.decrementGoalSaved(allocation.goalId, allocation.amountCents)
    }

    suspend fun insertImportedGoals(goals: List<SavingsGoal>) =
        dao.insertGoals(goals.map { it.copy(id = 0, savedCents = 0).toEntity() })

    suspend fun insertImportedAllocations(allocations: List<SavingsAllocation>) =
        dao.insertAllocations(allocations.map { it.copy(id = 0).toEntity() })

    /** Rebuilds denormalized goal totals from the allocation ledger (used after restore). */
    suspend fun rebuildGoalTotals() {
        val goals = dao.getAllGoals()
        val allocations = dao.getAllAllocations()
        goals.forEach { goal ->
            val total = allocations.filter { it.goalId == goal.id }.sumOf { it.amountCents }
            dao.upsertGoal(goal.copy(savedCents = total))
        }
    }

    suspend fun getAllAllocations(): List<SavingsAllocation> = dao.getAllAllocations().map { it.toDomain() }
}

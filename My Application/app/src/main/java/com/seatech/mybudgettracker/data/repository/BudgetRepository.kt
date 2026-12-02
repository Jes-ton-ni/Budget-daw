package com.seatech.mybudgettracker.data.repository

import com.seatech.mybudgettracker.data.database.BudgetDao
import com.seatech.mybudgettracker.data.mappers.toDomain
import com.seatech.mybudgettracker.data.mappers.toEntity
import com.seatech.mybudgettracker.domain.model.CategoryBudget
import com.seatech.mybudgettracker.domain.model.MonthlyBudget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(private val dao: BudgetDao) {

    fun observeMonthlyBudget(year: Int, month: Int): Flow<MonthlyBudget?> =
        dao.observeMonthlyBudget(year, month).map { it?.toDomain() }

    fun observeAllMonthlyBudgets(): Flow<List<MonthlyBudget>> =
        dao.observeAllMonthlyBudgets().map { list -> list.map { it.toDomain() } }

    suspend fun saveMonthlyBudget(budget: MonthlyBudget) =
        dao.upsertMonthlyBudget(budget.toEntity().copy(updatedAt = System.currentTimeMillis()))

    fun observeCategoryBudgets(year: Int, month: Int): Flow<List<CategoryBudget>> =
        dao.observeCategoryBudgets(year, month).map { list -> list.map { it.toDomain() } }

    suspend fun saveCategoryBudget(budget: CategoryBudget) =
        dao.upsertCategoryBudget(budget.toEntity().copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteCategoryBudget(id: Long) = dao.deleteCategoryBudget(id)

    suspend fun insertImportedMonthly(budgets: List<MonthlyBudget>) =
        dao.insertMonthlyBudgets(budgets.map { it.copy(id = 0).toEntity() })

    suspend fun insertImportedCategory(budgets: List<CategoryBudget>) =
        dao.insertCategoryBudgets(budgets.map { it.copy(id = 0).toEntity() })

    suspend fun getAllCategoryBudgets(): List<CategoryBudget> = dao.getAllCategoryBudgets().map { it.toDomain() }

    suspend fun getCategoryBudget(year: Int, month: Int, category: String): CategoryBudget? =
        dao.getCategoryBudget(year, month, category)?.toDomain()
}

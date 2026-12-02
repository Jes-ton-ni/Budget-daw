package com.seatech.mybudgettracker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.seatech.mybudgettracker.data.entities.CategoryBudgetEntity
import com.seatech.mybudgettracker.data.entities.MonthlyBudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Query("SELECT * FROM monthly_budgets WHERE year = :year AND month = :month")
    fun observeMonthlyBudget(year: Int, month: Int): Flow<MonthlyBudgetEntity?>

    @Query("SELECT * FROM monthly_budgets ORDER BY year DESC, month DESC")
    fun observeAllMonthlyBudgets(): Flow<List<MonthlyBudgetEntity>>

    @Upsert
    suspend fun upsertMonthlyBudget(budget: MonthlyBudgetEntity): Long

    @Insert
    suspend fun insertMonthlyBudgets(budgets: List<MonthlyBudgetEntity>)

    @Query("SELECT * FROM category_budgets WHERE year = :year AND month = :month ORDER BY category")
    fun observeCategoryBudgets(year: Int, month: Int): Flow<List<CategoryBudgetEntity>>

    @Query("SELECT * FROM category_budgets WHERE year = :year AND month = :month AND category = :category LIMIT 1")
    suspend fun getCategoryBudget(year: Int, month: Int, category: String): CategoryBudgetEntity?

    @Query("SELECT * FROM category_budgets ORDER BY year DESC, month DESC")
    suspend fun getAllCategoryBudgets(): List<CategoryBudgetEntity>

    @Upsert
    suspend fun upsertCategoryBudget(budget: CategoryBudgetEntity): Long

    @Insert
    suspend fun insertCategoryBudgets(budgets: List<CategoryBudgetEntity>)

    @Query("DELETE FROM category_budgets WHERE id = :id")
    suspend fun deleteCategoryBudget(id: Long)
}

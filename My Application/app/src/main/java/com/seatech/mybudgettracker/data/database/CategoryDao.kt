package com.seatech.mybudgettracker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.seatech.mybudgettracker.data.entities.CategoryEntity
import com.seatech.mybudgettracker.data.entities.PaymentMethodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories WHERE type = :type ORDER BY isCustom ASC, name ASC")
    fun observeCategories(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY type, name")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Upsert
    suspend fun upsertCategory(category: CategoryEntity): Long

    @Insert
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Query("DELETE FROM categories WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomCategory(id: Long)

    @Query("SELECT * FROM payment_methods ORDER BY isCustom ASC, name ASC")
    fun observePaymentMethods(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods")
    suspend fun getPaymentMethods(): List<PaymentMethodEntity>

    @Insert
    suspend fun insertPaymentMethods(methods: List<PaymentMethodEntity>)

    @Upsert
    suspend fun upsertPaymentMethod(method: PaymentMethodEntity): Long
}

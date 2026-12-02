package com.seatech.mybudgettracker.data.repository

import com.seatech.mybudgettracker.data.database.CategoryDao
import com.seatech.mybudgettracker.data.mappers.toDomain
import com.seatech.mybudgettracker.data.mappers.toEntity
import com.seatech.mybudgettracker.domain.model.Category
import com.seatech.mybudgettracker.domain.model.PaymentMethod
import com.seatech.mybudgettracker.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(private val dao: CategoryDao) {

    fun observeCategories(type: TransactionType): Flow<List<Category>> =
        dao.observeCategories(type.name).map { list -> list.map { it.toDomain() } }

    suspend fun addCustomCategory(name: String, type: TransactionType): Category {
        val trimmed = name.trim()
        val category = Category(name = trimmed, type = type, isCustom = true)
        val id = dao.upsertCategory(category.toEntity())
        return category.copy(id = if (id >= 0) id else 0)
    }

    suspend fun deleteCustomCategory(id: Long) = dao.deleteCustomCategory(id)

    fun observePaymentMethods(): Flow<List<PaymentMethod>> =
        dao.observePaymentMethods().map { list -> list.map { it.toDomain() } }

    suspend fun addPaymentMethod(name: String): PaymentMethod {
        val method = PaymentMethod(name = name.trim(), isCustom = true)
        val id = dao.upsertPaymentMethod(method.toEntity())
        return method.copy(id = if (id >= 0) id else 0)
    }
}

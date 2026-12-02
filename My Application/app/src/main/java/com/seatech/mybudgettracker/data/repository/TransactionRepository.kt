package com.seatech.mybudgettracker.data.repository

import com.seatech.mybudgettracker.data.database.TransactionDao
import com.seatech.mybudgettracker.data.mappers.toDomain
import com.seatech.mybudgettracker.data.mappers.toEntity
import com.seatech.mybudgettracker.domain.model.Transaction
import com.seatech.mybudgettracker.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(private val dao: TransactionDao) {

    fun observeAll(): Flow<List<Transaction>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeFiltered(
        type: TransactionType?,
        category: String?,
        fundId: Long?,
        start: Long,
        end: Long,
        query: String,
        sortBy: String
    ): Flow<List<Transaction>> = dao.observeFiltered(
        type = type?.name,
        category = category,
        fundId = fundId,
        start = start,
        end = end,
        query = query,
        sortBy = sortBy
    ).map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Long): Transaction? = dao.getById(id)?.toDomain()

    suspend fun save(transaction: Transaction): Transaction {
        val now = System.currentTimeMillis()
        val entity = transaction.toEntity().copy(
            createdAt = if (transaction.id == 0L) now else transaction.createdAt,
            updatedAt = now
        )
        val id = dao.upsert(entity)
        // Room @Upsert returns the row id for inserts; for updates it returns -1.
        val finalId = if (id >= 0) id else transaction.id
        return transaction.copy(id = finalId, createdAt = entity.createdAt, updatedAt = now)
    }

    suspend fun softDelete(id: Long) = dao.softDelete(id, System.currentTimeMillis())

    suspend fun purgeDeleted() = dao.purgeDeleted()

    fun observeCategories(type: TransactionType): Flow<List<String>> =
        dao.observeCategories(type.name)

    suspend fun insertImported(transactions: List<Transaction>, fundIdMapping: Map<Long, Long> = emptyMap()) {
        val now = System.currentTimeMillis()
        dao.insertAll(transactions.map {
            it.toEntity().copy(
                id = 0,
                isDeleted = false,
                fundId = fundIdMapping[it.fundId] ?: 0L,
                createdAt = now,
                updatedAt = now
            )
        })
    }
}

package com.seatech.mybudgettracker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.seatech.mybudgettracker.data.entities.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE isDeleted = 0
          AND date >= :start AND date <= :end
          AND (:type IS NULL OR type = :type)
          AND (:category IS NULL OR category = :category)
          AND (:fundId IS NULL OR fundId = :fundId)
          AND (:query = '' OR description LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%')
        ORDER BY
          CASE WHEN :sortBy = 'amount' THEN amountCents END DESC,
          CASE WHEN :sortBy = 'dateOldest' THEN date END ASC,
          CASE WHEN :sortBy = 'date' OR :sortBy IS NULL OR :sortBy = '' THEN date END DESC,
          id DESC
        """
    )
    fun observeFiltered(
        type: String?,
        category: String?,
        fundId: Long?,
        start: Long,
        end: Long,
        query: String,
        sortBy: String
    ): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 AND id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 AND type = :type AND date >= :start AND date <= :end ORDER BY date DESC")
    fun observeByType(type: String, start: Long, end: Long): Flow<List<TransactionEntity>>

    @Upsert
    suspend fun upsert(transaction: TransactionEntity): Long

    @Insert
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Query("UPDATE transactions SET isDeleted = 1, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: Long, now: Long)

    @Query("DELETE FROM transactions WHERE isDeleted = 1")
    suspend fun purgeDeleted()

    @Query("SELECT DISTINCT category FROM transactions WHERE isDeleted = 0 AND type = :type ORDER BY category")
    fun observeCategories(type: String): Flow<List<String>>
}

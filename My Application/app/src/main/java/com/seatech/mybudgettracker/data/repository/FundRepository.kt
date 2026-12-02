package com.seatech.mybudgettracker.data.repository

import com.seatech.mybudgettracker.data.database.FundDao
import com.seatech.mybudgettracker.data.mappers.toDomain
import com.seatech.mybudgettracker.data.mappers.toEntity
import com.seatech.mybudgettracker.domain.model.Fund
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FundRepository @Inject constructor(private val dao: FundDao) {

    fun observeFunds(): Flow<List<Fund>> = dao.observeFunds().map { list -> list.map { it.toDomain() } }

    suspend fun getAllFunds(): List<Fund> = dao.getAllFunds().map { it.toDomain() }

    suspend fun getFund(id: Long): Fund? = dao.getFund(id)?.toDomain()

    suspend fun saveFund(fund: Fund): Fund {
        val id = dao.upsertFund(fund.toEntity())
        return fund.copy(id = if (id >= 0) id else fund.id)
    }

    suspend fun archiveFund(id: Long) {
        dao.unassignTransactions(id)
        dao.archiveFund(id)
    }

    suspend fun insertImported(funds: List<Fund>): Map<Long, Long> {
        val mapping = mutableMapOf<Long, Long>()
        funds.forEach { fund ->
            val newId = dao.upsertFund(fund.copy(id = 0).toEntity())
            if (newId >= 0 && fund.id > 0L) mapping[fund.id] = newId
        }
        return mapping
    }
}

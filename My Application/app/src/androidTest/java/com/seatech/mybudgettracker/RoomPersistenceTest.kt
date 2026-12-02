package com.seatech.mybudgettracker

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.seatech.mybudgettracker.data.database.BudgetDatabase
import com.seatech.mybudgettracker.data.entities.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomPersistenceTest {

    private lateinit var database: BudgetDatabase

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BudgetDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun transactionIsPersistedAndReadBack() = runBlocking {
        val id = database.transactionDao().upsert(
            TransactionEntity(
                description = "Test expense",
                amountCents = 12_345L,
                type = "EXPENSE",
                category = "Food",
                date = System.currentTimeMillis(),
                paymentMethod = "GCash",
                notes = "Lunch",
                createdAt = System.currentTimeMillis()
            )
        )
        val loaded = database.transactionDao().getById(id)
        assertNotNull(loaded)
        assertEquals(12_345L, loaded!!.amountCents)
        assertEquals("Food", loaded.category)
    }

    @Test
    fun softDeletedTransactionIsExcludedFromQueries() = runBlocking {
        val dao = database.transactionDao()
        val id = dao.upsert(
            TransactionEntity(
                description = "To delete", amountCents = 100L, type = "EXPENSE",
                category = "Other Expenses", date = System.currentTimeMillis(),
                paymentMethod = "Cash", notes = "", createdAt = System.currentTimeMillis()
            )
        )
        assertEquals(1, dao.observeAll().first().size)
        dao.softDelete(id, System.currentTimeMillis())
        assertTrue(dao.observeAll().first().isEmpty())
        assertEquals(null, dao.getById(id))
    }
}

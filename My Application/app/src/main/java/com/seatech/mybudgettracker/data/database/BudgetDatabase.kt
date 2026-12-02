package com.seatech.mybudgettracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.seatech.mybudgettracker.data.entities.CategoryBudgetEntity
import com.seatech.mybudgettracker.data.entities.CategoryEntity
import com.seatech.mybudgettracker.data.entities.FundEntity
import com.seatech.mybudgettracker.data.entities.MonthlyBudgetEntity
import com.seatech.mybudgettracker.data.entities.PaymentMethodEntity
import com.seatech.mybudgettracker.data.entities.SavingsAllocationEntity
import com.seatech.mybudgettracker.data.entities.SavingsGoalEntity
import com.seatech.mybudgettracker.data.entities.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TransactionEntity::class,
        MonthlyBudgetEntity::class,
        CategoryBudgetEntity::class,
        CategoryEntity::class,
        PaymentMethodEntity::class,
        SavingsGoalEntity::class,
        SavingsAllocationEntity::class,
        FundEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class BudgetDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun categoryDao(): CategoryDao
    abstract fun savingsDao(): SavingsDao
    abstract fun fundDao(): FundDao

    companion object {
        @Volatile
        private var instance: BudgetDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS savings_allocations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        goalId INTEGER NOT NULL,
                        amountCents INTEGER NOT NULL,
                        date INTEGER NOT NULL,
                        notes TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_savings_allocations_goalId ON savings_allocations(goalId)")
            }
        }

        /** Adds the funds/accounts feature without losing any existing record. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS funds (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        openingBalanceCents INTEGER NOT NULL,
                        colorHex TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        isArchived INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_funds_type ON funds(type)")
                db.execSQL("ALTER TABLE transactions ADD COLUMN fundId INTEGER NOT NULL DEFAULT 0")
                val now = System.currentTimeMillis()
                DefaultData.defaultFunds.forEach { fund ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO funds (id, name, type, openingBalanceCents, colorHex, createdAt, isArchived) VALUES (?, ?, ?, ?, ?, ?, 0)",
                        arrayOf<Any>(fund.id, fund.name, fund.type, fund.openingBalanceCents, fund.colorHex, now)
                    )
                }
            }
        }

        fun get(context: Context): BudgetDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BudgetDatabase::class.java,
                    "my_budget_tracker.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = get(context)
                                database.categoryDao().insertCategories(DefaultData.categoryEntities())
                                database.categoryDao().insertPaymentMethods(DefaultData.paymentMethodEntities())
                                if (database.fundDao().getAllFunds().isEmpty()) {
                                    database.fundDao().insertAll(DefaultData.defaultFunds)
                                }
                            }
                        }
                    })
                    .build().also { instance = it }
            }
    }
}

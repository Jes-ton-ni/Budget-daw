package com.seatech.mybudgettracker.`data`.database

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BudgetDatabase_Impl : BudgetDatabase() {
  private val _transactionDao: Lazy<TransactionDao> = lazy {
    TransactionDao_Impl(this)
  }

  private val _budgetDao: Lazy<BudgetDao> = lazy {
    BudgetDao_Impl(this)
  }

  private val _categoryDao: Lazy<CategoryDao> = lazy {
    CategoryDao_Impl(this)
  }

  private val _savingsDao: Lazy<SavingsDao> = lazy {
    SavingsDao_Impl(this)
  }

  private val _fundDao: Lazy<FundDao> = lazy {
    FundDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(3, "c6c6d4fb67f895eb92c1a3a9798f8891", "700c3f78b9ddd973b4e1f949191dfe7e") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `transactions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `description` TEXT NOT NULL, `amountCents` INTEGER NOT NULL, `type` TEXT NOT NULL, `category` TEXT NOT NULL, `date` INTEGER NOT NULL, `paymentMethod` TEXT NOT NULL, `notes` TEXT NOT NULL, `fundId` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `isDeleted` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_date` ON `transactions` (`date`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_type` ON `transactions` (`type`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_category` ON `transactions` (`category`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_isDeleted` ON `transactions` (`isDeleted`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `monthly_budgets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `year` INTEGER NOT NULL, `month` INTEGER NOT NULL, `amountCents` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_monthly_budgets_year_month` ON `monthly_budgets` (`year`, `month`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `category_budgets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `year` INTEGER NOT NULL, `month` INTEGER NOT NULL, `category` TEXT NOT NULL, `amountCents` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_category_budgets_year_month` ON `category_budgets` (`year`, `month`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_category_budgets_year_month_category` ON `category_budgets` (`year`, `month`, `category`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `type` TEXT NOT NULL, `isCustom` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_type` ON `categories` (`type`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_categories_name_type` ON `categories` (`name`, `type`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `payment_methods` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `isCustom` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_payment_methods_name` ON `payment_methods` (`name`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `savings_goals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `targetCents` INTEGER NOT NULL, `savedCents` INTEGER NOT NULL, `targetDate` INTEGER NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `isArchived` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `savings_allocations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `goalId` INTEGER NOT NULL, `amountCents` INTEGER NOT NULL, `date` INTEGER NOT NULL, `notes` TEXT NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_savings_allocations_goalId` ON `savings_allocations` (`goalId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_savings_allocations_date` ON `savings_allocations` (`date`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `funds` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `type` TEXT NOT NULL, `openingBalanceCents` INTEGER NOT NULL, `colorHex` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `isArchived` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_funds_type` ON `funds` (`type`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c6c6d4fb67f895eb92c1a3a9798f8891')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `transactions`")
        connection.execSQL("DROP TABLE IF EXISTS `monthly_budgets`")
        connection.execSQL("DROP TABLE IF EXISTS `category_budgets`")
        connection.execSQL("DROP TABLE IF EXISTS `categories`")
        connection.execSQL("DROP TABLE IF EXISTS `payment_methods`")
        connection.execSQL("DROP TABLE IF EXISTS `savings_goals`")
        connection.execSQL("DROP TABLE IF EXISTS `savings_allocations`")
        connection.execSQL("DROP TABLE IF EXISTS `funds`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsTransactions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTransactions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("description", TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("amountCents", TableInfo.Column("amountCents", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("type", TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("category", TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("date", TableInfo.Column("date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("paymentMethod", TableInfo.Column("paymentMethod", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("fundId", TableInfo.Column("fundId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("isDeleted", TableInfo.Column("isDeleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTransactions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTransactions: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesTransactions.add(TableInfo.Index("index_transactions_date", false, listOf("date"), listOf("ASC")))
        _indicesTransactions.add(TableInfo.Index("index_transactions_type", false, listOf("type"), listOf("ASC")))
        _indicesTransactions.add(TableInfo.Index("index_transactions_category", false, listOf("category"), listOf("ASC")))
        _indicesTransactions.add(TableInfo.Index("index_transactions_isDeleted", false, listOf("isDeleted"), listOf("ASC")))
        val _infoTransactions: TableInfo = TableInfo("transactions", _columnsTransactions, _foreignKeysTransactions, _indicesTransactions)
        val _existingTransactions: TableInfo = read(connection, "transactions")
        if (!_infoTransactions.equals(_existingTransactions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |transactions(com.seatech.mybudgettracker.data.entities.TransactionEntity).
              | Expected:
              |""".trimMargin() + _infoTransactions + """
              |
              | Found:
              |""".trimMargin() + _existingTransactions)
        }
        val _columnsMonthlyBudgets: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMonthlyBudgets.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyBudgets.put("year", TableInfo.Column("year", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyBudgets.put("month", TableInfo.Column("month", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyBudgets.put("amountCents", TableInfo.Column("amountCents", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyBudgets.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMonthlyBudgets: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMonthlyBudgets: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesMonthlyBudgets.add(TableInfo.Index("index_monthly_budgets_year_month", true, listOf("year", "month"), listOf("ASC", "ASC")))
        val _infoMonthlyBudgets: TableInfo = TableInfo("monthly_budgets", _columnsMonthlyBudgets, _foreignKeysMonthlyBudgets, _indicesMonthlyBudgets)
        val _existingMonthlyBudgets: TableInfo = read(connection, "monthly_budgets")
        if (!_infoMonthlyBudgets.equals(_existingMonthlyBudgets)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |monthly_budgets(com.seatech.mybudgettracker.data.entities.MonthlyBudgetEntity).
              | Expected:
              |""".trimMargin() + _infoMonthlyBudgets + """
              |
              | Found:
              |""".trimMargin() + _existingMonthlyBudgets)
        }
        val _columnsCategoryBudgets: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCategoryBudgets.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategoryBudgets.put("year", TableInfo.Column("year", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategoryBudgets.put("month", TableInfo.Column("month", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategoryBudgets.put("category", TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategoryBudgets.put("amountCents", TableInfo.Column("amountCents", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategoryBudgets.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCategoryBudgets: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCategoryBudgets: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCategoryBudgets.add(TableInfo.Index("index_category_budgets_year_month", false, listOf("year", "month"), listOf("ASC", "ASC")))
        _indicesCategoryBudgets.add(TableInfo.Index("index_category_budgets_year_month_category", true, listOf("year", "month", "category"), listOf("ASC", "ASC", "ASC")))
        val _infoCategoryBudgets: TableInfo = TableInfo("category_budgets", _columnsCategoryBudgets, _foreignKeysCategoryBudgets, _indicesCategoryBudgets)
        val _existingCategoryBudgets: TableInfo = read(connection, "category_budgets")
        if (!_infoCategoryBudgets.equals(_existingCategoryBudgets)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |category_budgets(com.seatech.mybudgettracker.data.entities.CategoryBudgetEntity).
              | Expected:
              |""".trimMargin() + _infoCategoryBudgets + """
              |
              | Found:
              |""".trimMargin() + _existingCategoryBudgets)
        }
        val _columnsCategories: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCategories.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("type", TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("isCustom", TableInfo.Column("isCustom", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCategories: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCategories: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCategories.add(TableInfo.Index("index_categories_type", false, listOf("type"), listOf("ASC")))
        _indicesCategories.add(TableInfo.Index("index_categories_name_type", true, listOf("name", "type"), listOf("ASC", "ASC")))
        val _infoCategories: TableInfo = TableInfo("categories", _columnsCategories, _foreignKeysCategories, _indicesCategories)
        val _existingCategories: TableInfo = read(connection, "categories")
        if (!_infoCategories.equals(_existingCategories)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |categories(com.seatech.mybudgettracker.data.entities.CategoryEntity).
              | Expected:
              |""".trimMargin() + _infoCategories + """
              |
              | Found:
              |""".trimMargin() + _existingCategories)
        }
        val _columnsPaymentMethods: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPaymentMethods.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPaymentMethods.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPaymentMethods.put("isCustom", TableInfo.Column("isCustom", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPaymentMethods: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPaymentMethods: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPaymentMethods.add(TableInfo.Index("index_payment_methods_name", true, listOf("name"), listOf("ASC")))
        val _infoPaymentMethods: TableInfo = TableInfo("payment_methods", _columnsPaymentMethods, _foreignKeysPaymentMethods, _indicesPaymentMethods)
        val _existingPaymentMethods: TableInfo = read(connection, "payment_methods")
        if (!_infoPaymentMethods.equals(_existingPaymentMethods)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |payment_methods(com.seatech.mybudgettracker.data.entities.PaymentMethodEntity).
              | Expected:
              |""".trimMargin() + _infoPaymentMethods + """
              |
              | Found:
              |""".trimMargin() + _existingPaymentMethods)
        }
        val _columnsSavingsGoals: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSavingsGoals.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsGoals.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsGoals.put("targetCents", TableInfo.Column("targetCents", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsGoals.put("savedCents", TableInfo.Column("savedCents", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsGoals.put("targetDate", TableInfo.Column("targetDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsGoals.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsGoals.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsGoals.put("isArchived", TableInfo.Column("isArchived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSavingsGoals: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSavingsGoals: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSavingsGoals: TableInfo = TableInfo("savings_goals", _columnsSavingsGoals, _foreignKeysSavingsGoals, _indicesSavingsGoals)
        val _existingSavingsGoals: TableInfo = read(connection, "savings_goals")
        if (!_infoSavingsGoals.equals(_existingSavingsGoals)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |savings_goals(com.seatech.mybudgettracker.data.entities.SavingsGoalEntity).
              | Expected:
              |""".trimMargin() + _infoSavingsGoals + """
              |
              | Found:
              |""".trimMargin() + _existingSavingsGoals)
        }
        val _columnsSavingsAllocations: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSavingsAllocations.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsAllocations.put("goalId", TableInfo.Column("goalId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsAllocations.put("amountCents", TableInfo.Column("amountCents", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsAllocations.put("date", TableInfo.Column("date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsAllocations.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSavingsAllocations: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSavingsAllocations: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSavingsAllocations.add(TableInfo.Index("index_savings_allocations_goalId", false, listOf("goalId"), listOf("ASC")))
        _indicesSavingsAllocations.add(TableInfo.Index("index_savings_allocations_date", false, listOf("date"), listOf("ASC")))
        val _infoSavingsAllocations: TableInfo = TableInfo("savings_allocations", _columnsSavingsAllocations, _foreignKeysSavingsAllocations, _indicesSavingsAllocations)
        val _existingSavingsAllocations: TableInfo = read(connection, "savings_allocations")
        if (!_infoSavingsAllocations.equals(_existingSavingsAllocations)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |savings_allocations(com.seatech.mybudgettracker.data.entities.SavingsAllocationEntity).
              | Expected:
              |""".trimMargin() + _infoSavingsAllocations + """
              |
              | Found:
              |""".trimMargin() + _existingSavingsAllocations)
        }
        val _columnsFunds: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFunds.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFunds.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFunds.put("type", TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFunds.put("openingBalanceCents", TableInfo.Column("openingBalanceCents", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFunds.put("colorHex", TableInfo.Column("colorHex", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFunds.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFunds.put("isArchived", TableInfo.Column("isArchived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFunds: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFunds: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesFunds.add(TableInfo.Index("index_funds_type", false, listOf("type"), listOf("ASC")))
        val _infoFunds: TableInfo = TableInfo("funds", _columnsFunds, _foreignKeysFunds, _indicesFunds)
        val _existingFunds: TableInfo = read(connection, "funds")
        if (!_infoFunds.equals(_existingFunds)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |funds(com.seatech.mybudgettracker.data.entities.FundEntity).
              | Expected:
              |""".trimMargin() + _infoFunds + """
              |
              | Found:
              |""".trimMargin() + _existingFunds)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "transactions", "monthly_budgets", "category_budgets", "categories", "payment_methods", "savings_goals", "savings_allocations", "funds")
  }

  public override fun clearAllTables() {
    super.performClear(false, "transactions", "monthly_budgets", "category_budgets", "categories", "payment_methods", "savings_goals", "savings_allocations", "funds")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(TransactionDao::class, TransactionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(BudgetDao::class, BudgetDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(CategoryDao::class, CategoryDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(SavingsDao::class, SavingsDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(FundDao::class, FundDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun transactionDao(): TransactionDao = _transactionDao.value

  public override fun budgetDao(): BudgetDao = _budgetDao.value

  public override fun categoryDao(): CategoryDao = _categoryDao.value

  public override fun savingsDao(): SavingsDao = _savingsDao.value

  public override fun fundDao(): FundDao = _fundDao.value
}

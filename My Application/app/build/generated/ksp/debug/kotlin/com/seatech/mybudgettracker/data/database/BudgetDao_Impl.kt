package com.seatech.mybudgettracker.`data`.database

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.seatech.mybudgettracker.`data`.entities.CategoryBudgetEntity
import com.seatech.mybudgettracker.`data`.entities.MonthlyBudgetEntity
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BudgetDao_Impl(
  __db: RoomDatabase,
) : BudgetDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfMonthlyBudgetEntity: EntityInsertAdapter<MonthlyBudgetEntity>

  private val __insertAdapterOfCategoryBudgetEntity: EntityInsertAdapter<CategoryBudgetEntity>

  private val __upsertAdapterOfMonthlyBudgetEntity: EntityUpsertAdapter<MonthlyBudgetEntity>

  private val __upsertAdapterOfCategoryBudgetEntity: EntityUpsertAdapter<CategoryBudgetEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfMonthlyBudgetEntity = object : EntityInsertAdapter<MonthlyBudgetEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `monthly_budgets` (`id`,`year`,`month`,`amountCents`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MonthlyBudgetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.year.toLong())
        statement.bindLong(3, entity.month.toLong())
        statement.bindLong(4, entity.amountCents)
        statement.bindLong(5, entity.updatedAt)
      }
    }
    this.__insertAdapterOfCategoryBudgetEntity = object : EntityInsertAdapter<CategoryBudgetEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `category_budgets` (`id`,`year`,`month`,`category`,`amountCents`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryBudgetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.year.toLong())
        statement.bindLong(3, entity.month.toLong())
        statement.bindText(4, entity.category)
        statement.bindLong(5, entity.amountCents)
        statement.bindLong(6, entity.updatedAt)
      }
    }
    this.__upsertAdapterOfMonthlyBudgetEntity = EntityUpsertAdapter<MonthlyBudgetEntity>(object : EntityInsertAdapter<MonthlyBudgetEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `monthly_budgets` (`id`,`year`,`month`,`amountCents`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MonthlyBudgetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.year.toLong())
        statement.bindLong(3, entity.month.toLong())
        statement.bindLong(4, entity.amountCents)
        statement.bindLong(5, entity.updatedAt)
      }
    }, object : EntityDeleteOrUpdateAdapter<MonthlyBudgetEntity>() {
      protected override fun createQuery(): String = "UPDATE `monthly_budgets` SET `id` = ?,`year` = ?,`month` = ?,`amountCents` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: MonthlyBudgetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.year.toLong())
        statement.bindLong(3, entity.month.toLong())
        statement.bindLong(4, entity.amountCents)
        statement.bindLong(5, entity.updatedAt)
        statement.bindLong(6, entity.id)
      }
    })
    this.__upsertAdapterOfCategoryBudgetEntity = EntityUpsertAdapter<CategoryBudgetEntity>(object : EntityInsertAdapter<CategoryBudgetEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `category_budgets` (`id`,`year`,`month`,`category`,`amountCents`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryBudgetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.year.toLong())
        statement.bindLong(3, entity.month.toLong())
        statement.bindText(4, entity.category)
        statement.bindLong(5, entity.amountCents)
        statement.bindLong(6, entity.updatedAt)
      }
    }, object : EntityDeleteOrUpdateAdapter<CategoryBudgetEntity>() {
      protected override fun createQuery(): String = "UPDATE `category_budgets` SET `id` = ?,`year` = ?,`month` = ?,`category` = ?,`amountCents` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryBudgetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.year.toLong())
        statement.bindLong(3, entity.month.toLong())
        statement.bindText(4, entity.category)
        statement.bindLong(5, entity.amountCents)
        statement.bindLong(6, entity.updatedAt)
        statement.bindLong(7, entity.id)
      }
    })
  }

  public override suspend fun insertMonthlyBudgets(budgets: List<MonthlyBudgetEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfMonthlyBudgetEntity.insert(_connection, budgets)
  }

  public override suspend fun insertCategoryBudgets(budgets: List<CategoryBudgetEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfCategoryBudgetEntity.insert(_connection, budgets)
  }

  public override suspend fun upsertMonthlyBudget(budget: MonthlyBudgetEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __upsertAdapterOfMonthlyBudgetEntity.upsertAndReturnId(_connection, budget)
    _result
  }

  public override suspend fun upsertCategoryBudget(budget: CategoryBudgetEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __upsertAdapterOfCategoryBudgetEntity.upsertAndReturnId(_connection, budget)
    _result
  }

  public override fun observeMonthlyBudget(year: Int, month: Int): Flow<MonthlyBudgetEntity?> {
    val _sql: String = "SELECT * FROM monthly_budgets WHERE year = ? AND month = ?"
    return createFlow(__db, false, arrayOf("monthly_budgets")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, year.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, month.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfAmountCents: Int = getColumnIndexOrThrow(_stmt, "amountCents")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MonthlyBudgetEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpAmountCents: Long
          _tmpAmountCents = _stmt.getLong(_columnIndexOfAmountCents)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = MonthlyBudgetEntity(_tmpId,_tmpYear,_tmpMonth,_tmpAmountCents,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllMonthlyBudgets(): Flow<List<MonthlyBudgetEntity>> {
    val _sql: String = "SELECT * FROM monthly_budgets ORDER BY year DESC, month DESC"
    return createFlow(__db, false, arrayOf("monthly_budgets")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfAmountCents: Int = getColumnIndexOrThrow(_stmt, "amountCents")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<MonthlyBudgetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MonthlyBudgetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpAmountCents: Long
          _tmpAmountCents = _stmt.getLong(_columnIndexOfAmountCents)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = MonthlyBudgetEntity(_tmpId,_tmpYear,_tmpMonth,_tmpAmountCents,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCategoryBudgets(year: Int, month: Int): Flow<List<CategoryBudgetEntity>> {
    val _sql: String = "SELECT * FROM category_budgets WHERE year = ? AND month = ? ORDER BY category"
    return createFlow(__db, false, arrayOf("category_budgets")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, year.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, month.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfAmountCents: Int = getColumnIndexOrThrow(_stmt, "amountCents")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<CategoryBudgetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CategoryBudgetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpAmountCents: Long
          _tmpAmountCents = _stmt.getLong(_columnIndexOfAmountCents)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = CategoryBudgetEntity(_tmpId,_tmpYear,_tmpMonth,_tmpCategory,_tmpAmountCents,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getCategoryBudget(
    year: Int,
    month: Int,
    category: String,
  ): CategoryBudgetEntity? {
    val _sql: String = "SELECT * FROM category_budgets WHERE year = ? AND month = ? AND category = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, year.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, month.toLong())
        _argIndex = 3
        _stmt.bindText(_argIndex, category)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfAmountCents: Int = getColumnIndexOrThrow(_stmt, "amountCents")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: CategoryBudgetEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpAmountCents: Long
          _tmpAmountCents = _stmt.getLong(_columnIndexOfAmountCents)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = CategoryBudgetEntity(_tmpId,_tmpYear,_tmpMonth,_tmpCategory,_tmpAmountCents,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllCategoryBudgets(): List<CategoryBudgetEntity> {
    val _sql: String = "SELECT * FROM category_budgets ORDER BY year DESC, month DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfAmountCents: Int = getColumnIndexOrThrow(_stmt, "amountCents")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<CategoryBudgetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CategoryBudgetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpAmountCents: Long
          _tmpAmountCents = _stmt.getLong(_columnIndexOfAmountCents)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = CategoryBudgetEntity(_tmpId,_tmpYear,_tmpMonth,_tmpCategory,_tmpAmountCents,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteCategoryBudget(id: Long) {
    val _sql: String = "DELETE FROM category_budgets WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}

package com.seatech.mybudgettracker.`data`.database

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.seatech.mybudgettracker.`data`.entities.CategoryEntity
import com.seatech.mybudgettracker.`data`.entities.PaymentMethodEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class CategoryDao_Impl(
  __db: RoomDatabase,
) : CategoryDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCategoryEntity: EntityInsertAdapter<CategoryEntity>

  private val __insertAdapterOfPaymentMethodEntity: EntityInsertAdapter<PaymentMethodEntity>

  private val __upsertAdapterOfCategoryEntity: EntityUpsertAdapter<CategoryEntity>

  private val __upsertAdapterOfPaymentMethodEntity: EntityUpsertAdapter<PaymentMethodEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfCategoryEntity = object : EntityInsertAdapter<CategoryEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `categories` (`id`,`name`,`type`,`isCustom`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.type)
        val _tmp: Int = if (entity.isCustom) 1 else 0
        statement.bindLong(4, _tmp.toLong())
      }
    }
    this.__insertAdapterOfPaymentMethodEntity = object : EntityInsertAdapter<PaymentMethodEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `payment_methods` (`id`,`name`,`isCustom`) VALUES (nullif(?, 0),?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PaymentMethodEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: Int = if (entity.isCustom) 1 else 0
        statement.bindLong(3, _tmp.toLong())
      }
    }
    this.__upsertAdapterOfCategoryEntity = EntityUpsertAdapter<CategoryEntity>(object : EntityInsertAdapter<CategoryEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `categories` (`id`,`name`,`type`,`isCustom`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.type)
        val _tmp: Int = if (entity.isCustom) 1 else 0
        statement.bindLong(4, _tmp.toLong())
      }
    }, object : EntityDeleteOrUpdateAdapter<CategoryEntity>() {
      protected override fun createQuery(): String = "UPDATE `categories` SET `id` = ?,`name` = ?,`type` = ?,`isCustom` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.type)
        val _tmp: Int = if (entity.isCustom) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        statement.bindLong(5, entity.id)
      }
    })
    this.__upsertAdapterOfPaymentMethodEntity = EntityUpsertAdapter<PaymentMethodEntity>(object : EntityInsertAdapter<PaymentMethodEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `payment_methods` (`id`,`name`,`isCustom`) VALUES (nullif(?, 0),?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PaymentMethodEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: Int = if (entity.isCustom) 1 else 0
        statement.bindLong(3, _tmp.toLong())
      }
    }, object : EntityDeleteOrUpdateAdapter<PaymentMethodEntity>() {
      protected override fun createQuery(): String = "UPDATE `payment_methods` SET `id` = ?,`name` = ?,`isCustom` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: PaymentMethodEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: Int = if (entity.isCustom) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        statement.bindLong(4, entity.id)
      }
    })
  }

  public override suspend fun insertCategories(categories: List<CategoryEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfCategoryEntity.insert(_connection, categories)
  }

  public override suspend fun insertPaymentMethods(methods: List<PaymentMethodEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfPaymentMethodEntity.insert(_connection, methods)
  }

  public override suspend fun upsertCategory(category: CategoryEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __upsertAdapterOfCategoryEntity.upsertAndReturnId(_connection, category)
    _result
  }

  public override suspend fun upsertPaymentMethod(method: PaymentMethodEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __upsertAdapterOfPaymentMethodEntity.upsertAndReturnId(_connection, method)
    _result
  }

  public override fun observeCategories(type: String): Flow<List<CategoryEntity>> {
    val _sql: String = "SELECT * FROM categories WHERE type = ? ORDER BY isCustom ASC, name ASC"
    return createFlow(__db, false, arrayOf("categories")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, type)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfIsCustom: Int = getColumnIndexOrThrow(_stmt, "isCustom")
        val _result: MutableList<CategoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CategoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpIsCustom: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCustom).toInt()
          _tmpIsCustom = _tmp != 0
          _item = CategoryEntity(_tmpId,_tmpName,_tmpType,_tmpIsCustom)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllCategories(): List<CategoryEntity> {
    val _sql: String = "SELECT * FROM categories ORDER BY type, name"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfIsCustom: Int = getColumnIndexOrThrow(_stmt, "isCustom")
        val _result: MutableList<CategoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CategoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpIsCustom: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCustom).toInt()
          _tmpIsCustom = _tmp != 0
          _item = CategoryEntity(_tmpId,_tmpName,_tmpType,_tmpIsCustom)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePaymentMethods(): Flow<List<PaymentMethodEntity>> {
    val _sql: String = "SELECT * FROM payment_methods ORDER BY isCustom ASC, name ASC"
    return createFlow(__db, false, arrayOf("payment_methods")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsCustom: Int = getColumnIndexOrThrow(_stmt, "isCustom")
        val _result: MutableList<PaymentMethodEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PaymentMethodEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsCustom: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCustom).toInt()
          _tmpIsCustom = _tmp != 0
          _item = PaymentMethodEntity(_tmpId,_tmpName,_tmpIsCustom)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPaymentMethods(): List<PaymentMethodEntity> {
    val _sql: String = "SELECT * FROM payment_methods"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsCustom: Int = getColumnIndexOrThrow(_stmt, "isCustom")
        val _result: MutableList<PaymentMethodEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PaymentMethodEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsCustom: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCustom).toInt()
          _tmpIsCustom = _tmp != 0
          _item = PaymentMethodEntity(_tmpId,_tmpName,_tmpIsCustom)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteCustomCategory(id: Long) {
    val _sql: String = "DELETE FROM categories WHERE id = ? AND isCustom = 1"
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

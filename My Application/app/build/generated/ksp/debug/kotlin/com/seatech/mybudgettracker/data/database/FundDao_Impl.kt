package com.seatech.mybudgettracker.`data`.database

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.seatech.mybudgettracker.`data`.entities.FundEntity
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
public class FundDao_Impl(
  __db: RoomDatabase,
) : FundDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfFundEntity: EntityInsertAdapter<FundEntity>

  private val __upsertAdapterOfFundEntity: EntityUpsertAdapter<FundEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfFundEntity = object : EntityInsertAdapter<FundEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `funds` (`id`,`name`,`type`,`openingBalanceCents`,`colorHex`,`createdAt`,`isArchived`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FundEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.type)
        statement.bindLong(4, entity.openingBalanceCents)
        statement.bindText(5, entity.colorHex)
        statement.bindLong(6, entity.createdAt)
        val _tmp: Int = if (entity.isArchived) 1 else 0
        statement.bindLong(7, _tmp.toLong())
      }
    }
    this.__upsertAdapterOfFundEntity = EntityUpsertAdapter<FundEntity>(object : EntityInsertAdapter<FundEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `funds` (`id`,`name`,`type`,`openingBalanceCents`,`colorHex`,`createdAt`,`isArchived`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FundEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.type)
        statement.bindLong(4, entity.openingBalanceCents)
        statement.bindText(5, entity.colorHex)
        statement.bindLong(6, entity.createdAt)
        val _tmp: Int = if (entity.isArchived) 1 else 0
        statement.bindLong(7, _tmp.toLong())
      }
    }, object : EntityDeleteOrUpdateAdapter<FundEntity>() {
      protected override fun createQuery(): String = "UPDATE `funds` SET `id` = ?,`name` = ?,`type` = ?,`openingBalanceCents` = ?,`colorHex` = ?,`createdAt` = ?,`isArchived` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FundEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.type)
        statement.bindLong(4, entity.openingBalanceCents)
        statement.bindText(5, entity.colorHex)
        statement.bindLong(6, entity.createdAt)
        val _tmp: Int = if (entity.isArchived) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.id)
      }
    })
  }

  public override suspend fun insertAll(funds: List<FundEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfFundEntity.insert(_connection, funds)
  }

  public override suspend fun upsertFund(fund: FundEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __upsertAdapterOfFundEntity.upsertAndReturnId(_connection, fund)
    _result
  }

  public override fun observeFunds(): Flow<List<FundEntity>> {
    val _sql: String = "SELECT * FROM funds WHERE isArchived = 0 ORDER BY id"
    return createFlow(__db, false, arrayOf("funds")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfOpeningBalanceCents: Int = getColumnIndexOrThrow(_stmt, "openingBalanceCents")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _result: MutableList<FundEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FundEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpOpeningBalanceCents: Long
          _tmpOpeningBalanceCents = _stmt.getLong(_columnIndexOfOpeningBalanceCents)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp != 0
          _item = FundEntity(_tmpId,_tmpName,_tmpType,_tmpOpeningBalanceCents,_tmpColorHex,_tmpCreatedAt,_tmpIsArchived)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllFunds(): List<FundEntity> {
    val _sql: String = "SELECT * FROM funds ORDER BY id"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfOpeningBalanceCents: Int = getColumnIndexOrThrow(_stmt, "openingBalanceCents")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _result: MutableList<FundEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FundEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpOpeningBalanceCents: Long
          _tmpOpeningBalanceCents = _stmt.getLong(_columnIndexOfOpeningBalanceCents)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp != 0
          _item = FundEntity(_tmpId,_tmpName,_tmpType,_tmpOpeningBalanceCents,_tmpColorHex,_tmpCreatedAt,_tmpIsArchived)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getFund(id: Long): FundEntity? {
    val _sql: String = "SELECT * FROM funds WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfOpeningBalanceCents: Int = getColumnIndexOrThrow(_stmt, "openingBalanceCents")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _result: FundEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpOpeningBalanceCents: Long
          _tmpOpeningBalanceCents = _stmt.getLong(_columnIndexOfOpeningBalanceCents)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp != 0
          _result = FundEntity(_tmpId,_tmpName,_tmpType,_tmpOpeningBalanceCents,_tmpColorHex,_tmpCreatedAt,_tmpIsArchived)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun archiveFund(id: Long) {
    val _sql: String = "UPDATE funds SET isArchived = 1 WHERE id = ?"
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

  public override suspend fun unassignTransactions(fundId: Long) {
    val _sql: String = "UPDATE transactions SET fundId = 0 WHERE fundId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, fundId)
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

package com.seatech.mybudgettracker.`data`.database

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.seatech.mybudgettracker.`data`.entities.SavingsAllocationEntity
import com.seatech.mybudgettracker.`data`.entities.SavingsGoalEntity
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
public class SavingsDao_Impl(
  __db: RoomDatabase,
) : SavingsDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSavingsGoalEntity: EntityInsertAdapter<SavingsGoalEntity>

  private val __insertAdapterOfSavingsAllocationEntity: EntityInsertAdapter<SavingsAllocationEntity>

  private val __upsertAdapterOfSavingsGoalEntity: EntityUpsertAdapter<SavingsGoalEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSavingsGoalEntity = object : EntityInsertAdapter<SavingsGoalEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `savings_goals` (`id`,`name`,`targetCents`,`savedCents`,`targetDate`,`notes`,`createdAt`,`isArchived`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavingsGoalEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.targetCents)
        statement.bindLong(4, entity.savedCents)
        statement.bindLong(5, entity.targetDate)
        statement.bindText(6, entity.notes)
        statement.bindLong(7, entity.createdAt)
        val _tmp: Int = if (entity.isArchived) 1 else 0
        statement.bindLong(8, _tmp.toLong())
      }
    }
    this.__insertAdapterOfSavingsAllocationEntity = object : EntityInsertAdapter<SavingsAllocationEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `savings_allocations` (`id`,`goalId`,`amountCents`,`date`,`notes`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavingsAllocationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.goalId)
        statement.bindLong(3, entity.amountCents)
        statement.bindLong(4, entity.date)
        statement.bindText(5, entity.notes)
      }
    }
    this.__upsertAdapterOfSavingsGoalEntity = EntityUpsertAdapter<SavingsGoalEntity>(object : EntityInsertAdapter<SavingsGoalEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `savings_goals` (`id`,`name`,`targetCents`,`savedCents`,`targetDate`,`notes`,`createdAt`,`isArchived`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavingsGoalEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.targetCents)
        statement.bindLong(4, entity.savedCents)
        statement.bindLong(5, entity.targetDate)
        statement.bindText(6, entity.notes)
        statement.bindLong(7, entity.createdAt)
        val _tmp: Int = if (entity.isArchived) 1 else 0
        statement.bindLong(8, _tmp.toLong())
      }
    }, object : EntityDeleteOrUpdateAdapter<SavingsGoalEntity>() {
      protected override fun createQuery(): String = "UPDATE `savings_goals` SET `id` = ?,`name` = ?,`targetCents` = ?,`savedCents` = ?,`targetDate` = ?,`notes` = ?,`createdAt` = ?,`isArchived` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SavingsGoalEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.targetCents)
        statement.bindLong(4, entity.savedCents)
        statement.bindLong(5, entity.targetDate)
        statement.bindText(6, entity.notes)
        statement.bindLong(7, entity.createdAt)
        val _tmp: Int = if (entity.isArchived) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        statement.bindLong(9, entity.id)
      }
    })
  }

  public override suspend fun insertGoals(goals: List<SavingsGoalEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSavingsGoalEntity.insert(_connection, goals)
  }

  public override suspend fun insertAllocation(allocation: SavingsAllocationEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSavingsAllocationEntity.insert(_connection, allocation)
  }

  public override suspend fun insertAllocations(allocations: List<SavingsAllocationEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSavingsAllocationEntity.insert(_connection, allocations)
  }

  public override suspend fun upsertGoal(goal: SavingsGoalEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __upsertAdapterOfSavingsGoalEntity.upsertAndReturnId(_connection, goal)
    _result
  }

  public override fun observeGoals(): Flow<List<SavingsGoalEntity>> {
    val _sql: String = "SELECT * FROM savings_goals WHERE isArchived = 0 ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("savings_goals")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfTargetCents: Int = getColumnIndexOrThrow(_stmt, "targetCents")
        val _columnIndexOfSavedCents: Int = getColumnIndexOrThrow(_stmt, "savedCents")
        val _columnIndexOfTargetDate: Int = getColumnIndexOrThrow(_stmt, "targetDate")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _result: MutableList<SavingsGoalEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavingsGoalEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpTargetCents: Long
          _tmpTargetCents = _stmt.getLong(_columnIndexOfTargetCents)
          val _tmpSavedCents: Long
          _tmpSavedCents = _stmt.getLong(_columnIndexOfSavedCents)
          val _tmpTargetDate: Long
          _tmpTargetDate = _stmt.getLong(_columnIndexOfTargetDate)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp != 0
          _item = SavingsGoalEntity(_tmpId,_tmpName,_tmpTargetCents,_tmpSavedCents,_tmpTargetDate,_tmpNotes,_tmpCreatedAt,_tmpIsArchived)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getGoal(id: Long): SavingsGoalEntity? {
    val _sql: String = "SELECT * FROM savings_goals WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfTargetCents: Int = getColumnIndexOrThrow(_stmt, "targetCents")
        val _columnIndexOfSavedCents: Int = getColumnIndexOrThrow(_stmt, "savedCents")
        val _columnIndexOfTargetDate: Int = getColumnIndexOrThrow(_stmt, "targetDate")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _result: SavingsGoalEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpTargetCents: Long
          _tmpTargetCents = _stmt.getLong(_columnIndexOfTargetCents)
          val _tmpSavedCents: Long
          _tmpSavedCents = _stmt.getLong(_columnIndexOfSavedCents)
          val _tmpTargetDate: Long
          _tmpTargetDate = _stmt.getLong(_columnIndexOfTargetDate)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp != 0
          _result = SavingsGoalEntity(_tmpId,_tmpName,_tmpTargetCents,_tmpSavedCents,_tmpTargetDate,_tmpNotes,_tmpCreatedAt,_tmpIsArchived)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllGoals(): List<SavingsGoalEntity> {
    val _sql: String = "SELECT * FROM savings_goals"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfTargetCents: Int = getColumnIndexOrThrow(_stmt, "targetCents")
        val _columnIndexOfSavedCents: Int = getColumnIndexOrThrow(_stmt, "savedCents")
        val _columnIndexOfTargetDate: Int = getColumnIndexOrThrow(_stmt, "targetDate")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsArchived: Int = getColumnIndexOrThrow(_stmt, "isArchived")
        val _result: MutableList<SavingsGoalEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavingsGoalEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpTargetCents: Long
          _tmpTargetCents = _stmt.getLong(_columnIndexOfTargetCents)
          val _tmpSavedCents: Long
          _tmpSavedCents = _stmt.getLong(_columnIndexOfSavedCents)
          val _tmpTargetDate: Long
          _tmpTargetDate = _stmt.getLong(_columnIndexOfTargetDate)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsArchived: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsArchived).toInt()
          _tmpIsArchived = _tmp != 0
          _item = SavingsGoalEntity(_tmpId,_tmpName,_tmpTargetCents,_tmpSavedCents,_tmpTargetDate,_tmpNotes,_tmpCreatedAt,_tmpIsArchived)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllocations(goalId: Long): Flow<List<SavingsAllocationEntity>> {
    val _sql: String = "SELECT * FROM savings_allocations WHERE goalId = ? ORDER BY date DESC"
    return createFlow(__db, false, arrayOf("savings_allocations")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, goalId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfGoalId: Int = getColumnIndexOrThrow(_stmt, "goalId")
        val _columnIndexOfAmountCents: Int = getColumnIndexOrThrow(_stmt, "amountCents")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<SavingsAllocationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavingsAllocationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpGoalId: Long
          _tmpGoalId = _stmt.getLong(_columnIndexOfGoalId)
          val _tmpAmountCents: Long
          _tmpAmountCents = _stmt.getLong(_columnIndexOfAmountCents)
          val _tmpDate: Long
          _tmpDate = _stmt.getLong(_columnIndexOfDate)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _item = SavingsAllocationEntity(_tmpId,_tmpGoalId,_tmpAmountCents,_tmpDate,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllAllocations(): List<SavingsAllocationEntity> {
    val _sql: String = "SELECT * FROM savings_allocations"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfGoalId: Int = getColumnIndexOrThrow(_stmt, "goalId")
        val _columnIndexOfAmountCents: Int = getColumnIndexOrThrow(_stmt, "amountCents")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<SavingsAllocationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavingsAllocationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpGoalId: Long
          _tmpGoalId = _stmt.getLong(_columnIndexOfGoalId)
          val _tmpAmountCents: Long
          _tmpAmountCents = _stmt.getLong(_columnIndexOfAmountCents)
          val _tmpDate: Long
          _tmpDate = _stmt.getLong(_columnIndexOfDate)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _item = SavingsAllocationEntity(_tmpId,_tmpGoalId,_tmpAmountCents,_tmpDate,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun archiveGoal(id: Long) {
    val _sql: String = "UPDATE savings_goals SET isArchived = 1 WHERE id = ?"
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

  public override suspend fun deleteAllocation(id: Long) {
    val _sql: String = "DELETE FROM savings_allocations WHERE id = ?"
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

  public override suspend fun decrementGoalSaved(goalId: Long, amountCents: Long) {
    val _sql: String = "UPDATE savings_goals SET savedCents = savedCents - ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, amountCents)
        _argIndex = 2
        _stmt.bindLong(_argIndex, goalId)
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

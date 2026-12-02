package com.seatech.mybudgettracker.data.mappers

import com.seatech.mybudgettracker.data.entities.CategoryBudgetEntity
import com.seatech.mybudgettracker.data.entities.CategoryEntity
import com.seatech.mybudgettracker.data.entities.MonthlyBudgetEntity
import com.seatech.mybudgettracker.data.entities.PaymentMethodEntity
import com.seatech.mybudgettracker.data.entities.SavingsAllocationEntity
import com.seatech.mybudgettracker.data.entities.SavingsGoalEntity
import com.seatech.mybudgettracker.data.entities.FundEntity
import com.seatech.mybudgettracker.data.entities.TransactionEntity
import com.seatech.mybudgettracker.domain.model.Category
import com.seatech.mybudgettracker.domain.model.CategoryBudget
import com.seatech.mybudgettracker.domain.model.Fund
import com.seatech.mybudgettracker.domain.model.FundType
import com.seatech.mybudgettracker.domain.model.MonthlyBudget
import com.seatech.mybudgettracker.domain.model.PaymentMethod
import com.seatech.mybudgettracker.domain.model.SavingsAllocation
import com.seatech.mybudgettracker.domain.model.SavingsGoal
import com.seatech.mybudgettracker.domain.model.Transaction
import com.seatech.mybudgettracker.domain.model.TransactionType

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    description = description,
    amountCents = amountCents,
    type = if (type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE,
    category = category,
    date = date,
    paymentMethod = paymentMethod,
    notes = notes,
    fundId = fundId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    description = description,
    amountCents = amountCents,
    type = type.name,
    category = category,
    date = date,
    paymentMethod = paymentMethod,
    notes = notes,
    fundId = fundId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id, name = name,
    type = if (type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE,
    isCustom = isCustom
)

fun PaymentMethodEntity.toDomain(): PaymentMethod = PaymentMethod(id, name, isCustom)

fun Category.toEntity(): CategoryEntity = CategoryEntity(id, name, type.name, isCustom)
fun PaymentMethod.toEntity(): PaymentMethodEntity = PaymentMethodEntity(id, name, isCustom)

fun MonthlyBudgetEntity.toDomain(): MonthlyBudget = MonthlyBudget(id, year, month, amountCents)
fun MonthlyBudget.toEntity(): MonthlyBudgetEntity = MonthlyBudgetEntity(id, year, month, amountCents)

fun CategoryBudgetEntity.toDomain(): CategoryBudget = CategoryBudget(id, year, month, category, amountCents)
fun CategoryBudget.toEntity(): CategoryBudgetEntity = CategoryBudgetEntity(id, year, month, category, amountCents)

fun SavingsGoalEntity.toDomain(): SavingsGoal = SavingsGoal(
    id, name, targetCents, savedCents, targetDate, notes, createdAt, isArchived
)
fun SavingsGoal.toEntity(): SavingsGoalEntity = SavingsGoalEntity(
    id, name, targetCents, savedCents, targetDate, notes, createdAt, isArchived
)

fun SavingsAllocationEntity.toDomain(): SavingsAllocation = SavingsAllocation(id, goalId, amountCents, date, notes)
fun SavingsAllocation.toEntity(): SavingsAllocationEntity = SavingsAllocationEntity(id, goalId, amountCents, date, notes)

fun FundEntity.toDomain(): Fund = Fund(
    id = id,
    name = name,
    type = try { FundType.valueOf(type) } catch (e: Exception) { FundType.OTHER },
    openingBalanceCents = openingBalanceCents,
    colorHex = colorHex,
    createdAt = createdAt,
    isArchived = isArchived
)

fun Fund.toEntity(): FundEntity = FundEntity(
    id = id,
    name = name,
    type = type.name,
    openingBalanceCents = openingBalanceCents,
    colorHex = colorHex,
    createdAt = createdAt,
    isArchived = isArchived
)

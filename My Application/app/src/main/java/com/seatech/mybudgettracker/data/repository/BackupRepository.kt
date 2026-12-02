package com.seatech.mybudgettracker.data.repository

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
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import com.seatech.mybudgettracker.utils.DateUtils
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class BackupPayload(
    val transactions: List<Transaction>,
    val monthlyBudgets: List<MonthlyBudget>,
    val categoryBudgets: List<CategoryBudget>,
    val goals: List<SavingsGoal>,
    val allocations: List<SavingsAllocation>,
    val customCategories: List<Category>,
    val customPaymentMethods: List<PaymentMethod>,
    val funds: List<Fund>,
    val openingBalanceCents: Long
)

@Singleton
class BackupRepository @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val savingsRepository: SavingsRepository,
    private val fundRepository: FundRepository,
    private val settingsRepository: SettingsRepository
) {

    suspend fun exportJson(): String {
        val transactions = transactionRepository.observeAll().first()
        val funds = fundRepository.getAllFunds()
        val goals = savingsRepository.observeGoals().first()
        val allocations = goals.flatMap { goal ->
            savingsRepository.observeAllocations(goal.id).first()
        }
        val root = JSONObject().apply {
            put("app", "PesoWise")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("openingBalanceCents", settingsRepository.settings.first().openingBalanceCents)
            put("transactions", JSONArray().apply {
                transactions.forEach { t ->
                    put(JSONObject().apply {
                        put("description", t.description)
                        put("amountCents", t.amountCents)
                        put("type", t.type.name)
                        put("category", t.category)
                        put("date", t.date)
                        put("paymentMethod", t.paymentMethod)
                        put("notes", t.notes)
                        put("fundId", t.fundId)
                        put("createdAt", t.createdAt)
                    })
                }
            })
            put("monthlyBudgets", JSONArray().apply {
                budgetRepository.observeAllMonthlyBudgets().first().forEach {
                    put(JSONObject().apply {
                        put("year", it.year); put("month", it.month); put("amountCents", it.amountCents)
                    })
                }
            })
            put("categoryBudgets", JSONArray().apply {
                budgetRepository.getAllCategoryBudgets().forEach {
                    put(JSONObject().apply {
                        put("year", it.year); put("month", it.month)
                        put("category", it.category); put("amountCents", it.amountCents)
                    })
                }
            })
            put("goals", JSONArray().apply {
                goals.forEach { g ->
                    put(JSONObject().apply {
                        put("name", g.name); put("targetCents", g.targetCents); put("targetDate", g.targetDate)
                        put("notes", g.notes); put("createdAt", g.createdAt); put("isArchived", g.isArchived)
                    })
                }
            })
            put("allocations", JSONArray().apply {
                allocations.forEach { a ->
                    put(JSONObject().apply {
                        put("goalIndex", goals.indexOfFirst { it.id == a.goalId })
                        put("amountCents", a.amountCents); put("date", a.date); put("notes", a.notes)
                    })
                }
            })
            put("customCategories", JSONArray().apply {
                (categoryRepository.observeCategories(TransactionType.INCOME).first() +
                    categoryRepository.observeCategories(TransactionType.EXPENSE).first())
                    .filter { it.isCustom }.forEach {
                        put(JSONObject().apply { put("name", it.name); put("type", it.type.name) })
                    }
            })
            put("customPaymentMethods", JSONArray().apply {
                categoryRepository.observePaymentMethods().first().filter { it.isCustom }.forEach {
                    put(JSONObject().apply { put("name", it.name) })
                }
            })
            put("funds", JSONArray().apply {
                funds.forEach { fund ->
                    put(JSONObject().apply {
                        put("id", fund.id)
                        put("name", fund.name)
                        put("type", fund.type.name)
                        put("openingBalanceCents", fund.openingBalanceCents)
                        put("colorHex", fund.colorHex)
                        put("createdAt", fund.createdAt)
                        put("isArchived", fund.isArchived)
                    })
                }
            })
        }
        return root.toString(2)
    }

    suspend fun exportTransactionsCsv(): String {
        val transactions = transactionRepository.observeAll().first()
        val sb = StringBuilder()
        sb.append("Date,Type,Description,Category,Amount (PHP),Payment Method,Notes\n")
        transactions.forEach { t ->
            sb.append(csv(DateUtils.formatDateTime(t.date))).append(',')
                .append(csv(t.type.name)).append(',')
                .append(csv(t.description)).append(',')
                .append(csv(t.category)).append(',')
                .append(csv(CurrencyFormatter.format(t.amountCents))).append(',')
                .append(csv(t.paymentMethod)).append(',')
                .append(csv(t.notes)).append('\n')
        }
        return sb.toString()
    }

    fun exportReportCsv(
        transactions: List<Transaction>,
        label: String
    ): String {
        val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amountCents }
        val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountCents }
        val sb = StringBuilder()
        sb.append("PesoWise - Financial Report\n")
        sb.append("Period,${csv(label)}\n")
        sb.append("Total Income,${CurrencyFormatter.format(income)}\n")
        sb.append("Total Expenses,${CurrencyFormatter.format(expense)}\n")
        sb.append("Net Savings,${CurrencyFormatter.format(income - expense)}\n\n")
        sb.append("Category,Amount (PHP)\n")
        transactions.filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category }.mapValues { (_, list) -> list.sumOf { it.amountCents } }
            .toList().sortedByDescending { it.second }.forEach {
                sb.append("${csv(it.first)},${CurrencyFormatter.format(it.second)}\n")
            }
        return sb.toString()
    }

    fun parseBackup(json: String): BackupPayload {
        val root = try {
            JSONObject(json)
        } catch (e: Exception) {
            throw IllegalArgumentException("The file is not a valid JSON backup.")
        }
        if (root.optInt("version", -1) != 1) {
            throw IllegalArgumentException("Unsupported backup version. Only version 1 is supported.")
        }
        fun array(name: String): JSONArray = root.optJSONArray(name)
            ?: throw IllegalArgumentException("Backup is missing the '$name' section.")
        fun nonNegative(jsonObject: JSONObject, key: String): Long {
            val value = jsonObject.optLong(key, -1)
            if (value < 0) throw IllegalArgumentException("Invalid monetary value in backup ($key).")
            return value
        }

        val transactions = array("transactions").mapIndexed { index, raw ->
            val o = raw as? JSONObject ?: throw IllegalArgumentException("Invalid transaction at index $index")
            val typeName = o.optString("type")
            val type = try { TransactionType.valueOf(typeName) }
            catch (e: Exception) { throw IllegalArgumentException("Invalid transaction type at index $index") }
            val description = o.optString("description").takeIf { it.isNotBlank() }
                ?: throw IllegalArgumentException("Transaction at index $index has no description")
            val amount = nonNegative(o, "amountCents")
            val date = o.optLong("date", -1)
            if (date <= 0) throw IllegalArgumentException("Invalid transaction date at index $index")
            Transaction(
                description = description.take(200), amountCents = amount, type = type,
                category = o.optString("category", "Other Expenses").takeIf { it.isNotBlank() } ?: "Other Expenses",
                date = date,
                paymentMethod = o.optString("paymentMethod", "Cash").takeIf { it.isNotBlank() } ?: "Cash",
                notes = o.optString("notes"),
                fundId = o.optLong("fundId", 0L).coerceAtLeast(0L),
                createdAt = o.optLong("createdAt", date).takeIf { it > 0 } ?: date
            )
        }
        val monthlyBudgets = array("monthlyBudgets").map { raw ->
            val o = raw as JSONObject
            MonthlyBudget(
                year = o.optInt("year", 0), month = o.optInt("month", 0),
                amountCents = nonNegative(o, "amountCents")
            ).also {
                require(it.year in 2000..2100 && it.month in 1..12) { "Invalid budget month in backup" }
            }
        }
        val goals = array("goals").map { raw ->
            val o = raw as JSONObject
            SavingsGoal(
                name = o.optString("name").takeIf { it.isNotBlank() } ?: "Imported goal",
                targetCents = nonNegative(o, "targetCents"), savedCents = 0,
                targetDate = o.optLong("targetDate", System.currentTimeMillis()),
                notes = o.optString("notes"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                isArchived = o.optBoolean("isArchived", false)
            )
        }
        val allocations = array("allocations").map { raw ->
            val o = raw as JSONObject
            val goalIndex = o.optInt("goalIndex", -1)
            require(goalIndex in goals.indices) { "Allocation references an unknown savings goal" }
            SavingsAllocation(
                goalId = goalIndex.toLong(), // remapped to real ids during restore
                amountCents = nonNegative(o, "amountCents"),
                date = o.optLong("date", System.currentTimeMillis()),
                notes = o.optString("notes")
            )
        }
        val categoryBudgets = if (root.has("categoryBudgets")) {
            array("categoryBudgets").map { raw ->
                val o = raw as JSONObject
                CategoryBudget(
                    year = o.optInt("year", 0), month = o.optInt("month", 0),
                    category = o.optString("category", "Other Expenses"),
                    amountCents = nonNegative(o, "amountCents")
                )
            }
        } else emptyList()

        val funds = if (root.has("funds")) array("funds").map { raw ->
            val o = raw as JSONObject
            Fund(
                id = o.optLong("id", 0L).coerceAtLeast(0L),
                name = o.optString("name").takeIf { it.isNotBlank() } ?: "Imported Fund",
                type = try { FundType.valueOf(o.optString("type")) } catch (e: Exception) { FundType.OTHER },
                openingBalanceCents = nonNegative(o, "openingBalanceCents"),
                colorHex = o.optString("colorHex", "#087F5B"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                isArchived = o.optBoolean("isArchived", false)
            )
        } else emptyList()

        if (transactions.size > 100_000) throw IllegalArgumentException("Backup contains too many transactions.")

        return BackupPayload(
            transactions = transactions,
            monthlyBudgets = monthlyBudgets,
            categoryBudgets = categoryBudgets,
            goals = goals,
            allocations = allocations,
            customCategories = if (root.has("customCategories")) array("customCategories").map { raw ->
                val o = raw as JSONObject
                Category(
                    name = o.optString("name"),
                    type = try { TransactionType.valueOf(o.optString("type")) } catch (e: Exception) { TransactionType.EXPENSE },
                    isCustom = true
                )
            } else emptyList(),
            customPaymentMethods = if (root.has("customPaymentMethods")) array("customPaymentMethods").map { raw ->
                PaymentMethod(name = (raw as JSONObject).optString("name"), isCustom = true)
            } else emptyList(),
            funds = funds,
            openingBalanceCents = nonNegative(root, "openingBalanceCents")
        )
    }

    /**
     * Restores by INSERTING copies with fresh ids. Existing records are never overwritten
     * or removed, which makes a restore non-destructive.
     */
    suspend fun restore(payload: BackupPayload): Int {
        payload.customCategories.filter { it.name.isNotBlank() }.forEach {
            runCatching { categoryRepository.addCustomCategory(it.name, it.type) }
        }
        payload.customPaymentMethods.filter { it.name.isNotBlank() }.forEach {
            runCatching { categoryRepository.addPaymentMethod(it.name) }
        }
        val fundIdMapping = fundRepository.insertImported(payload.funds)
        transactionRepository.insertImported(payload.transactions, fundIdMapping)
        budgetRepository.insertImportedMonthly(payload.monthlyBudgets)
        budgetRepository.insertImportedCategory(payload.categoryBudgets)

        val savedGoals = mutableListOf<SavingsGoal>()
        payload.goals.forEach { goal -> savedGoals.add(savingsRepository.saveGoal(goal.copy(id = 0))) }
        val remapped = payload.allocations.map { allocation ->
            val goalIndex = allocation.goalId.toInt()
            val realId = savedGoals.getOrNull(goalIndex)?.id ?: 0L
            allocation.copy(goalId = realId)
        }.filter { it.goalId != 0L }
        savingsRepository.insertImportedAllocations(remapped)
        savingsRepository.rebuildGoalTotals()
        return payload.transactions.size + payload.monthlyBudgets.size + payload.goals.size +
            remapped.size + payload.funds.size
    }

    private fun csv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private inline fun <T> JSONArray.mapIndexed(transform: (Int, Any) -> T): List<T> {
        val result = mutableListOf<T>()
        for (i in 0 until length()) result.add(transform(i, get(i)))
        return result
    }

    private inline fun <T> JSONArray.map(transform: (Any) -> T): List<T> {
        val result = mutableListOf<T>()
        for (i in 0 until length()) result.add(transform(get(i)))
        return result
    }
}

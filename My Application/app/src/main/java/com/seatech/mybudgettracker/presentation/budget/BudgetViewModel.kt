package com.seatech.mybudgettracker.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.BudgetRepository
import com.seatech.mybudgettracker.data.repository.CategoryRepository
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.CategoryBudget
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.domain.usecase.BudgetCalculator
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import com.seatech.mybudgettracker.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

data class CategoryBudgetRow(
    val category: String,
    val budgetCents: Long,
    val spentCents: Long,
    val budgetId: Long?,
    val usagePercent: Float
)

data class BudgetUiState(
    val monthLabel: String = "",
    val monthlyBudgetCents: Long = 0L,
    val spentCents: Long = 0L,
    val usagePercent: Float = 0f,
    val level: com.seatech.mybudgettracker.domain.model.BudgetLevel = com.seatech.mybudgettracker.domain.model.BudgetLevel.NONE,
    val rows: List<CategoryBudgetRow> = emptyList(),
    val expenseCategories: List<String> = emptyList(),
    val currencyCode: String = "PHP",
    val message: String? = null
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val selectedMonth = kotlinx.coroutines.flow.MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = selectedMonth

    private val monthlyBudget = selectedMonth.flatMapLatest {
        budgetRepository.observeMonthlyBudget(it.year, it.monthValue)
    }
    private val categoryBudgets = selectedMonth.flatMapLatest {
        budgetRepository.observeCategoryBudgets(it.year, it.monthValue)
    }

    val uiState: StateFlow<BudgetUiState> = combine(
        selectedMonth,
        monthlyBudget,
        categoryBudgets,
        transactionRepository.observeAll(),
        categoryRepository.observeCategories(TransactionType.EXPENSE)
    ) { ym, monthly, budgets, transactions, categories ->
        val range = DateUtils.monthRange(ym.year, ym.monthValue)
        val monthExpenses = transactions.filter {
            it.type == TransactionType.EXPENSE && it.date in range
        }
        val spent = monthExpenses.sumOf { it.amountCents }
        val spentByCategory = monthExpenses.groupBy { it.category }.mapValues { (_, list) ->
            list.sumOf { it.amountCents }
        }
        val rows = (categories.map { it.name } + budgets.map { it.category }).distinct().sorted().map { name ->
            val budget = budgets.firstOrNull { it.category == name }
            val categorySpent = spentByCategory[name] ?: 0L
            CategoryBudgetRow(
                category = name,
                budgetCents = budget?.amountCents ?: 0L,
                spentCents = categorySpent,
                budgetId = budget?.id,
                usagePercent = BudgetCalculator.usagePercent(categorySpent, budget?.amountCents ?: 0L)
            )
        }
        BudgetUiState(
            monthLabel = DateUtils.monthName(ym.year, ym.monthValue),
            monthlyBudgetCents = monthly?.amountCents ?: 0L,
            spentCents = spent,
            usagePercent = BudgetCalculator.usagePercent(spent, monthly?.amountCents ?: 0L),
            level = BudgetCalculator.level(spent, monthly?.amountCents ?: 0L),
            rows = rows,
            expenseCategories = categories.map { it.name }
        )
    }.combine(settingsRepository.settings) { state, settings ->
        state.copy(currencyCode = settings.currencyCode)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetUiState())

    private val _message = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun moveMonth(delta: Int) {
        selectedMonth.value = selectedMonth.value.plusMonths(delta.toLong())
    }

    fun saveMonthlyBudget(amountText: String) {
        val cents = CurrencyFormatter.parseToCents(amountText)
        if (cents == null || cents <= 0L) {
            _message.value = "Enter a valid budget amount greater than zero."
            return
        }
        viewModelScope.launch {
            val ym = selectedMonth.value
            budgetRepository.saveMonthlyBudget(
                com.seatech.mybudgettracker.domain.model.MonthlyBudget(
                    year = ym.year, month = ym.monthValue, amountCents = cents
                )
            )
            _message.value = "Monthly budget saved."
        }
    }

    fun saveCategoryBudget(category: String, amountText: String) {
        val cents = CurrencyFormatter.parseToCents(amountText)
        if (cents == null || cents <= 0L) {
            _message.value = "Enter a valid category budget greater than zero."
            return
        }
        viewModelScope.launch {
            val ym = selectedMonth.value
            val existing = budgetRepository.getCategoryBudget(ym.year, ym.monthValue, category)
            budgetRepository.saveCategoryBudget(
                CategoryBudget(
                    id = existing?.id ?: 0L,
                    year = ym.year, month = ym.monthValue, category = category, amountCents = cents
                )
            )
            _message.value = "$category budget saved."
        }
    }

    fun deleteCategoryBudget(id: Long) {
        viewModelScope.launch {
            budgetRepository.deleteCategoryBudget(id)
            _message.value = "Category budget removed."
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

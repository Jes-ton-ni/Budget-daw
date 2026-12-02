package com.seatech.mybudgettracker.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.FundRepository
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.Fund
import com.seatech.mybudgettracker.domain.model.Transaction
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionFilters(
    val search: String = "",
    val type: TransactionType? = null,
    val category: String? = null,
    val fundId: Long? = null,
    val sort: String = "date",
    val range: String = "ALL"
)

data class CategoryLists(
    val all: List<String> = emptyList(),
    val income: List<String> = emptyList(),
    val expense: List<String> = emptyList()
)

data class TransactionListUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: CategoryLists = CategoryLists(),
    val funds: List<Fund> = emptyList(),
    val filters: TransactionFilters = TransactionFilters(),
    val currencyCode: String = "PHP"
)

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    fundRepository: FundRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val filters = kotlinx.coroutines.flow.MutableStateFlow(TransactionFilters())

    private val filtered = filters.flatMapLatest { filter ->
        val now = System.currentTimeMillis()
        val (start, end) = when (filter.range) {
            "TODAY" -> DateUtils.startOfDay(now) to DateUtils.endOfDay(now)
            "WEEK" -> DateUtils.startOfDay(now) - 6L * 86_400_000L to DateUtils.endOfDay(now)
            "MONTH" -> {
                val ym = DateUtils.yearMonthOf(now)
                DateUtils.startOfMonth(ym.year, ym.monthValue) to DateUtils.endOfMonth(ym.year, ym.monthValue)
            }
            else -> 0L to Long.MAX_VALUE
        }
        transactionRepository.observeFiltered(filter.type, filter.category, filter.fundId, start, end, filter.search, filter.sort)
    }

    val uiState: StateFlow<TransactionListUiState> = combine(
        filters,
        filtered,
        combine(
            transactionRepository.observeCategories(TransactionType.INCOME),
            transactionRepository.observeCategories(TransactionType.EXPENSE)
        ) { income, expense ->
            CategoryLists(
                all = (income + expense).distinct().sorted(),
                income = income.sorted(),
                expense = expense.sorted()
            )
        },
        fundRepository.observeFunds(),
        settingsRepository.settings
    ) { filter, transactions, categoryLists, funds, settings ->
        TransactionListUiState(transactions, categoryLists, funds, filter, settings.currencyCode)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TransactionListUiState())

    fun setSearch(value: String) {
        filters.value = filters.value.copy(search = value)
    }

    fun setType(value: TransactionType?) {
        // The category filter belongs to a type; drop it when the type changes.
        filters.value = filters.value.copy(type = value, category = null)
    }

    fun setCategory(value: String?) {
        filters.value = filters.value.copy(category = value)
    }

    fun setFund(value: Long?) {
        filters.value = filters.value.copy(fundId = value)
    }

    fun setSort(value: String) {
        filters.value = filters.value.copy(sort = value)
    }

    fun setRange(value: String) {
        filters.value = filters.value.copy(range = value)
    }

    fun clearFilters() {
        filters.value = TransactionFilters()
    }

    fun delete(id: Long) {
        viewModelScope.launch { transactionRepository.softDelete(id) }
    }
}

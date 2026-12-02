package com.seatech.mybudgettracker.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.BudgetRepository
import com.seatech.mybudgettracker.data.repository.FundRepository
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.DashboardSummary
import com.seatech.mybudgettracker.domain.usecase.DashboardCalculator
import com.seatech.mybudgettracker.domain.usecase.FundCalculator
import com.seatech.mybudgettracker.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth
import javax.inject.Inject

data class DashboardUiState(
    val monthLabel: String = "",
    val summary: DashboardSummary? = null,
    val currencyCode: String = "PHP",
    val fundTotalCents: Long = 0L,
    val fundCount: Int = 0
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    budgetRepository: BudgetRepository,
    settingsRepository: SettingsRepository,
    fundRepository: FundRepository,
    private val calculator: DashboardCalculator,
    private val fundCalculator: FundCalculator
) : ViewModel() {

    private val selectedMonth = kotlinx.coroutines.flow.MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = selectedMonth

    val uiState: StateFlow<DashboardUiState> = combine(
        selectedMonth,
        selectedMonth.flatMapLatest { budgetRepository.observeMonthlyBudget(it.year, it.monthValue) },
        transactionRepository.observeAll(),
        fundRepository.observeFunds(),
        settingsRepository.settings
    ) { ym, budget, transactions, funds, settings ->
        val fundOverview = fundCalculator(funds, transactions)
        val balanceFromFunds = if (funds.isNotEmpty()) fundOverview.totalBalanceCents else null
        DashboardUiState(
            monthLabel = DateUtils.monthName(ym.year, ym.monthValue),
            summary = calculator.calculate(
                transactions = transactions,
                year = ym.year,
                month = ym.monthValue,
                monthlyBudgetCents = budget?.amountCents ?: 0L,
                openingBalanceCents = settings.openingBalanceCents,
                fundBalanceCents = balanceFromFunds
            ),
            currencyCode = settings.currencyCode,
            fundTotalCents = fundOverview.totalBalanceCents,
            fundCount = funds.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun moveMonth(delta: Int) {
        selectedMonth.value = selectedMonth.value.plusMonths(delta.toLong())
    }

    fun goToCurrentMonth() {
        selectedMonth.value = YearMonth.now()
    }
}

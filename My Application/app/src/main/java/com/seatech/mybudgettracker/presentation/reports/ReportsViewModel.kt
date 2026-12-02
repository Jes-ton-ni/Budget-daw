package com.seatech.mybudgettracker.presentation.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.CategoryShare
import com.seatech.mybudgettracker.domain.model.DailyPoint
import com.seatech.mybudgettracker.domain.model.FinancialSummary
import com.seatech.mybudgettracker.domain.model.MonthlyPoint
import com.seatech.mybudgettracker.domain.usecase.ReportsCalculator
import com.seatech.mybudgettracker.domain.usecase.SavingsCalculatorUseCase
import com.seatech.mybudgettracker.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class ReportsUiState(
    val tab: Int = 0,
    val range: String = "30D",
    val rangeLabel: String = "Last 30 days",
    val daily: List<DailyPoint> = emptyList(),
    val monthly: List<MonthlyPoint> = emptyList(),
    val yearly: List<MonthlyPoint> = emptyList(),
    val categories: List<CategoryShare> = emptyList(),
    val growth: List<MonthlyPoint> = emptyList(),
    val summary: FinancialSummary? = null,
    val currencyCode: String = "PHP"
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
    settingsRepository: SettingsRepository,
    private val reportsCalculator: ReportsCalculator,
    private val savingsCalculator: SavingsCalculatorUseCase
) : ViewModel() {

    private val tab = kotlinx.coroutines.flow.MutableStateFlow(0)
    private val range = kotlinx.coroutines.flow.MutableStateFlow("30D")

    val uiState: StateFlow<ReportsUiState> = combine(
        tab,
        range,
        transactionRepository.observeAll(),
        settingsRepository.settings
    ) { selectedTab, selectedRange, transactions, settings ->
        val now = System.currentTimeMillis()
        val ym = DateUtils.yearMonthOf(now)
        val (start, end, label, monthsInPeriod) = when (selectedRange) {
            "7D" -> Quadruple(DateUtils.startOfDay(now) - 6 * 86_400_000L, DateUtils.endOfDay(now), "Last 7 days", 1)
            "90D" -> Quadruple(DateUtils.startOfDay(now) - 89 * 86_400_000L, DateUtils.endOfDay(now), "Last 90 days", 3)
            "MONTH" -> Quadruple(
                DateUtils.startOfMonth(ym.year, ym.monthValue),
                DateUtils.endOfMonth(ym.year, ym.monthValue),
                DateUtils.monthName(ym.year, ym.monthValue), 1
            )
            "YEAR" -> Quadruple(DateUtils.startOfMonth(ym.year, 1), DateUtils.endOfMonth(ym.year, 12), "${ym.year}", 12)
            else -> Quadruple(DateUtils.startOfDay(now) - 29 * 86_400_000L, DateUtils.endOfDay(now), "Last 30 days", 1)
        }
        val inRange = transactions.filter { it.date in start..end }
        val days = ChronoUnit.DAYS.between(DateUtils.localDateOf(start), DateUtils.localDateOf(end)) + 1

        ReportsUiState(
            tab = selectedTab,
            range = selectedRange,
            rangeLabel = label,
            daily = reportsCalculator.dailySeries(inRange, start, end),
            monthly = reportsCalculator.monthlySeries(transactions, ym.year, ym.monthValue, 12),
            yearly = reportsCalculator.monthlySeries(transactions, ym.year, ym.monthValue, 12)
                .filter { it.year == ym.year },
            categories = reportsCalculator.categoryBreakdown(inRange),
            growth = savingsCalculator.growthSeries(transactions, ym.year, ym.monthValue, 12),
            summary = reportsCalculator.financialSummary(inRange, start, end, days.toInt()).copy(
                averageMonthlyExpenseCents =
                    com.seatech.mybudgettracker.domain.usecase.SavingsCalculator.totalExpenses(inRange) /
                    maxOf(1, monthsInPeriod)
            ),
            currencyCode = settings.currencyCode
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportsUiState())

    fun selectTab(index: Int) {
        tab.value = index.coerceIn(0, 5)
    }

    fun setRange(value: String) {
        range.value = value
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

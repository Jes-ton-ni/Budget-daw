package com.seatech.mybudgettracker.presentation.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.SavingsRepository
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.AppSettings
import com.seatech.mybudgettracker.domain.model.SavingsAllocation
import com.seatech.mybudgettracker.domain.model.SavingsGoal
import com.seatech.mybudgettracker.domain.model.SavingsOverview
import com.seatech.mybudgettracker.domain.usecase.SavingsCalculatorUseCase
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GoalProgress(
    val goal: SavingsGoal,
    val percent: Float,
    val remainingCents: Long
)

data class SavingsUiState(
    val overview: SavingsOverview? = null,
    val goals: List<GoalProgress> = emptyList(),
    val currencyCode: String = "PHP",
    val message: String? = null
)

@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val savingsRepository: SavingsRepository,
    transactionRepository: TransactionRepository,
    settingsRepository: SettingsRepository,
    private val savingsCalculator: SavingsCalculatorUseCase
) : ViewModel() {

    private val selectedGoalId = kotlinx.coroutines.flow.MutableStateFlow(0L)
    val allocations: StateFlow<List<SavingsAllocation>> = selectedGoalId
        .flatMapLatest { id -> if (id == 0L) kotlinx.coroutines.flow.flowOf(emptyList()) else savingsRepository.observeAllocations(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<SavingsUiState> = combine(
        transactionRepository.observeAll(),
        savingsRepository.observeGoals(),
        settingsRepository.settings
    ) { transactions, goals, settings ->
        SavingsUiState(
            overview = savingsCalculator.calculate(transactions),
            goals = goals.map { goal ->
                val percent = if (goal.targetCents > 0L)
                    (goal.savedCents.toFloat() / goal.targetCents.toFloat()) * 100f else 0f
                GoalProgress(goal, percent, (goal.targetCents - goal.savedCents).coerceAtLeast(0L))
            },
            currencyCode = settings.currencyCode
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavingsUiState())

    private val _message = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun selectGoal(id: Long) {
        selectedGoalId.value = id
    }

    fun saveGoal(name: String, targetText: String, targetDate: Long, notes: String, id: Long = 0L) {
        val target = CurrencyFormatter.parseToCents(targetText)
        when {
            name.isBlank() -> { _message.value = "Enter a goal name."; return }
            target == null || target <= 0L -> { _message.value = "Enter a valid target amount."; return }
            targetDate <= 0L -> { _message.value = "Choose a target date."; return }
        }
        viewModelScope.launch {
            val existing = if (id == 0L) null else savingsRepository.getGoal(id)
            savingsRepository.saveGoal(
                SavingsGoal(
                    id = id,
                    name = name.trim(),
                    targetCents = target!!,
                    savedCents = existing?.savedCents ?: 0L,
                    targetDate = targetDate,
                    notes = notes.trim(),
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )
            )
            _message.value = "Savings goal saved."
        }
    }

    fun addAllocation(goalId: Long, amountText: String, notes: String) {
        val amount = CurrencyFormatter.parseToCents(amountText)
        when {
            amount == null || amount <= 0L -> { _message.value = "Enter a valid amount."; return }
            goalId == 0L -> { _message.value = "Select a savings goal."; return }
        }
        viewModelScope.launch {
            savingsRepository.addAllocation(goalId, amount!!, notes.trim())
            _message.value = "Allocation saved. It is not counted as an expense."
        }
    }

    fun deleteAllocation(allocation: SavingsAllocation) {
        viewModelScope.launch {
            savingsRepository.deleteAllocation(allocation)
            _message.value = "Allocation removed."
        }
    }

    fun archiveGoal(id: Long) {
        viewModelScope.launch {
            savingsRepository.archiveGoal(id)
            _message.value = "Goal archived."
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

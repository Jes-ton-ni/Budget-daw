package com.seatech.mybudgettracker.presentation.funds

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.FundRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.Fund
import com.seatech.mybudgettracker.domain.model.FundType
import com.seatech.mybudgettracker.domain.model.FundsOverview
import com.seatech.mybudgettracker.domain.usecase.FundCalculator
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FundsUiState(
    val overview: FundsOverview? = null,
    val currencyCode: String = "PHP",
    val message: String? = null
)

@HiltViewModel
class FundsViewModel @Inject constructor(
    private val fundRepository: FundRepository,
    transactionRepository: TransactionRepository,
    private val calculator: FundCalculator,
    settingsRepository: com.seatech.mybudgettracker.data.repository.SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<FundsUiState> = combine(
        fundRepository.observeFunds(),
        transactionRepository.observeAll(),
        settingsRepository.settings
    ) { funds, transactions, settings ->
        FundsUiState(
            overview = calculator(funds, transactions),
            currencyCode = settings.currencyCode
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FundsUiState())

    fun saveFund(name: String, type: FundType, openingBalanceText: String, colorHex: String, id: Long = 0L) {
        val opening = CurrencyFormatter.parseToCents(openingBalanceText)
        when {
            name.isBlank() -> { setMessage("Enter a fund name."); return }
            opening == null -> { setMessage("Enter a valid opening balance (0 is allowed)."); return }
        }
        viewModelScope.launch {
            val existing = if (id == 0L) null else fundRepository.getFund(id)
            fundRepository.saveFund(
                Fund(
                    id = id,
                    name = name.trim(),
                    type = type,
                    openingBalanceCents = opening!!,
                    colorHex = colorHex,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )
            )
            setMessage("Fund saved.")
        }
    }

    fun archiveFund(id: Long) {
        viewModelScope.launch {
            fundRepository.archiveFund(id)
            setMessage("Fund archived. Its transactions are now unassigned.")
        }
    }

    fun clearMessage() {
        setMessage(null)
    }

    private fun setMessage(value: String?) {
        _message.value = value
    }

    private val _message = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message
}

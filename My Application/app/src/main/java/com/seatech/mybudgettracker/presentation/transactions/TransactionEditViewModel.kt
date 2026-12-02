package com.seatech.mybudgettracker.presentation.transactions

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.CategoryRepository
import com.seatech.mybudgettracker.data.repository.FundRepository
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.Category
import com.seatech.mybudgettracker.domain.model.Fund
import com.seatech.mybudgettracker.domain.model.PaymentMethod
import com.seatech.mybudgettracker.domain.model.Transaction
import com.seatech.mybudgettracker.domain.model.TransactionType
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionForm(
    val id: Long = 0,
    val description: String = "",
    val amount: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = "",
    val paymentMethod: String = "Cash",
    val fundId: Long = 1L,
    val notes: String = "",
    val date: Long = System.currentTimeMillis(),
    val error: String? = null,
    val saving: Boolean = false
)

@HiltViewModel
class TransactionEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    fundRepository: FundRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val funds: StateFlow<List<Fund>> = fundRepository.observeFunds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val form = kotlinx.coroutines.flow.MutableStateFlow(TransactionForm())
    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved: SharedFlow<Unit> = _saved

    val categories: StateFlow<List<Category>> = combine(
        categoryRepository.observeCategories(TransactionType.INCOME),
        categoryRepository.observeCategories(TransactionType.EXPENSE)
    ) { income, expense -> income + expense }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val paymentMethods: StateFlow<List<PaymentMethod>> = categoryRepository
        .observePaymentMethods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val settings: StateFlow<com.seatech.mybudgettracker.domain.model.AppSettings> = settingsRepository.settings
        .stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000),
            com.seatech.mybudgettracker.domain.model.AppSettings()
        )

    init {
        val id = savedStateHandle.get<String>("transactionId")?.toLongOrNull() ?: 0L
        if (savedStateHandle.get<String>("initialType") == "INCOME") {
            form.value = form.value.copy(type = TransactionType.INCOME)
        }
        if (id != 0L) {
            viewModelScope.launch {
                transactionRepository.getById(id)?.let { t ->
                    form.value = TransactionForm(
                        id = t.id,
                        description = t.description,
                        amount = CurrencyFormatter.format(t.amountCents).replace(CurrencyFormatter.symbol("PHP"), "").trim(),
                        type = t.type,
                        category = t.category,
                        paymentMethod = t.paymentMethod,
                        fundId = t.fundId,
                        notes = t.notes,
                        date = t.date
                    )
                }
            }
        }
    }

    fun setDescription(value: String) {
        form.value = form.value.copy(description = value, error = null)
    }

    fun setAmount(value: String) {
        form.value = form.value.copy(amount = value, error = null)
    }

    fun setType(value: TransactionType) {
        form.value = form.value.copy(type = value, category = "", error = null)
    }

    fun setCategory(value: String) {
        form.value = form.value.copy(category = value, error = null)
    }

    fun setPaymentMethod(value: String) {
        form.value = form.value.copy(paymentMethod = value)
    }

    fun setFund(value: Long) {
        form.value = form.value.copy(fundId = value)
    }

    fun setNotes(value: String) {
        form.value = form.value.copy(notes = value)
    }

    fun setDate(value: Long) {
        form.value = form.value.copy(date = value)
    }

    fun addCustomCategory(name: String) {
        viewModelScope.launch {
            if (name.isBlank()) {
                form.value = form.value.copy(error = "Enter a category name.")
                return@launch
            }
            val created = categoryRepository.addCustomCategory(name, form.value.type)
            form.value = form.value.copy(category = created.name, error = null)
        }
    }

    fun save() {
        val current = form.value
        val cents = CurrencyFormatter.parseToCents(current.amount)
        val error = when {
            current.description.isBlank() -> "Enter a description."
            current.description.length > 120 -> "Description is too long (max 120 characters)."
            cents == null -> "Enter a valid amount, for example 1250.50"
            cents <= 0L -> "Amount must be greater than zero."
            current.category.isBlank() -> "Select a category."
            else -> null
        }
        if (error != null) {
            form.value = current.copy(error = error)
            return
        }
        form.value = current.copy(saving = true, error = null)
        viewModelScope.launch {
            transactionRepository.save(
                Transaction(
                    id = current.id,
                    description = current.description.trim(),
                    amountCents = cents!!,
                    type = current.type,
                    category = current.category,
                    date = current.date,
                    paymentMethod = current.paymentMethod,
                    fundId = current.fundId,
                    notes = current.notes.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
            form.value = form.value.copy(saving = false)
            _saved.tryEmit(Unit)
        }
    }
}

package com.seatech.mybudgettracker.presentation.backup

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.BackupPayload
import com.seatech.mybudgettracker.data.repository.BackupRepository
import com.seatech.mybudgettracker.data.repository.TransactionRepository
import com.seatech.mybudgettracker.domain.model.Transaction
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BackupUiState(
    val message: String? = null,
    val preview: BackupPayload? = null,
    val busy: Boolean = false,
    val reportTransactions: List<Transaction> = emptyList()
)

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupRepository: BackupRepository,
    transactionRepository: TransactionRepository
) : ViewModel() {

    val transactions: StateFlow<List<Transaction>> = transactionRepository.observeAll()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState

    fun exportCsv(uri: Uri, transactions: List<Transaction>) {
        viewModelScope.launch {
            runCatching { backupRepository.exportTransactionsCsv() }
                .onSuccess { write(uri, it, "transactions CSV") }
                .onFailure { _uiState.value = _uiState.value.copy(message = "Export failed: ${it.message}") }
        }
    }

    fun exportReport(uri: Uri, transactions: List<Transaction>, label: String) {
        write(uri, backupRepository.exportReportCsv(transactions, label), "report CSV")
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(busy = true)
            runCatching { backupRepository.exportJson() }
                .onSuccess { write(uri, it, "database backup") }
                .onFailure { _uiState.value = _uiState.value.copy(busy = false, message = "Export failed: ${it.message}") }
        }
    }

    fun readBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(busy = true, message = null, preview = null)
            val text = try {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(busy = false, message = "Could not read the file: ${e.message}")
                return@launch
            }
            if (text == null) {
                _uiState.value = _uiState.value.copy(busy = false, message = "Could not read the file.")
                return@launch
            }
            runCatching { backupRepository.parseBackup(text) }
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        busy = false, preview = it,
                        message = "File validated. ${it.transactions.size} transactions and ${it.goals.size} goals will be ADDED."
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(busy = false, message = "Invalid backup: ${it.message}")
                }
        }
    }

    fun confirmRestore() {
        val payload = _uiState.value.preview ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(busy = true)
            runCatching { backupRepository.restore(payload) }
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        busy = false, preview = null,
                        message = "Restore complete: $it records added. Existing records were left untouched."
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(busy = false, message = "Restore failed: ${it.message}")
                }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    private fun write(uri: Uri, content: String, label: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(busy = true)
            val success = try {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(content.toByteArray(Charsets.UTF_8))
                    it.flush()
                } != null
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(busy = false, message = "Could not write file: ${e.message}")
                false
            }
            if (success) {
                _uiState.value = _uiState.value.copy(busy = false, message = "Exported $label successfully.")
            }
        }
    }
}

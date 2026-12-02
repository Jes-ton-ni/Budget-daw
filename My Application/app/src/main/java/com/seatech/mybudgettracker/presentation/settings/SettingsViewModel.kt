package com.seatech.mybudgettracker.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.domain.model.AppSettings
import com.seatech.mybudgettracker.security.BiometricAuth
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings()
    )

    private val _message = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    val biometricReady: Boolean get() = BiometricAuth.isReady(context)

    fun setBiometricEnabled(enabled: Boolean) {
        if (enabled && !biometricReady) {
            _message.value = "Set up a fingerprint, face unlock, or device PIN in Android Security first."
            return
        }
        viewModelScope.launch {
            settingsRepository.setBiometricEnabled(enabled)
            _message.value = if (enabled) "App lock enabled." else "App lock disabled."
        }
    }

    fun setTheme(mode: String) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setCurrency(code: String) {
        viewModelScope.launch { settingsRepository.setCurrency(code) }
    }

    fun setNotifications(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setNotificationsEnabled(enabled) }
    }

    fun setOpeningBalance(text: String) {
        val cents = CurrencyFormatter.parseToCents(text)
        if (cents == null) {
            _message.value = "Enter a valid opening balance (0 is allowed)."
            return
        }
        viewModelScope.launch {
            settingsRepository.setOpeningBalanceCents(cents)
            _message.value = "Opening balance updated."
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

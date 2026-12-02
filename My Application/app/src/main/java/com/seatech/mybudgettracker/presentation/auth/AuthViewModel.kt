package com.seatech.mybudgettracker.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seatech.mybudgettracker.data.repository.SettingsRepository
import com.seatech.mybudgettracker.domain.model.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        viewModelScope, SharingStarted.Eagerly, AppSettings()
    )

    private val _locked = kotlinx.coroutines.flow.MutableStateFlow(false)
    val locked: StateFlow<Boolean> = _locked

    init {
        viewModelScope.launch {
            _locked.value = settingsRepository.settings.first().biometricEnabled
        }
    }

    fun unlock() {
        _locked.value = false
    }

    fun lockOnBackground() {
        viewModelScope.launch {
            if (settingsRepository.settings.first().biometricEnabled) _locked.value = true
        }
    }

    fun refreshLockState() {
        viewModelScope.launch {
            _locked.value = settingsRepository.settings.first().biometricEnabled
        }
    }
}

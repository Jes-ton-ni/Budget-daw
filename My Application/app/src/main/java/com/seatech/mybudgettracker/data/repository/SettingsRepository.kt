package com.seatech.mybudgettracker.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.seatech.mybudgettracker.domain.model.AppSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object Keys {
        val BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val THEME = stringPreferencesKey("theme_mode")
        val CURRENCY = stringPreferencesKey("currency_code")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val OPENING_BALANCE = longPreferencesKey("opening_balance_cents")
        val LAST_DAILY_SUMMARY = stringPreferencesKey("last_daily_summary_day")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            biometricEnabled = prefs[Keys.BIOMETRIC] ?: false,
            themeMode = prefs[Keys.THEME] ?: "SYSTEM",
            currencyCode = prefs[Keys.CURRENCY] ?: "PHP",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            openingBalanceCents = prefs[Keys.OPENING_BALANCE] ?: 0L,
            lastDailySummaryDay = prefs[Keys.LAST_DAILY_SUMMARY] ?: ""
        )
    }

    suspend fun setBiometricEnabled(enabled: Boolean) =
        context.settingsDataStore.edit { it[Keys.BIOMETRIC] = enabled }

    suspend fun setThemeMode(mode: String) =
        context.settingsDataStore.edit { it[Keys.THEME] = mode }

    suspend fun setCurrency(code: String) =
        context.settingsDataStore.edit { it[Keys.CURRENCY] = code }

    suspend fun setNotificationsEnabled(enabled: Boolean) =
        context.settingsDataStore.edit { it[Keys.NOTIFICATIONS] = enabled }

    suspend fun setOpeningBalanceCents(cents: Long) =
        context.settingsDataStore.edit { it[Keys.OPENING_BALANCE] = cents }

    suspend fun setLastDailySummaryDay(day: String) =
        context.settingsDataStore.edit { it[Keys.LAST_DAILY_SUMMARY] = day }
}

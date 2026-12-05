package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.CoinwiseThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "coinwise_prefs")

data class UserPreferences(
    val themeMode: CoinwiseThemeMode = CoinwiseThemeMode.COINWISE_BLUE,
    val neonStateEnabled: Boolean = false,
    val currencyCode: String = "INR",
    val notificationsEnabled: Boolean = true,
    val budgetAlertThresholdPercent: Int = 80,
    val autoBackupEnabled: Boolean = true,
    val lastAutoBackupDayKey: String = "",
    val customDisplayName: String = "",
    val hasCompletedOnboarding: Boolean = false
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NEON_STATE = booleanPreferencesKey("neon_state")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BUDGET_ALERT_THRESHOLD = intPreferencesKey("budget_alert_threshold")
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val LAST_AUTO_BACKUP_DAY = stringPreferencesKey("last_auto_backup_day")
        val CUSTOM_DISPLAY_NAME = stringPreferencesKey("custom_display_name")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: CoinwiseThemeMode.COINWISE_BLUE.name
        val theme = CoinwiseThemeMode.entries.firstOrNull { it.name == themeName }
            ?: CoinwiseThemeMode.COINWISE_BLUE
        UserPreferences(
            themeMode = theme,
            neonStateEnabled = prefs[Keys.NEON_STATE] ?: false,
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: "INR",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            budgetAlertThresholdPercent = prefs[Keys.BUDGET_ALERT_THRESHOLD] ?: 80,
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: true,
            lastAutoBackupDayKey = prefs[Keys.LAST_AUTO_BACKUP_DAY] ?: "",
            customDisplayName = prefs[Keys.CUSTOM_DISPLAY_NAME] ?: "",
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferences.first()

    suspend fun setThemeMode(mode: CoinwiseThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setNeonStateEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NEON_STATE] = enabled }
    }

    suspend fun setCurrencyCode(code: String) {
        context.dataStore.edit { it[Keys.CURRENCY_CODE] = code }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setBudgetAlertThreshold(percent: Int) {
        context.dataStore.edit { it[Keys.BUDGET_ALERT_THRESHOLD] = percent.coerceIn(50, 100) }
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_BACKUP_ENABLED] = enabled }
    }

    suspend fun setLastAutoBackupDay(dayKey: String) {
        context.dataStore.edit { it[Keys.LAST_AUTO_BACKUP_DAY] = dayKey }
    }

    suspend fun setCustomDisplayName(name: String) {
        context.dataStore.edit { it[Keys.CUSTOM_DISPLAY_NAME] = name.trim() }
    }

    suspend fun setHasCompletedOnboarding(completed: Boolean) {
        context.dataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}

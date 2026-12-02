package com.nadinee.adventcalendar.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nadinee.adventcalendar.ui.theme.AdventThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.adventDataStore by preferencesDataStore(name = "advent_settings")

data class AdventSettings(
    val onboardingCompleted: Boolean = false,
    val devModeEnabled: Boolean = false,
    val simulatedCurrentDay: Int = 8,
    val reminderEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val themeMode: AdventThemeMode = AdventThemeMode.COZY_CLASSIC,
)

class AdventPreferences(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DEV_MODE_ENABLED = booleanPreferencesKey("dev_mode_enabled")
        val SIMULATED_CURRENT_DAY = intPreferencesKey("simulated_current_day")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<AdventSettings> =
        context.adventDataStore.data.map { prefs ->
            AdventSettings(
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                devModeEnabled = prefs[Keys.DEV_MODE_ENABLED] ?: false,
                simulatedCurrentDay = (prefs[Keys.SIMULATED_CURRENT_DAY] ?: 8).coerceIn(1, 24),
                reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                themeMode = AdventThemeMode.fromId(prefs[Keys.THEME_MODE]),
            )
        }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.adventDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setDevModeEnabled(enabled: Boolean) {
        context.adventDataStore.edit { it[Keys.DEV_MODE_ENABLED] = enabled }
    }

    suspend fun setSimulatedCurrentDay(day: Int) {
        context.adventDataStore.edit { it[Keys.SIMULATED_CURRENT_DAY] = day.coerceIn(1, 24) }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.adventDataStore.edit { it[Keys.REMINDER_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.adventDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: AdventThemeMode) {
        context.adventDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }
}

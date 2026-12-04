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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Context.adventDataStore by preferencesDataStore(name = "advent_settings")

data class AdventSettings(
    val onboardingCompleted: Boolean = false,
    val devModeEnabled: Boolean = false,
    val simulatedCurrentDay: Int = 8,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val soundEnabled: Boolean = true,
    val themeMode: AdventThemeMode = AdventThemeMode.COZY_CLASSIC,
)

data class VisitStats(
    val lastVisitDate: String? = null,
    val streakDays: Int = 0,
)

class AdventPreferences(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DEV_MODE_ENABLED = booleanPreferencesKey("dev_mode_enabled")
        val SIMULATED_CURRENT_DAY = intPreferencesKey("simulated_current_day")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_VISIT_DATE = stringPreferencesKey("last_visit_date")
        val VISIT_STREAK = intPreferencesKey("visit_streak")
    }

    val settingsFlow: Flow<AdventSettings> =
        context.adventDataStore.data.map { prefs ->
            AdventSettings(
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                devModeEnabled = prefs[Keys.DEV_MODE_ENABLED] ?: false,
                simulatedCurrentDay = (prefs[Keys.SIMULATED_CURRENT_DAY] ?: 8).coerceIn(1, 24),
                reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
                reminderHour = (prefs[Keys.REMINDER_HOUR] ?: 9).coerceIn(0, 23),
                reminderMinute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                themeMode = AdventThemeMode.fromId(prefs[Keys.THEME_MODE]),
            )
        }

    val visitStatsFlow: Flow<VisitStats> =
        context.adventDataStore.data.map { prefs ->
            VisitStats(
                lastVisitDate = prefs[Keys.LAST_VISIT_DATE],
                streakDays = prefs[Keys.VISIT_STREAK] ?: 0,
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

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.adventDataStore.edit { prefs ->
            prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun recordVisit() {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)

        val todayCalendar = Calendar.getInstance()
        val todayString = dateFormat.format(todayCalendar.time)

        val yesterdayCalendar = todayCalendar.clone() as Calendar
        yesterdayCalendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayString = dateFormat.format(yesterdayCalendar.time)

        context.adventDataStore.edit { prefs ->
            val lastVisitDate = prefs[Keys.LAST_VISIT_DATE]
            val currentStreak = prefs[Keys.VISIT_STREAK] ?: 0

            if (lastVisitDate == todayString) {
                return@edit
            }

            val newStreak = if (lastVisitDate == yesterdayString) {
                currentStreak + 1
            } else {
                1
            }

            prefs[Keys.LAST_VISIT_DATE] = todayString
            prefs[Keys.VISIT_STREAK] = newStreak
        }
    }
}

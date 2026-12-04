package com.nadinee.adventcalendar.data

import com.nadinee.adventcalendar.ui.theme.AdventThemeMode
import kotlinx.coroutines.flow.Flow

class AdventRepository(
    private val dao: AdventDao,
    private val preferences: AdventPreferences,
) {
    val progressFlow: Flow<List<AdventDayProgress>> = dao.observeAllProgress()
    val settingsFlow: Flow<AdventSettings> = preferences.settingsFlow
    val visitStatsFlow: Flow<VisitStats> = preferences.visitStatsFlow

    suspend fun recordVisit() {
        preferences.recordVisit()
    }

    suspend fun ensureSeeded() {
        if (dao.countRows() == 0) {
            dao.upsertAll(defaultInitialProgress())
        }
    }

    suspend fun openDay(day: Int) {
        val current = dao.getDay(day) ?: AdventDayProgress(day = day)
        if (!current.isOpened) {
            dao.upsertDay(current.copy(isOpened = true))
        }
    }

    suspend fun completeDayTask(day: Int) {
        val current = dao.getDay(day) ?: AdventDayProgress(day = day)
        dao.upsertDay(
            current.copy(
                isOpened = true,
                isCompleted = true,
                completedAtMillis = current.completedAtMillis ?: System.currentTimeMillis(),
            )
        )
    }

    suspend fun submitQuizAnswer(day: Int, selectedIndex: Int, isCorrect: Boolean) {
        val current = dao.getDay(day) ?: AdventDayProgress(day = day)
        dao.upsertDay(
            current.copy(
                isOpened = true,
                quizAnswered = true,
                quizCorrect = current.quizCorrect || isCorrect,
                selectedQuizOption = selectedIndex,
            )
        )
    }

    suspend fun resetProgress() {
        dao.clearAll()
        dao.upsertAll(freshDayOneProgress())
        preferences.setSimulatedCurrentDay(1)
        preferences.setDevModeEnabled(false)
    }

    suspend fun setOnboardingCompleted(completed: Boolean) =
        preferences.setOnboardingCompleted(completed)

    suspend fun setDevModeEnabled(enabled: Boolean) = preferences.setDevModeEnabled(enabled)

    suspend fun setSimulatedCurrentDay(day: Int) = preferences.setSimulatedCurrentDay(day)

    suspend fun setReminderEnabled(enabled: Boolean) = preferences.setReminderEnabled(enabled)

    suspend fun setReminderTime(hour: Int, minute: Int) = preferences.setReminderTime(hour, minute)

    suspend fun setSoundEnabled(enabled: Boolean) = preferences.setSoundEnabled(enabled)

    suspend fun setThemeMode(mode: AdventThemeMode) = preferences.setThemeMode(mode)

    companion object {
        fun defaultInitialProgress(): List<AdventDayProgress> {
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L
            return (1..24).map { day ->
                when (day) {
                    1 -> AdventDayProgress(day = 1, isOpened = true, isCompleted = false, quizAnswered = true, quizCorrect = true, selectedQuizOption = 1, completedAtMillis = now - 7 * dayMs)
                    2 -> AdventDayProgress(day = 2, isOpened = true, isCompleted = true, quizAnswered = true, quizCorrect = true, selectedQuizOption = 1, completedAtMillis = now - 6 * dayMs)
                    3 -> AdventDayProgress(day = 3, isOpened = true, isCompleted = false, quizAnswered = false, quizCorrect = false, completedAtMillis = now - 5 * dayMs)
                    4 -> AdventDayProgress(day = 4, isOpened = true, isCompleted = true, quizAnswered = true, quizCorrect = true, selectedQuizOption = 1, completedAtMillis = now - 4 * dayMs)
                    5 -> AdventDayProgress(day = 5, isOpened = true, isCompleted = false, quizAnswered = false, quizCorrect = false, completedAtMillis = now - 3 * dayMs)
                    6 -> AdventDayProgress(day = 6, isOpened = true, isCompleted = true, quizAnswered = true, quizCorrect = true, selectedQuizOption = 1, completedAtMillis = now - 2 * dayMs)
                    7 -> AdventDayProgress(day = 7, isOpened = true, isCompleted = true, quizAnswered = true, quizCorrect = true, selectedQuizOption = 1, completedAtMillis = now - 1 * dayMs)
                    else -> AdventDayProgress(day = day)
                }
            }
        }

        fun freshDayOneProgress(): List<AdventDayProgress> =
            (1..24).map { day -> AdventDayProgress(day = day) }
    }
}

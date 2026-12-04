package com.nadinee.adventcalendar.ui.viewmodel

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.graphics.alpha
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nadinee.adventcalendar.data.AdventDatabase
import com.nadinee.adventcalendar.data.AdventDayContent
import com.nadinee.adventcalendar.data.AdventDayProgress
import com.nadinee.adventcalendar.data.AdventPreferences
import com.nadinee.adventcalendar.data.AdventRepository
import com.nadinee.adventcalendar.data.AdventSeedData
import com.nadinee.adventcalendar.data.AdventSettings
import com.nadinee.adventcalendar.ui.theme.AdventThemeMode
import com.nadinee.adventcalendar.util.SoundEffects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import com.nadinee.adventcalendar.notifications.NotificationHelper
import com.nadinee.adventcalendar.notifications.ReminderScheduler
import kotlinx.coroutines.flow.first
import com.nadinee.adventcalendar.data.VisitStats

enum class DoorStatus {
    LOCKED,
    AVAILABLE,
    OPENED,
    COMPLETED,
}

data class AdventDayItem(
    val content: AdventDayContent,
    val progress: AdventDayProgress,
    val status: DoorStatus,
)

enum class BadgeAccent {
    GOLD,
    RUBY,
    EMERALD,
    SKY,
}

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean,
    val accent: BadgeAccent,
)

sealed interface AdventUiState {
    data object Loading : AdventUiState

    data class Success(
        val days: List<AdventDayItem>,
        val settings: AdventSettings,
        val openedCount: Int,
        val completedCount: Int,
        val quizAnsweredCount: Int,
        val quizCorrectCount: Int,
        val quizAccuracyPercent: Int,
        val totalStars: Int,
        val openedDaysStreak: Int,
        val visitStreakDays: Int,
        val daysUntilChristmas: Int,
        val progressPercent: Int,
        val badges: List<AchievementBadge>,
        val toastMessage: String?,
        val daysUntilNewYear: Int,
        val currentDay: Int
    ) : AdventUiState
}

class AdventViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AdventRepository
    private val toastFlow = MutableStateFlow<String?>(null)

    init {
        val db = AdventDatabase.getInstance(application)
        val prefs = AdventPreferences(application)

        repository = AdventRepository(db.adventDao(), prefs)

        NotificationHelper.createNotificationChannel(application)

        viewModelScope.launch {
            repository.ensureSeeded()
            repository.recordVisit()

            val settings = repository.settingsFlow.first()

            if (settings.reminderEnabled) {
                ReminderScheduler.schedule(
                    context = application,
                    hour = settings.reminderHour,
                    minute = settings.reminderMinute
                )
            } else {
                ReminderScheduler.cancel(application)
            }
        }
    }

    val uiState: StateFlow<AdventUiState> =
        combine(
            repository.progressFlow,
            repository.settingsFlow,
            repository.visitStatsFlow,
            toastFlow
        ) { progressList, settings, visitStats, toast ->
            buildSuccessState(progressList, settings, visitStats, toast)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AdventUiState.Loading,
        )

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buildSuccessState(
        progressList: List<AdventDayProgress>,
        settings: AdventSettings,
        visitStats: VisitStats,
        toast: String?
    ): AdventUiState.Success {
        val progressByDay = progressList.associateBy { it.day }

        val today = LocalDate.now()

        // Реальный день календаря
        val realCurrentDay = if (today.monthValue == 12) {
            today.dayOfMonth.coerceIn(1, 24)
        } else {
            1
        }

        val devMode = settings.devModeEnabled

        // Для разблокировки окон
        val currentDay = if (devMode) {
            24
        } else {
            realCurrentDay
        }

        // Для нижнего большого окна
        val displayCurrentDay = if (devMode) {
            settings.simulatedCurrentDay.coerceIn(1, 24)
        } else {
            realCurrentDay
        }

        val items = AdventSeedData.days.map { content ->
            val progress = progressByDay[content.day]
                ?: AdventDayProgress(day = content.day)

            val status = when {
                progress.isCompleted -> DoorStatus.COMPLETED
                progress.isOpened -> DoorStatus.OPENED
                content.day <= currentDay -> DoorStatus.AVAILABLE
                else -> DoorStatus.LOCKED
            }

            AdventDayItem(
                content = content,
                progress = progress,
                status = status
            )
        }


        val openedCount = items.count { it.progress.isOpened || it.progress.isCompleted }
        val completedCount = items.count { it.progress.isCompleted }
        val quizAnsweredCount = items.count { it.progress.quizAnswered }
        val quizCorrectCount = items.count { it.progress.quizCorrect }
        val quizAccuracyPercent =
            if (quizAnsweredCount == 0) 100 else ((quizCorrectCount * 100f) / quizAnsweredCount).toInt()

        val totalStars =
            items.sumOf { item ->
                var stars = 0
                if (item.progress.isCompleted) stars += item.content.rewardStars
                if (item.progress.quizCorrect) stars += item.content.quizRewardStars
                stars
            }

        val streakDays = computeConsecutiveStreak(items)

        val christmasDate = LocalDate.of(today.year, 12, 24)
        val newYearDate = LocalDate.of(
            today.year + 1,
            1,
            1
        )

        val daysUntilChristmas = ChronoUnit.DAYS
            .between(today, christmasDate)
            .toInt()
            .coerceAtLeast(0)

        val daysUntilNewYear = ChronoUnit.DAYS
            .between(today, newYearDate)
            .toInt()
            .coerceAtLeast(0)

        val progressPercent = ((openedCount * 100f) / 24f).toInt().coerceIn(0, 100)

        val day21Opened = items.firstOrNull { it.content.day == 21 }?.let {
            it.progress.isOpened || it.progress.isCompleted
        } ?: false

        val badges =
            listOf(
                AchievementBadge(
                    id = "first_star",
                    title = "Первая звезда",
                    description = "Открыт 1 день календаря",
                    isUnlocked = openedCount >= 1,
                    accent = BadgeAccent.GOLD,
                ),
                AchievementBadge(
                    id = "warm_heart",
                    title = "Тёплое сердце",
                    description = "3 добрых рождественских дела",
                    isUnlocked = completedCount >= 3,
                    accent = BadgeAccent.RUBY,
                ),
                AchievementBadge(
                    id = "santa_scholar",
                    title = "Эрудит Санты",
                    description = "3 викторины без ошибок",
                    isUnlocked = quizCorrectCount >= 3,
                    accent = BadgeAccent.EMERALD,
                ),
                AchievementBadge(
                    id = "fairy_finale",
                    title = "Финал сказки",
                    description = "Завершить все 24 дня пути",
                    isUnlocked = completedCount >= 24,
                    accent = BadgeAccent.GOLD,
                ),
                AchievementBadge(
                    id = "tradition_keeper",
                    title = "Хранитель традиций",
                    description = "Открыто 12 окон календаря",
                    isUnlocked = openedCount >= 12,
                    accent = BadgeAccent.SKY,
                ),
                AchievementBadge(
                    id = "cozy_week",
                    title = "Сияние декады",
                    description = "Выполнено 10 заданий Адвента",
                    isUnlocked = completedCount >= 10,
                    accent = BadgeAccent.RUBY,
                ),
                AchievementBadge(
                    id = "solstice_magic",
                    title = "Огонь Йоля",
                    description = "Открыть окно солнцестояния (21 дек)",
                    isUnlocked = day21Opened,
                    accent = BadgeAccent.EMERALD,
                ),
                AchievementBadge(
                    id = "star_collector",
                    title = "Звёздный мастер",
                    description = "Собрать 800 рождественских звёзд",
                    isUnlocked = totalStars >= 800,
                    accent = BadgeAccent.GOLD,
                ),
            )

        return AdventUiState.Success(
            days = items,
            settings = settings,
            openedCount = openedCount,
            completedCount = completedCount,
            quizAnsweredCount = quizAnsweredCount,
            quizCorrectCount = quizCorrectCount,
            quizAccuracyPercent = quizAccuracyPercent,
            totalStars = totalStars,
            openedDaysStreak = computeConsecutiveStreak(items),
            visitStreakDays = visitStats.streakDays,
            daysUntilChristmas = daysUntilChristmas,
            progressPercent = progressPercent,
            badges = badges,
            toastMessage = toast,
            daysUntilNewYear = daysUntilNewYear,
            currentDay = displayCurrentDay
        )
    }

    private fun computeConsecutiveStreak(items: List<AdventDayItem>): Int {
        var streak = 0
        for (item in items) {
            if (item.progress.isOpened || item.progress.isCompleted) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    fun showToast(message: String) {
        toastFlow.value = message
    }

    fun clearToast() {
        toastFlow.value = null
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.setOnboardingCompleted(true) }
    }

    fun toggleDevMode(enable: Boolean? = null) {
        viewModelScope.launch {
            val current = (uiState.value as? AdventUiState.Success)?.settings?.devModeEnabled ?: false
            val next = enable ?: !current
            repository.setDevModeEnabled(next)
            toastFlow.value =
                if (next) {
                    "Тестовый режим: все 24 дня разблокированы!"
                } else {
                    "Обычный режим: открываем по календарю"
                }
        }
    }

    fun openDay(day: Int) {
        viewModelScope.launch {
            val soundEnabled =
                (uiState.value as? AdventUiState.Success)?.settings?.soundEnabled ?: true
            SoundEffects.playCrystalChime(soundEnabled)
            repository.openDay(day)
        }
    }

    fun completeDayTask(day: Int) {
        viewModelScope.launch {
            val soundEnabled =
                (uiState.value as? AdventUiState.Success)?.settings?.soundEnabled ?: true
            SoundEffects.playCrystalChime(soundEnabled)
            repository.completeDayTask(day)
            val reward = AdventSeedData.forDay(day).rewardStars
            toastFlow.value = "День $day выполнен! +$reward звёзд"
        }
    }

    fun submitQuizAnswer(day: Int, selectedIndex: Int) {
        viewModelScope.launch {
            val content = AdventSeedData.forDay(day)
            val isCorrect = selectedIndex == content.correctOptionIndex
            val soundEnabled =
                (uiState.value as? AdventUiState.Success)?.settings?.soundEnabled ?: true
            if (isCorrect) {
                SoundEffects.playCrystalChime(soundEnabled)
            }
            repository.submitQuizAnswer(day, selectedIndex, isCorrect)
        }
    }

    fun advanceSimulatedDay() {
        viewModelScope.launch {
            val current =
                (uiState.value as? AdventUiState.Success)?.settings?.simulatedCurrentDay ?: 8
            if (current < 24) {
                val next = current + 1
                repository.setSimulatedCurrentDay(next)
                toastFlow.value = "Симуляция: наступило $next декабря!"
            } else {
                toastFlow.value = "Уже 24 декабря — Сочельник наступил!"
            }
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            toastFlow.value = "Прогресс сброшен к 1 декабря"
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setReminderEnabled(enabled)

            if (enabled) {
                val settings = repository.settingsFlow.first()

                ReminderScheduler.schedule(
                    context = getApplication(),
                    hour = settings.reminderHour,
                    minute = settings.reminderMinute
                )

                val formattedTime = String.format(
                    java.util.Locale.getDefault(),
                    "%02d:%02d",
                    settings.reminderHour,
                    settings.reminderMinute
                )

                toastFlow.value = "Напоминания включены: $formattedTime"
            } else {
                ReminderScheduler.cancel(getApplication())
                toastFlow.value = "Напоминания отключены"
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
            if (enabled) SoundEffects.playCrystalChime(true)
        }
    }

    fun setThemeMode(mode: AdventThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminderTime(hour, minute)

            val settings = repository.settingsFlow.first()

            if (settings.reminderEnabled) {
                ReminderScheduler.schedule(
                    context = getApplication(),
                    hour = settings.reminderHour,
                    minute = settings.reminderMinute
                )
            }

            val formattedTime = String.format(
                java.util.Locale.getDefault(),
                "%02d:%02d",
                hour,
                minute
            )

            toastFlow.value = "Время напоминания: $formattedTime"
        }
    }
}

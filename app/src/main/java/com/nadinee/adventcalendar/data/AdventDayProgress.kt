package com.nadinee.adventcalendar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "advent_day_progress")
data class AdventDayProgress(
    @PrimaryKey val day: Int,
    val isOpened: Boolean = false,
    val isCompleted: Boolean = false,
    val quizAnswered: Boolean = false,
    val quizCorrect: Boolean = false,
    val selectedQuizOption: Int? = null,
    val completedAtMillis: Long? = null,
)

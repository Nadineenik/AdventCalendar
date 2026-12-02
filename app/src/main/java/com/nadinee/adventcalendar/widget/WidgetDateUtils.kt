package com.nadinee.adventcalendar.widget

import java.util.Calendar
import java.util.TimeZone

object WidgetDateUtils {

    fun daysUntilChristmas(): Int {
        val today = Calendar.getInstance()

        val year = today.get(Calendar.YEAR)
        val month = today.get(Calendar.MONTH)
        val day = today.get(Calendar.DAY_OF_MONTH)

        val christmasYear = if (
            month < Calendar.DECEMBER ||
            (month == Calendar.DECEMBER && day <= 24)
        ) {
            year
        } else {
            year + 1
        }

        return daysBetween(
            year,
            month,
            day,
            christmasYear,
            Calendar.DECEMBER,
            24
        )
    }

    fun daysUntilNewYear(): Int {
        val today = Calendar.getInstance()

        return daysBetween(
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH),
            today.get(Calendar.YEAR) + 1,
            Calendar.JANUARY,
            1
        )
    }

    private fun daysBetween(
        startYear: Int,
        startMonth: Int,
        startDay: Int,
        endYear: Int,
        endMonth: Int,
        endDay: Int
    ): Int {

        fun utcDay(
            year: Int,
            month: Int,
            day: Int
        ): Long {
            val calendar = Calendar.getInstance(
                TimeZone.getTimeZone("UTC")
            )

            calendar.clear()
            calendar.set(year, month, day)

            return calendar.timeInMillis / 86_400_000L
        }

        return (
                utcDay(endYear, endMonth, endDay) -
                        utcDay(startYear, startMonth, startDay)
                ).toInt().coerceAtLeast(0)
    }

    fun daysLabel(days: Int): String {
        val lastTwo = days % 100
        val last = days % 10

        val word = when {
            lastTwo in 11..14 -> "дней"
            last == 1 -> "день"
            last in 2..4 -> "дня"
            else -> "дней"
        }

        return "$days $word"
    }
}

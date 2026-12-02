package com.nadinee.adventcalendar.widget

import android.annotation.SuppressLint
import android.content.Context
import java.util.Calendar
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.appwidget.provideContent
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import com.nadinee.adventcalendar.MainActivity

@SuppressLint("RestrictedApi")
private val ForestGreen = androidx.glance.unit.ColorProvider(
    androidx.compose.ui.graphics.Color(0xFF173B2E)
)

class AdventWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val christmasYear =
            if (month < Calendar.DECEMBER ||
                (month == Calendar.DECEMBER && day <= 24)
            ) year else year + 1

        val christmasDays = WidgetDateUtils.daysUntilChristmas()
        val newYearDays = WidgetDateUtils.daysUntilNewYear()

        provideContent {
            AdventWidgetContent(
                christmasDays = christmasDays,
                newYearDays = newYearDays
            )
        }
    }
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
            java.util.TimeZone.getTimeZone("UTC")
        )
        calendar.clear()
        calendar.set(year, month, day)
        return calendar.timeInMillis / 86_400_000L
    }

    return (utcDay(endYear, endMonth, endDay) -
            utcDay(startYear, startMonth, startDay))
        .toInt()
        .coerceAtLeast(0)
}

private fun daysLabel(days: Int): String {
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

@SuppressLint("RestrictedApi")
@Composable
private fun AdventWidgetContent(
    christmasDays: Int,
    newYearDays: Int
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Color(0xFF173B2E)
            )
            .cornerRadius(20.dp)
            .padding(16.dp)
            .clickable(
                actionStartActivity<MainActivity>()
            ),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {

        Text(
            text = "✦ ADVENT MAGIC ✦",
            style = TextStyle(
                color = ColorProvider(
                    androidx.compose.ui.graphics.Color(0xFFE6C77A)
                ),
                fontSize = 12.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        Text(
            text = "🎄 До Рождества",
            style = TextStyle(
                color = ColorProvider(
                    androidx.compose.ui.graphics.Color(0xFFFFF4DF)
                ),
                fontSize = 14.sp
            )
        )

        Text(
            text = WidgetDateUtils.daysLabel(christmasDays),
            style = TextStyle(
                color = ColorProvider(
                    androidx.compose.ui.graphics.Color(0xFFE6C77A)
                ),
                fontSize = 25.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    androidx.compose.ui.graphics.Color(0xFFB99A53)
                )
        ) {}

        Spacer(modifier = GlanceModifier.height(10.dp))

        Text(
            text = "🎆 До Нового года",
            style = TextStyle(
                color = ColorProvider(
                    androidx.compose.ui.graphics.Color(0xFFFFF4DF)
                ),
                fontSize = 14.sp
            )
        )

        Text(
            text = WidgetDateUtils.daysLabel(newYearDays),
            style = TextStyle(
                color = ColorProvider(
                    androidx.compose.ui.graphics.Color(0xFFE6C77A)
                ),
                fontSize = 25.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(6.dp))

        Text(
            text = "Пусть сбудутся мечты ✨",
            style = TextStyle(
                color = ColorProvider(
                    androidx.compose.ui.graphics.Color(0xFFD8E1D9)
                ),
                fontSize = 11.sp
            )
        )
    }
}

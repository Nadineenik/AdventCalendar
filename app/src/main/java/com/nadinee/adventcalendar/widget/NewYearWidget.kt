
package com.nadinee.adventcalendar.widget

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.nadinee.adventcalendar.MainActivity

private val Gold = Color(0xFFE6C77A)
private val Cream = Color(0xFFFFF4DF)
private val Forest = Color(0xFF173B2E)

class NewYearWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        val days = WidgetDateUtils.daysUntilNewYear()

        provideContent {
            CountdownWidgetContent(
                title = "До Нового года",
                icon = "🎆",
                days = days,
                backgroundColor = Forest,
                accentColor = Gold,
                wish = "Скоро начнётся новая история ✨"
            )
        }
    }
}

class ChristmasWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        val days = WidgetDateUtils.daysUntilChristmas()

        provideContent {
            CountdownWidgetContent(
                title = "До Рождества",
                icon = "🎄",
                days = days,
                backgroundColor = Color(0xFF651F2B),
                accentColor = Color(0xFFF1DDAF),
                wish = "Время маленьких чудес ✨"
            )
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
fun CountdownWidgetContent(
    title: String,
    icon: String,
    days: Int,
    backgroundColor: Color,
    accentColor: Color,
    wish: String
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(backgroundColor)
            .cornerRadius(20.dp)
            .padding(14.dp)
            .clickable(
                actionStartActivity<MainActivity>()
            ),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {

        Text(
            text = "✦ ADVENT MAGIC ✦",
            style = TextStyle(
                color = ColorProvider(accentColor),
                fontSize = 11.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        Text(
            text = icon,
            style = TextStyle(fontSize = 25.sp)
        )

        Spacer(modifier = GlanceModifier.height(5.dp))

        Text(
            text = title,
            style = TextStyle(
                color = ColorProvider(Cream),
                fontSize = 15.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(5.dp))

        Text(
            text = WidgetDateUtils.daysLabel(days),
            style = TextStyle(
                color = ColorProvider(accentColor),
                fontSize = 30.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(accentColor)
        ) {}

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = wish,
            style = TextStyle(
                color = ColorProvider(Cream),
                fontSize = 10.sp
            )
        )
    }
}

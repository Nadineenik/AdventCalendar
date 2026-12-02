package com.nadinee.adventcalendar.widget

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import com.nadinee.adventcalendar.MainActivity

private val TreeGreen = Color(0xFF173B2E)
private val Mint = Color(0xFF83CDAE)
private val TreeGold = Color(0xFFE6C77A)
private val TreeCream = Color(0xFFFFF4DF)

class ChristmasTreeWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        provideContent {
            ChristmasTreeContent()
        }
    }
}

@SuppressLint("RestrictedApi")
@Composable
private fun ChristmasTreeContent() {

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(TreeGreen)
            .cornerRadius(20.dp)
            .padding(8.dp)
            .clickable(
                actionStartActivity<MainActivity>()
            ),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {

        Text(
            text = "✦",
            style = TextStyle(
                color = ColorProvider(TreeGold),
                fontSize = 27.sp
            )
        )

        Text(
            text = "< >",
            style = TextStyle(
                color = ColorProvider(Mint),
                fontSize = 19.sp
            )
        )

        Text(
            text = "  <────>  ",
            style = TextStyle(
                color = ColorProvider(Mint),
                fontSize = 17.sp
            )
        )

        Text(
            text = " <  ===  > ",
            style = TextStyle(
                color = ColorProvider(Mint),
                fontSize = 16.sp
            )
        )

        Text(
            text = " <────────> ",
            style = TextStyle(
                color = ColorProvider(Mint),
                fontSize = 16.sp
            )
        )

        Text(
            text = " <  ======  > ",
            style = TextStyle(
                color = ColorProvider(Mint),
                fontSize = 15.sp
            )
        )

        Text(
            text = "<────────────>",
            style = TextStyle(
                color = ColorProvider(Mint),
                fontSize = 15.sp
            )
        )

        Text(
            text = "  <  ======  >  ",
            style = TextStyle(
                color = ColorProvider(Mint),
                fontSize = 14.sp
            )
        )

        Text(
            text = "🎄  <────────>  🎄",
            style = TextStyle(
                color = ColorProvider(TreeGold),
                fontSize = 13.sp
            )
        )

        Text(
            text = "       ||       ",
            style = TextStyle(
                color = ColorProvider(TreeGold),
                fontSize = 17.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        Text(
            text = "🎁  🎀  🎁",
            style = TextStyle(fontSize = 24.sp)
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        Text(
            text = "ADVENT MAGIC",
            style = TextStyle(
                color = ColorProvider(TreeGold),
                fontSize = 11.sp
            )
        )

        Text(
            text = "Merry Christmas! ✨",
            style = TextStyle(
                color = ColorProvider(TreeCream),
                fontSize = 10.sp
            )
        )
    }
}

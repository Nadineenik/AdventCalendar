
package com.nadinee.adventcalendar.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import java.lang.Math.PI
import java.lang.Math.cos
import java.lang.Math.sin


@Composable
fun TodayWindowMagic(
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    val transition = rememberInfiniteTransition(label = "today_window_magic")

    val sparkle by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "magic_sparkle",
    )

    val glow by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "magic_glow",
    )

    val snowRotation by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "snow_rotation",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val inset = 5.dp.toPx()
        val corner = 12.dp.toPx()

        // Soft golden frame
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    palette.garlandGold.copy(alpha = glow),
                    palette.secondaryBright.copy(alpha = sparkle),
                    palette.garlandGold.copy(alpha = glow),
                ),
            ),
            topLeft = Offset(inset, inset),
            size = androidx.compose.ui.geometry.Size(
                width = size.width - inset * 2,
                height = size.height - inset * 2,
            ),
            cornerRadius = CornerRadius(corner),
            style = Stroke(width = 2.dp.toPx()),
        )

        // Four-point magical stars
        val stars = listOf(
            Offset(size.width * 0.24f, size.height * 0.10f),
            Offset(size.width * 0.50f, size.height * 0.07f),
            Offset(size.width * 0.76f, size.height * 0.10f),
        )

        stars.forEachIndexed { index, position ->
            val alpha = if (index % 2 == 0) sparkle else 1.1f - sparkle * 0.5f
            val radius = if (index == 1) 4.dp.toPx() else 3.dp.toPx()

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.garlandGold.copy(alpha = alpha * 0.6f),
                        palette.garlandGold.copy(alpha = 0f),
                    ),
                    center = position,
                    radius = radius * 3f,
                ),
                radius = radius * 3f,
                center = position,
            )

            val star = Path().apply {
                moveTo(position.x, position.y - radius)
                lineTo(position.x + radius * 0.3f, position.y - radius * 0.3f)
                lineTo(position.x + radius, position.y)
                lineTo(position.x + radius * 0.3f, position.y + radius * 0.3f)
                lineTo(position.x, position.y + radius)
                lineTo(position.x - radius * 0.3f, position.y + radius * 0.3f)
                lineTo(position.x - radius, position.y)
                lineTo(position.x - radius * 0.3f, position.y - radius * 0.3f)
                close()
            }

            drawPath(
                path = star,
                color = palette.secondaryBright.copy(alpha = alpha),
            )
        }

        // Delicate snowflakes near the side shutters
        val snowflakes = listOf(
            Offset(size.width * 0.10f, size.height * 0.35f),
            Offset(size.width * 0.90f, size.height * 0.65f),
        )

        snowflakes.forEachIndexed { index, center ->
            val radius = 5.dp.toPx()
            val angleOffset = if (index == 0) snowRotation else -snowRotation

            for (arm in 0 until 6) {
                val angle = (arm * 60f + angleOffset) * PI / 180f
                val end = Offset(
                    x = center.x + cos(angle).toFloat() * radius,
                    y = center.y + sin(angle).toFloat() * radius,
                )

                drawLine(
                    color = palette.secondaryBright.copy(alpha = sparkle * 0.8f),
                    start = center,
                    end = end,
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            drawCircle(
                color = palette.garlandGold.copy(alpha = sparkle),
                radius = 1.5.dp.toPx(),
                center = center,
            )
        }
    }
}

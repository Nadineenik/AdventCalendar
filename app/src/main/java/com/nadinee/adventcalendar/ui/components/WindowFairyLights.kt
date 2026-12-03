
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette

@Composable
fun WindowFairyLights(
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current

    val transition = rememberInfiniteTransition(label = "window_fairy_lights")

    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "window_light_pulse",
    )

    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        val w = size.width
        val h = size.height

        val inset = 5.dp.toPx()
        val left = inset
        val right = w - inset
        val top = inset
        val bottom = h - inset

        val cornerRadius = 9.dp.toPx()

        // Garland wire around the window
        val wirePath = androidx.compose.ui.graphics.Path().apply {
            moveTo(left, top + cornerRadius)
            lineTo(left, bottom - cornerRadius)
            quadraticTo(left, bottom, left + cornerRadius, bottom)

            lineTo(right - cornerRadius, bottom)
            quadraticTo(right, bottom, right, bottom - cornerRadius)

            lineTo(right, top + cornerRadius)
            quadraticTo(right, top, right - cornerRadius, top)

            lineTo(left + cornerRadius, top)
            quadraticTo(left, top, left, top + cornerRadius)
        }

        drawPath(
            path = wirePath,
            color = palette.pineBorder,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
            ),
        )

        val bulbColors = listOf(
            palette.garlandGold,
            palette.garlandRuby,
            palette.garlandEmerald,
            palette.garlandBlue,
        )

        val bulbs = buildList {
            val horizontalCount = 5
            val verticalCount = 4

            for (i in 0 until horizontalCount) {
                val fraction = (i + 0.5f) / horizontalCount
                add(Offset(left + (right - left) * fraction, top))
            }

            for (i in 0 until verticalCount) {
                val fraction = (i + 0.5f) / verticalCount
                add(Offset(right, top + (bottom - top) * fraction))
            }

            for (i in 0 until horizontalCount) {
                val fraction = (i + 0.5f) / horizontalCount
                add(Offset(right - (right - left) * fraction, bottom))
            }

            for (i in 0 until verticalCount) {
                val fraction = (i + 0.5f) / verticalCount
                add(Offset(left, bottom - (bottom - top) * fraction))
            }
        }

        bulbs.forEachIndexed { index, position ->
            val color = bulbColors[index % bulbColors.size]
            val alpha = if (index % 2 == 0) pulse else 1.2f - pulse

            // Soft glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = alpha * 0.65f),
                        Color.Transparent,
                    ),
                    center = position,
                    radius = 11.dp.toPx(),
                ),
                radius = 11.dp.toPx(),
                center = position,
            )

            drawCircle(
                color = color.copy(alpha = alpha),
                radius = 2.8.dp.toPx(),
                center = position,
            )
        }
    }
}

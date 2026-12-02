package com.nadinee.adventcalendar.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Deck
import androidx.compose.material.icons.filled.HolidayVillage
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.adventcalendar.ui.components.FestiveAmbientBackdrop
import com.nadinee.adventcalendar.ui.components.FestiveAsyncImage
import com.nadinee.adventcalendar.ui.components.FestiveIciclesAndGarlandStrip
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import com.nadinee.adventcalendar.ui.theme.PlayfairDisplayFontFamily
import com.nadinee.adventcalendar.util.StitchImages

@Composable
fun WelcomeScreen(
    devModeEnabled: Boolean,
    currentDay: Int,
    onToggleDevMode: (Boolean) -> Unit,
    onStartMagic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    val shimmerTransition = rememberInfiniteTransition(label = "cta_shimmer")
    val glowAlpha by
    shimmerTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_alpha",
    )

    Box(modifier = modifier.fillMaxSize()) {
        FestiveAmbientBackdrop()

        Column(
            modifier =
                Modifier.fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FestiveIciclesAndGarlandStrip(showIcicles = true, height = 38.dp)

            Column(
                modifier =
                    Modifier.widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Challenge Badge Pill
                Row(
                    modifier =
                        Modifier.clip(RoundedCornerShape(50))
                            .background(palette.surfaceContainerHigh.copy(alpha = 0.92f))
                            .border(1.dp, palette.secondary.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Celebration,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "РОЖДЕСТВЕНСКИЙ ВЫПУСК • ПРОЕКТ #1",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.secondary,
                        letterSpacing = 0.9.sp,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Christmas Advent Calendar",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        lineHeight = 33.sp,
                        color = palette.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "24 дня праздничных тайн, уютных сюрпризов и новогоднего волшебства",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Hero Card: Cozy Christmas Cottage
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .height(236.dp)
                            .shadow(20.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .border(2.dp, palette.secondary.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                            .background(palette.surfaceContainer)
                ) {
                    FestiveAsyncImage(
                        imageUrl = StitchImages.WELCOME_COTTAGE_URL,
                        contentDescription = "Уютный скандинавский домик под снегом",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier =
                            Modifier.fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors =
                                            listOf(
                                                palette.rubyDark.copy(alpha = 0.25f),
                                                Color.Transparent,
                                                palette.background.copy(alpha = 0.92f),
                                            )
                                    )
                                )
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier =
                                    Modifier.clip(RoundedCornerShape(50))
                                        .background(palette.background.copy(alpha = 0.85f))
                                        .border(1.dp, palette.secondary.copy(alpha = 0.35f), RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HolidayVillage,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Зимняя Сказка",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.onSecondaryContainer,
                                )
                            }

                            Box(
                                modifier =
                                    Modifier.size(34.dp)
                                        .clip(CircleShape)
                                        .background(palette.background.copy(alpha = 0.85f))
                                        .border(1.dp, palette.secondary.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Column {
                                Text(
                                    text = "РОЖДЕСТВЕНСКИЙ СЕЗОН",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.secondary,
                                    letterSpacing = 1.sp,
                                )
                                Text(
                                    text = "Уютный Домик",
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = palette.onSurface,
                                )
                            }

                            Row(
                                modifier =
                                    Modifier.clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(palette.primaryContainer, palette.rubyDark)
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            palette.primaryBright.copy(alpha = 0.4f),
                                            RoundedCornerShape(12.dp),
                                        )
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LockOpen,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "День $currentDay готов",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.onPrimary,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Feature Cards
                WelcomeFeatureCard(
                    icon = Icons.Filled.CardGiftcard,
                    title = "24 окошка с подарками",
                    subtitle = "Праздничные сюрпризы, рецепты какао и мини-игры",
                    isRubyIcon = true,
                )
                Spacer(modifier = Modifier.height(10.dp))
                WelcomeFeatureCard(
                    icon = Icons.Filled.CalendarMonth,
                    title = "Уютный праздничный темп",
                    subtitle = "Открывай день за днем с 1 по 24 декабря без спешки",
                    isRubyIcon = false,
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Dev Mode Toggle Feature Card
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        palette.surfaceContainerHigh.copy(alpha = 0.85f),
                                        palette.surfaceContainerLow.copy(alpha = 0.92f),
                                    )
                                )
                            )
                            .border(1.dp, palette.secondary.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier =
                                Modifier.size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(listOf(palette.pineRich, palette.pineMid))
                                    )
                                    .border(
                                        1.dp,
                                        palette.secondary.copy(alpha = 0.4f),
                                        RoundedCornerShape(12.dp),
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Режим разработчика",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Разблокировать все 24 дня для ревью",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = devModeEnabled,
                        onCheckedChange = onToggleDevMode,
                        modifier = Modifier.testTag("welcome_dev_mode_switch"),
                        colors =
                            SwitchDefaults.colors(
                                checkedThumbColor = palette.onSecondary,
                                checkedTrackColor = palette.secondary,
                                uncheckedThumbColor = palette.onSurfaceVariant,
                                uncheckedTrackColor = palette.surfaceContainerLowest,
                                uncheckedBorderColor = palette.secondary.copy(alpha = 0.4f),
                            ),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Primary CTA Button
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .height(56.dp)
                            .shadow(16.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        palette.primaryContainer,
                                        palette.primary.copy(alpha = glowAlpha),
                                        palette.rubyVelvet,
                                    )
                                )
                            )
                            .border(2.dp, palette.secondary.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                            .clickable(onClick = onStartMagic)
                            .testTag("start_magic_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "Начать волшебство",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.onPrimary,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Deck,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "1–24 декабря • Сохраняем рождественское тепло",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isRubyIcon: Boolean,
) {
    val palette = LocalAdventPalette.current
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            palette.surfaceContainerHigh.copy(alpha = 0.85f),
                            palette.surfaceContainerLow.copy(alpha = 0.92f),
                        )
                    )
                )
                .border(1.dp, palette.secondary.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier.size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isRubyIcon) {
                            Brush.linearGradient(listOf(palette.primaryContainer, palette.rubyDark))
                        } else {
                            Brush.linearGradient(listOf(palette.pineRich, palette.pineMid))
                        }
                    )
                    .border(
                        1.dp,
                        if (isRubyIcon) palette.primaryBright.copy(alpha = 0.35f)
                        else palette.secondary.copy(alpha = 0.4f),
                        RoundedCornerShape(12.dp),
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.secondary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

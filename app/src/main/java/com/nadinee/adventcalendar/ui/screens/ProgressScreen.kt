package com.nadinee.adventcalendar.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.adventcalendar.ui.components.FestiveAsyncImage
import com.nadinee.adventcalendar.ui.components.FestiveIciclesAndGarlandStrip
import com.nadinee.adventcalendar.ui.components.FestiveTopHeader
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import com.nadinee.adventcalendar.ui.theme.PlayfairDisplayFontFamily
import com.nadinee.adventcalendar.ui.viewmodel.AchievementBadge
import com.nadinee.adventcalendar.ui.viewmodel.AdventDayItem
import com.nadinee.adventcalendar.ui.viewmodel.AdventUiState
import com.nadinee.adventcalendar.ui.viewmodel.BadgeAccent
import com.nadinee.adventcalendar.util.StitchImages
import kotlin.math.hypot

@Composable
fun ProgressScreen(
    state: AdventUiState.Success,
    contentPadding: PaddingValues,
    onNavigateToDayDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    var selectedOrnamentDay by remember { mutableStateOf<Int?>(null) }
    var showEarlierDays by remember { mutableStateOf(false) }

    val countdownText =
        when (state.daysUntilChristmas) {
            0 -> "Йоль и Рождество наступили!"
            1 -> "До Йоля и Рождества 1 день"
            in 2..4 -> "До Йоля и Рождества ${state.daysUntilChristmas} дня"
            else -> "До Йоля и Рождества ${state.daysUntilChristmas} дней"
        }

    val openedDaysDesc =
        remember(state.days) {
            state.days.filter { it.progress.isOpened || it.progress.isCompleted }.sortedByDescending {
                it.content.day
            }
        }
    val primaryHistoryDays = openedDaysDesc.take(4)
    val olderHistoryDays = openedDaysDesc.drop(4)
    val unlockedBadgeCount = state.badges.count { it.isUnlocked }

    Column(modifier = modifier.fillMaxSize()) {
        FestiveTopHeader(
            title = "Nordic Solstice",
            subtitle = countdownText.uppercase(),
        )

        Column(
            modifier =
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = contentPadding.calculateBottomPadding() + 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FestiveIciclesAndGarlandStrip(showIcicles = true, height = 28.dp)

            Column(
                modifier =
                    Modifier.widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Header Intro Banner
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AcUnit,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "НОРДИЧЕСКИЕ ДОСТИЖЕНИЯ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = palette.secondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ваш зимний путь",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = palette.onSurface,
                    )
                    Text(
                        text = "Хроника солнцестояния и адвент-прогресс",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.onSurfaceVariant,
                    )
                }

                // Interactive Nordic Christmas Tree Feature Card
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .shadow(16.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(palette.surfaceContainerHigh, palette.surfaceContainer)
                                )
                            )
                            .border(1.dp, palette.secondary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                            .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier =
                                Modifier.clip(RoundedCornerShape(50))
                                    .background(palette.surfaceContainerLowest.copy(alpha = 0.85f))
                                    .border(
                                        1.dp,
                                        palette.emeraldGlow.copy(alpha = 0.4f),
                                        RoundedCornerShape(50),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Park,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Рождественская ель",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.onSurface,
                            )
                        }

                        Row(
                            modifier =
                                Modifier.clip(RoundedCornerShape(50))
                                    .background(palette.secondaryContainer.copy(alpha = 0.5f))
                                    .border(1.dp, palette.secondary.copy(alpha = 0.6f), RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${state.openedCount} / 24 сияний",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.secondary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    InteractiveNordicTreeStage(
                        openedCount = state.openedCount,
                        selectedDay = selectedOrnamentDay,
                        onSelectDay = { day -> selectedOrnamentDay = day },
                    )

                    // Tap Hint Pill
                    val selectedDayItem =
                        selectedOrnamentDay?.let { d -> state.days.firstOrNull { it.content.day == d } }
                    Row(
                        modifier =
                            Modifier.clip(RoundedCornerShape(50))
                                .background(
                                    if (selectedDayItem != null) palette.surfaceContainerHigh
                                    else palette.surfaceContainerLowest.copy(alpha = 0.9f)
                                )
                                .border(
                                    1.dp,
                                    if (selectedDayItem != null) palette.secondary
                                    else palette.secondary.copy(alpha = 0.4f),
                                    RoundedCornerShape(50),
                                )
                                .clickable(enabled = selectedDayItem != null) {
                                    selectedDayItem?.let { onNavigateToDayDetail(it.content.day) }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("tree_hint_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector =
                                if (selectedDayItem != null) Icons.Filled.Verified else Icons.Filled.TouchApp,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text =
                                if (selectedDayItem != null) {
                                    "День ${selectedDayItem.content.day}: ${selectedDayItem.content.title}"
                                } else {
                                    "Коснитесь кристалла, чтобы вспомнить день"
                                },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selectedDayItem != null) FontWeight.Bold else FontWeight.Medium,
                            color = palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tree Glow Progress Meter
                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceContainerLowest.copy(alpha = 0.75f))
                                .border(1.dp, palette.secondary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Свечение зимней ели",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.onSurfaceVariant,
                            )
                            Text(
                                text = "${state.progressPercent}% зажжено",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.secondary,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(palette.surfaceContainerHigh)
                                    .padding(2.dp)
                        ) {
                            Box(
                                modifier =
                                    Modifier.fillMaxWidth((state.openedCount / 24f).coerceIn(0.03f, 1f))
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(palette.emeraldGlow, palette.secondary, palette.primary)
                                            )
                                        )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "1 дек • Старт",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onSurfaceVariant,
                            )
                            Text(
                                text = "Осталось ${24 - state.openedCount} дней",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.secondary,
                            )
                            Text(
                                text = "24 дек • Йоль",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Summary Statistics Bento Grid (2x2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Сводка приключений",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = palette.onSurface,
                        )
                        val weekNum = ((state.settings.simulatedCurrentDay - 1) / 7) + 1
                        Text(
                            text = "Неделя $weekNum",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.onSecondaryContainer,
                            modifier =
                                Modifier.clip(RoundedCornerShape(50))
                                    .background(palette.secondaryContainer.copy(alpha = 0.55f))
                                    .border(1.dp, palette.secondary.copy(alpha = 0.5f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BentoStatCard(
                            label = "КАЛЕНДАРЬ",
                            value = "${state.openedCount}",
                            valueSuffix = " / 24",
                            caption = "Открыто дней (${state.progressPercent}%)",
                            icon = Icons.Filled.CalendarMonth,
                            accentColor = palette.emeraldGlow,
                            captionColor = palette.secondary,
                            modifier = Modifier.weight(1f),
                        )
                        BentoStatCard(
                            label = "ЧЕЛЛЕНДЖИ",
                            value = "${state.completedCount}",
                            valueSuffix = " из ${state.openedCount.coerceAtLeast(1)}",
                            caption = "Выполнено заданий",
                            icon = Icons.Filled.Celebration,
                            accentColor = palette.secondary,
                            captionColor = palette.emeraldGlow,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BentoStatCard(
                            label = "ВИКТОРИНЫ",
                            value = "${state.quizAccuracyPercent}%",
                            valueSuffix = "",
                            caption = "Решено безупречно",
                            icon = Icons.Filled.Lightbulb,
                            accentColor = palette.primary,
                            captionColor = palette.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        BentoStatCard(
                            label = "СЕРИЯ",
                            value = "${state.visitStreakDays} дней",
                            valueSuffix = "",
                            caption = "Непрерывный стрик",
                            icon = Icons.Filled.LocalFireDepartment,
                            accentColor = palette.secondary,
                            captionColor = palette.onSecondaryContainer,
                            highlightBorder = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Ambient Nordic Solstice Night Scene Card
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .height(142.dp)
                            .shadow(14.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, palette.secondary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                ) {
                    FestiveAsyncImage(
                        imageUrl = StitchImages.PROGRESS_NORDIC_WINDOW_URL,
                        contentDescription = "Магия морозного вечера",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier =
                            Modifier.fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            palette.background.copy(alpha = 0.3f),
                                            palette.background.copy(alpha = 0.9f),
                                        )
                                    )
                                )
                    )
                    Row(
                        modifier =
                            Modifier.align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Nightlight,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "СЕВЕРНЫЙ УЮТ",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = palette.secondary,
                                )
                            }
                            Text(
                                text = "Магия морозного вечера",
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = palette.onSurface,
                            )
                        }

                        Box(
                            modifier =
                                Modifier.size(40.dp)
                                    .clip(CircleShape)
                                    .background(palette.secondary.copy(alpha = 0.2f))
                                    .border(1.dp, palette.secondary.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // Achievements Badges Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Знаки отличия",
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = palette.onSurface,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier =
                                    Modifier.size(22.dp)
                                        .clip(CircleShape)
                                        .background(palette.primary.copy(alpha = 0.25f))
                                        .border(1.dp, palette.primary.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$unlockedBadgeCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.onPrimaryContainer,
                                )
                            }
                        }

                        Text(
                            text = "Всего ${state.badges.size} наград",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onSecondaryContainer.copy(alpha = 0.85f),
                        )
                    }

                    state.badges.chunked(2).forEach { rowBadges ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowBadges.forEach { badge ->
                                AchievementBadgeCard(badge = badge, modifier = Modifier.weight(1f))
                            }
                            if (rowBadges.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Timeline of Completed / Opened Days
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Пройденные дни",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = palette.onSurface,
                        )
                        Text(
                            text = "Хроника путешествия",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onSurfaceVariant,
                        )
                    }

                    if (openedDaysDesc.isEmpty()) {
                        Box(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.surfaceContainerLow)
                                    .border(1.dp, palette.outlineVariant, RoundedCornerShape(14.dp))
                                    .padding(16.dp)
                        ) {
                            Text(
                                text = "Откройте первое окно на фасаде домика, чтобы начать хронику Адвента!",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onSurfaceVariant,
                            )
                        }
                    } else {
                        primaryHistoryDays.forEachIndexed { idx, item ->
                            TimelineDayRow(
                                item = item,
                                isFeaturedToday = idx == 0,
                                onClick = { onNavigateToDayDetail(item.content.day) },
                            )
                        }

                        if (olderHistoryDays.isNotEmpty()) {
                            AnimatedVisibility(visible = showEarlierDays) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    olderHistoryDays.forEach { item ->
                                        TimelineDayRow(
                                            item = item,
                                            isFeaturedToday = false,
                                            onClick = { onNavigateToDayDetail(item.content.day) },
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.surfaceContainerHigh.copy(alpha = 0.85f))
                                        .border(1.dp, palette.secondary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                        .clickable { showEarlierDays = !showEarlierDays }
                                        .padding(vertical = 11.dp)
                                        .testTag("toggle_history_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text =
                                        if (showEarlierDays) "Свернуть историю"
                                        else "Показать ещё (1–${olderHistoryDays.first().content.day} декабря)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.onSurface,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector =
                                        if (showEarlierDays) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                // Motivational Warm Cheer Banner
                val nextDay = (state.settings.simulatedCurrentDay + 1).coerceAtMost(24)
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.surfaceContainerHigh, palette.surfaceContainer)
                                )
                            )
                            .border(1.5.dp, palette.secondary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier.size(46.dp)
                                .clip(CircleShape)
                                .background(palette.secondary.copy(alpha = 0.2f))
                                .border(1.5.dp, palette.secondary.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Whatshot,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Прекрасный темп",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text =
                                if (state.openedCount >= 24) {
                                    "Все 24 двери сияют! Счастливого Рождества и светлого праздника."
                                } else {
                                    "Откройте ${state.settings.simulatedCurrentDay}-ю дверь (и готовьтесь к $nextDay-му сюрпризу в 09:00)."
                                },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveNordicTreeStage(
    openedCount: Int,
    selectedDay: Int?,
    onSelectDay: (Int) -> Unit,
) {
    val palette = LocalAdventPalette.current
    val pulseTransition = rememberInfiniteTransition(label = "tree_twinkle")
    val starGlow by
    pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "star_glow",
    )

    // Normalized (x, y) coordinates on a 240x270 virtual canvas for ornaments 1..8+
    val ornamentSpots = remember {
        listOf(
            1 to Offset(0.50f, 0.22f),
            2 to Offset(0.42f, 0.36f),
            3 to Offset(0.58f, 0.39f),
            4 to Offset(0.35f, 0.54f),
            5 to Offset(0.51f, 0.56f),
            6 to Offset(0.66f, 0.56f),
            7 to Offset(0.28f, 0.77f),
            8 to Offset(0.72f, 0.78f),
            9 to Offset(0.43f, 0.74f),
            10 to Offset(0.58f, 0.74f),
            11 to Offset(0.48f, 0.45f),
            12 to Offset(0.38f, 0.65f),
        )
    }

    val ornamentColors = remember(palette) {
        listOf(
            palette.secondary,
            palette.garlandRuby,
            palette.garlandBlue,
            Color(0xFFFB923C),
            Color(0xFFE879F9),
            palette.emeraldGlow,
            palette.garlandRuby,
            palette.secondary,
        )
    }

    Box(
        modifier =
            Modifier.fillMaxWidth()
                .height(260.dp)
                .pointerInput(openedCount) {
                    detectTapGestures { offset ->
                        val hit =
                            ornamentSpots.take(openedCount.coerceAtLeast(1).coerceAtMost(ornamentSpots.size)).minByOrNull { (_, norm) ->
                                val cx = norm.x * size.width
                                val cy = norm.y * size.height
                                hypot(offset.x - cx, offset.y - cy)
                            }
                        if (hit != null) {
                            val cx = hit.second.x * size.width
                            val cy = hit.second.y * size.height
                            if (hypot(offset.x - cx, offset.y - cy) <= 44.dp.toPx()) {
                                onSelectDay(hit.first)
                            }
                        }
                    }
                }
                .testTag("interactive_christmas_tree")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Ambient backlight
            drawCircle(
                brush =
                    Brush.radialGradient(
                        listOf(palette.emeraldGlow.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(cx, h * 0.54f),
                        radius = h * 0.45f,
                    ),
                radius = h * 0.45f,
                center = Offset(cx, h * 0.54f),
            )

            // Snow ground base
            drawOval(
                color = palette.pineDark.copy(alpha = 0.85f),
                topLeft = Offset(cx - 75.dp.toPx(), h * 0.92f),
                size = androidx.compose.ui.geometry.Size(150.dp.toPx(), 16.dp.toPx()),
            )

            // Walnut trunk
            drawRect(
                color = Color(0xFF4A250B),
                topLeft = Offset(cx - 12.dp.toPx(), h * 0.83f),
                size = androidx.compose.ui.geometry.Size(24.dp.toPx(), h * 0.11f),
            )

            // 4 Pine Tiers
            val tiers =
                listOf(
                    Triple(0.56f, 0.85f, 0.36f),
                    Triple(0.39f, 0.65f, 0.29f),
                    Triple(0.24f, 0.45f, 0.21f),
                    Triple(0.11f, 0.28f, 0.13f),
                )
            tiers.forEachIndexed { idx, (topY, bottomY, halfW) ->
                val path =
                    Path().apply {
                        moveTo(cx, h * topY)
                        lineTo(cx + w * halfW, h * bottomY)
                        quadraticTo(cx, h * (bottomY + 0.03f), cx - w * halfW, h * bottomY)
                        close()
                    }
                drawPath(
                    path = path,
                    brush =
                        Brush.verticalGradient(
                            listOf(
                                if (idx % 2 == 0) palette.pineBorder else palette.pineRich,
                                palette.pineDark,
                            )
                        ),
                )
                // Snow frost rim
                val snowRim =
                    Path().apply {
                        moveTo(cx - w * halfW, h * bottomY)
                        quadraticTo(cx, h * (bottomY - 0.025f), cx + w * halfW, h * bottomY)
                    }
                drawPath(
                    path = snowRim,
                    color = Color(0xFFFEF3C7).copy(alpha = 0.45f),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Golden garland swags
            listOf(0.26f to 0.09f, 0.43f to 0.16f, 0.63f to 0.24f).forEach { (yFrac, halfSpan) ->
                val swag =
                    Path().apply {
                        moveTo(cx - w * halfSpan, h * yFrac)
                        quadraticTo(cx, h * (yFrac + 0.08f), cx + w * halfSpan, h * yFrac)
                    }
                drawPath(
                    path = swag,
                    color = palette.secondary.copy(alpha = 0.9f),
                    style =
                        Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 12f)),
                        ),
                )
            }

            // Topper Star
            drawCircle(
                brush =
                    Brush.radialGradient(
                        listOf(palette.secondary.copy(alpha = starGlow * 0.7f), Color.Transparent),
                        center = Offset(cx, h * 0.09f),
                        radius = 22.dp.toPx(),
                    ),
                radius = 22.dp.toPx(),
                center = Offset(cx, h * 0.09f),
            )
            drawCircle(color = palette.secondaryBright, radius = 8.dp.toPx(), center = Offset(cx, h * 0.09f))
            drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(cx, h * 0.09f))

            // Ornaments
            ornamentSpots.forEachIndexed { index, (day, norm) ->
                val pos = Offset(norm.x * w, norm.y * h)
                val isLit = day <= openedCount
                val isSelected = day == selectedDay
                val orbColor = ornamentColors[index % ornamentColors.size]

                if (isLit) {
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                listOf(orbColor.copy(alpha = if (isSelected) 0.95f else 0.55f), Color.Transparent),
                                center = pos,
                                radius = if (isSelected) 22.dp.toPx() else 15.dp.toPx(),
                            ),
                        radius = if (isSelected) 22.dp.toPx() else 15.dp.toPx(),
                        center = pos,
                    )
                    drawCircle(
                        color = orbColor,
                        radius = if (isSelected) 9.dp.toPx() else 7.5.dp.toPx(),
                        center = pos,
                    )
                    if (isSelected) {
                        drawCircle(
                            color = Color.White,
                            radius = 10.dp.toPx(),
                            center = pos,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 2.2.dp.toPx(),
                        center = Offset(pos.x - 2.2.dp.toPx(), pos.y - 2.2.dp.toPx()),
                    )
                } else {
                    drawCircle(
                        color = palette.pineDark,
                        radius = 5.5.dp.toPx(),
                        center = pos,
                    )
                    drawCircle(
                        color = palette.secondary.copy(alpha = 0.35f),
                        radius = 5.5.dp.toPx(),
                        center = pos,
                        style =
                            Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoStatCard(
    label: String,
    value: String,
    valueSuffix: String,
    caption: String,
    icon: ImageVector,
    accentColor: Color,
    captionColor: Color,
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false,
) {
    val palette = LocalAdventPalette.current
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(16.dp))
                .background(palette.surfaceContainerLow.copy(alpha = 0.92f))
                .border(
                    1.dp,
                    if (highlightBorder) palette.secondary.copy(alpha = 0.45f)
                    else palette.emeraldGlow.copy(alpha = 0.25f),
                    RoundedCornerShape(16.dp),
                )
                .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (highlightBorder) palette.secondary else palette.onSurfaceVariant,
            )
            Box(
                modifier =
                    Modifier.size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.2f))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = if (highlightBorder) palette.secondary else palette.onSurface,
            )
            if (valueSuffix.isNotEmpty()) {
                Text(
                    text = valueSuffix,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = captionColor,
        )
    }
}

@Composable
private fun AchievementBadgeCard(
    badge: AchievementBadge,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    val badgeIcon =
        when (badge.id) {
            "first_star", "star_collector" -> Icons.Filled.Star
            "warm_heart", "cozy_week" -> Icons.Filled.Favorite
            "santa_scholar" -> Icons.Filled.Psychology
            "solstice_magic" -> Icons.Filled.Park
            else -> if (badge.isUnlocked) Icons.Filled.Verified else Icons.Filled.Lock
        }
    val iconGrad =
        when (badge.accent) {
            BadgeAccent.GOLD -> listOf(palette.secondaryBright, palette.secondaryContainer)
            BadgeAccent.RUBY -> listOf(palette.primary, palette.rubyDark)
            BadgeAccent.EMERALD -> listOf(palette.emeraldGlow, palette.pineBorder)
            BadgeAccent.SKY -> listOf(Color(0xFF38BDF8), Color(0xFF0369A1))
        }

    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (badge.isUnlocked) palette.surfaceContainerHigh.copy(alpha = 0.92f)
                    else palette.surfaceContainer.copy(alpha = 0.55f)
                )
                .border(
                    if (badge.isUnlocked) 1.5.dp else 1.dp,
                    if (badge.isUnlocked) palette.secondary.copy(alpha = 0.55f)
                    else palette.outlineVariant.copy(alpha = 0.5f),
                    RoundedCornerShape(16.dp),
                )
                .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier =
                    Modifier.size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (badge.isUnlocked) Brush.linearGradient(iconGrad)
                            else Brush.linearGradient(
                                listOf(palette.surfaceContainerHigh, palette.surfaceContainer)
                            )
                        )
                        .border(
                            1.dp,
                            if (badge.isUnlocked) palette.secondary.copy(alpha = 0.6f)
                            else palette.outlineVariant,
                            RoundedCornerShape(12.dp),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (badge.isUnlocked) badgeIcon else Icons.Filled.Lock,
                    contentDescription = badge.title,
                    tint = if (badge.isUnlocked) Color.White else palette.outline,
                    modifier = Modifier.size(21.dp),
                )
            }

            Text(
                text = if (badge.isUnlocked) "✓ Открыто" else "Закрыто",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (badge.isUnlocked) palette.onPrimaryContainer else palette.onSurfaceVariant,
                modifier =
                    Modifier.clip(RoundedCornerShape(50))
                        .background(
                            if (badge.isUnlocked) palette.primary.copy(alpha = 0.22f)
                            else palette.surfaceContainerHighest
                        )
                        .border(
                            1.dp,
                            if (badge.isUnlocked) palette.primary.copy(alpha = 0.45f)
                            else Color.Transparent,
                            RoundedCornerShape(50),
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = badge.title,
            style = MaterialTheme.typography.titleSmall,
            color = if (badge.isUnlocked) palette.onSurface else palette.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = badge.description,
            style = MaterialTheme.typography.bodySmall,
            color = if (badge.isUnlocked) palette.onSurfaceVariant else palette.outline,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TimelineDayRow(
    item: AdventDayItem,
    isFeaturedToday: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAdventPalette.current
    val day = item.content.day

    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isFeaturedToday) {
                        Brush.horizontalGradient(
                            listOf(palette.surfaceContainerHigh, palette.surfaceContainer, palette.surfaceContainerHigh)
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(palette.surfaceContainerLow, palette.surfaceContainerLow)
                        )
                    }
                )
                .border(
                    if (isFeaturedToday) 1.5.dp else 1.dp,
                    if (isFeaturedToday) palette.secondary.copy(alpha = 0.6f)
                    else palette.emeraldGlow.copy(alpha = 0.25f),
                    RoundedCornerShape(16.dp),
                )
                .clickable(onClick = onClick)
                .padding(14.dp)
                .testTag("timeline_day_$day"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Column(
                modifier =
                    Modifier.size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isFeaturedToday) {
                                Brush.linearGradient(listOf(palette.primary, palette.rubyDark))
                            } else {
                                Brush.linearGradient(
                                    listOf(palette.surfaceContainerHighest, palette.surfaceContainerHigh)
                                )
                            }
                        )
                        .border(
                            1.5.dp,
                            if (isFeaturedToday) palette.secondary else palette.emeraldGlow.copy(alpha = 0.35f),
                            RoundedCornerShape(12.dp),
                        ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "ДЕК",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isFeaturedToday) palette.onSecondaryContainer else palette.emeraldGlow,
                )
                Text(
                    text = "$day",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = palette.onSurface,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.content.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.content.imageTag,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            modifier =
                Modifier.clip(RoundedCornerShape(50))
                    .background(
                        if (isFeaturedToday) palette.secondaryContainer.copy(alpha = 0.7f)
                        else palette.pineDark.copy(alpha = 0.85f)
                    )
                    .border(
                        1.dp,
                        if (isFeaturedToday) palette.secondary else palette.emeraldGlow.copy(alpha = 0.4f),
                        RoundedCornerShape(50),
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector =
                    if (isFeaturedToday) Icons.Filled.LocalCafe
                    else if (item.progress.isCompleted) Icons.Filled.CheckCircle
                    else Icons.Filled.Check,
                contentDescription = null,
                tint = palette.secondary,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text =
                    if (isFeaturedToday) "Сегодня"
                    else if (item.progress.isCompleted) "Готово"
                    else "Открыто",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isFeaturedToday) palette.onSecondaryContainer else palette.tertiary,
            )
        }
    }
}

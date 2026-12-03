package com.nadinee.adventcalendar.ui.screens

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Window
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nadinee.adventcalendar.data.WindowBadgeType
import com.nadinee.adventcalendar.ui.components.FestiveAsyncImage
import com.nadinee.adventcalendar.ui.components.FestiveIciclesAndGarlandStrip
import com.nadinee.adventcalendar.ui.components.FestiveTopHeader
import com.nadinee.adventcalendar.ui.theme.CinzelFontFamily
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import com.nadinee.adventcalendar.ui.theme.PlayfairDisplayFontFamily
import com.nadinee.adventcalendar.ui.viewmodel.AdventDayItem
import com.nadinee.adventcalendar.ui.viewmodel.AdventUiState
import com.nadinee.adventcalendar.ui.viewmodel.DoorStatus
import java.time.LocalDate
import com.nadinee.adventcalendar.ui.components.WindowFairyLights
import com.nadinee.adventcalendar.ui.components.TodayWindowMagic

@Composable
fun CalendarFacadeScreen(
    state: AdventUiState.Success,
    contentPadding: PaddingValues,
    onToggleDevMode: () -> Unit,
    onOpenDay: (Int) -> Unit,
    onCompleteDay: (Int) -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToProgress: () -> Unit,
    onLockedDayTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    var modalDay by remember { mutableStateOf<Int?>(null) }
    val dayMap = remember(state.days) { state.days.associateBy { it.content.day } }
    val currentDay = state.currentDay

    val countdownText =
        when (state.daysUntilChristmas) {
            0 -> "Сегодня Сочельник!"
            1 -> "1 день до Сочельника"
            in 2..4 -> "${state.daysUntilChristmas} дня до Сочельника"
            else -> "${state.daysUntilChristmas} дней до Сочельника"
        }

    val handleDoorClick: (AdventDayItem) -> Unit = { item ->
        when (item.status) {
            DoorStatus.LOCKED -> onLockedDayTap(item.content.day)
            DoorStatus.AVAILABLE -> {
                onOpenDay(item.content.day)
                modalDay = item.content.day
            }
            DoorStatus.OPENED, DoorStatus.COMPLETED -> {
                onNavigateToDetail(item.content.day)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        FestiveTopHeader(
            title = "ADVENT CALENDAR",
            subtitle = countdownText,
            devModeEnabled = state.settings.devModeEnabled,
            showDevModePill = true,
            onDevModeClick = onToggleDevMode,
            onProfileClick = onNavigateToProgress,
        )

        Column(
            modifier =
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = contentPadding.calculateBottomPadding() + 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Roof Eaves, Cornice & Sparkling Icicles + Lush Pine Garland
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(10.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.pineMid, palette.rubyDark, palette.pineMid)
                            )
                        )
            )
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.secondary.copy(alpha = 0.4f)))
            FestiveIciclesAndGarlandStrip(showIcicles = true, height = 34.dp)

            Column(
                modifier =
                    Modifier.widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
            ) {
                // Cottage Facade Title & Progress Counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Nordic Cottage",
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = palette.onSurface,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ПРАЗДНИК",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryBright,
                                modifier =
                                    Modifier.clip(RoundedCornerShape(50))
                                        .background(palette.rubyVelvet.copy(alpha = 0.85f))
                                        .border(
                                            1.dp,
                                            palette.primaryBright.copy(alpha = 0.4f),
                                            RoundedCornerShape(50),
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = "Фасад рождественских историй",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurfaceVariant,
                        )
                    }

                    Row(
                        modifier =
                            Modifier.clip(RoundedCornerShape(50))
                                .background(palette.pineRich)
                                .border(1.dp, palette.secondary.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${state.openedCount}",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = palette.secondaryBright,
                        )
                        Text(
                            text = " / 24 открыто",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Holiday Progress Bar Card
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceContainer.copy(alpha = 0.95f))
                            .border(1.dp, palette.secondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier =
                                    Modifier.size(6.dp).clip(CircleShape).background(palette.rubyVelvet)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ПРОГРЕСС СОЧЕЛЬНИКА",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.onSurfaceVariant,
                                letterSpacing = 0.6.sp,
                            )
                        }
                        Text(
                            text = "${state.progressPercent}% готово",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.secondary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier =
                            Modifier.fillMaxWidth()
                                .height(9.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.backgroundDeep)
                                .border(1.dp, palette.outlineVariant, RoundedCornerShape(50))
                                .padding(1.5.dp)
                    ) {
                        val fraction = (state.openedCount / 24f).coerceIn(0.03f, 1f)
                        Box(
                            modifier =
                                Modifier.fillMaxWidth(fraction)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(palette.rubyVelvet, palette.secondaryContainer, palette.secondary)
                                        )
                                    )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 4-Column Window Legend Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LegendChip(
                        label = "Доступно",
                        borderColor = palette.secondary.copy(alpha = 0.6f),
                        textColor = palette.secondary,
                        modifier = Modifier.weight(1f),
                        icon = {
                            Box(
                                modifier =
                                    Modifier.size(14.dp)
                                        .clip(CircleShape)
                                        .background(palette.secondary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier =
                                        Modifier.size(6.dp).clip(CircleShape).background(palette.secondary)
                                )
                            }
                        },
                    )
                    LegendChip(
                        label = "Венок",
                        borderColor = palette.pineBorder,
                        textColor = palette.tertiary,
                        modifier = Modifier.weight(1f),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                        },
                    )
                    LegendChip(
                        label = "Открыто",
                        borderColor = palette.rubyVelvet.copy(alpha = 0.7f),
                        textColor = palette.primaryBright,
                        modifier = Modifier.weight(1f),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Window,
                                contentDescription = null,
                                tint = palette.primaryBright,
                                modifier = Modifier.size(14.dp),
                            )
                        },
                    )
                    LegendChip(
                        label = "Закрыто",
                        borderColor = palette.outlineVariant.copy(alpha = 0.6f),
                        textColor = palette.outline,
                        modifier = Modifier.weight(1f),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = palette.outline,
                                modifier = Modifier.size(13.dp),
                            )
                        },
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ============================================================
                // ARCHITECTURAL COTTAGE FACADE (LEVELS 5 -> 1)
                // ============================================================
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .shadow(18.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(palette.pineMid, palette.background, palette.backgroundDeep)
                                )
                            )
                            .border(2.dp, palette.outlineVariant, RoundedCornerShape(20.dp))
                ) {
                    // Wood plank lines & cascading fairy lights background
                    FacadePlanksAndFairyLightsCanvas(modifier = Modifier.matchParentSize())

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // LEVEL 5: ATTIC CROWN (Day 24 Grand Arched Dormer)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier =
                                        Modifier.width(42.dp)
                                            .height(1.dp)
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color.Transparent, palette.secondary)
                                                )
                                            )
                                )
                                Text(
                                    text = "МАНСАРДА СОЧЕЛЬНИКА",
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.2.sp,
                                    color = palette.secondary,
                                )
                                Box(
                                    modifier =
                                        Modifier.width(42.dp)
                                            .height(1.dp)
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(palette.secondary, Color.Transparent)
                                                )
                                            )
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            dayMap[24]?.let { day24 ->
                                ArchedDay24Window(
                                    item = day24,
                                    onClick = { handleDoorClick(day24) },
                                )
                            }
                        }

                        // LEVEL 4: UPPER STORY (Days 19, 20, 21, 22)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            dayMap[19]?.let { item ->
                                FacadeWindowTile(
                                    item = item,
                                    height = 82.dp,
                                    onClick = { handleDoorClick(item) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            dayMap[20]?.let { item ->
                                FacadeWindowTile(
                                    item = item,
                                    height = 96.dp,
                                    isArchedTop = true,
                                    onClick = { handleDoorClick(item) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            dayMap[21]?.let { item ->
                                FacadeWindowTile(
                                    item = item,
                                    height = 96.dp,
                                    isArchedTop = true,
                                    onClick = { handleDoorClick(item) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            dayMap[22]?.let { item ->
                                FacadeWindowTile(
                                    item = item,
                                    height = 82.dp,
                                    onClick = { handleDoorClick(item) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        // DAY 23: Wide Transom Strip Window
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            dayMap[23]?.let { item ->
                                TransomStripWindow(
                                    item = item,
                                    onClick = { handleDoorClick(item) },
                                    modifier = Modifier.fillMaxWidth(0.76f),
                                )
                            }
                        }

                        // LEVEL 3: 2ND FLOOR BEDROOMS (Days 9 - 12)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(9, 10, 11, 12).forEach { d ->
                                dayMap[d]?.let { item ->
                                    FacadeWindowTile(
                                        item = item,
                                        height = 80.dp,
                                        onClick = { handleDoorClick(item) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        // Inter-floor Decorative Festive Cornice
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier =
                                    Modifier.weight(1f).height(1.dp).background(palette.outlineVariant)
                            )
                            Box(
                                modifier =
                                    Modifier.padding(horizontal = 6.dp)
                                        .size(9.dp)
                                        .rotate(45f)
                                        .background(palette.rubyVelvet)
                                        .border(1.dp, palette.secondary)
                            )
                            Box(
                                modifier =
                                    Modifier.weight(1f).height(1.dp).background(palette.outlineVariant)
                            )
                        }

                        // LEVEL 2: LOWER MEZZANINE (Days 13 - 17)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            dayMap[13]?.let { item ->
                                FacadeWindowTile(
                                    item = item,
                                    height = 80.dp,
                                    onClick = { handleDoorClick(item) },
                                    modifier = Modifier.weight(2f),
                                )
                            }
                            listOf(14, 15, 16, 17).forEach { d ->
                                dayMap[d]?.let { item ->
                                    FacadeWindowTile(
                                        item = item,
                                        height = 80.dp,
                                        compact = true,
                                        onClick = { handleDoorClick(item) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        // DAY 18: Wide Bay Dormer aligned right
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            dayMap[18]?.let { item ->
                                TransomStripWindow(
                                    item = item,
                                    onClick = { handleDoorClick(item) },
                                    modifier = Modifier.fillMaxWidth(0.52f),
                                )
                            }
                        }

                        // LEVEL 1: GROUND FLOOR PARLOR (Days 1 - 8)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "НИЖНИЙ ЯРУС • ГОСТИНАЯ ДЕРЕВУШКИ",
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                color = palette.secondary,
                            )
                        }

                        // Days 1 - 4
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(1, 2, 3, 4).forEach { d ->
                                dayMap[d]?.let { item ->
                                    FacadeWindowTile(
                                        item = item,
                                        height = 94.dp,
                                        onClick = { handleDoorClick(item) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        // Days 5 - 8
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(5, 6, 7, 8).forEach { d ->
                                dayMap[d]?.let { item ->
                                    FacadeWindowTile(
                                        item = item,
                                        height = 82.dp,
                                        onClick = { handleDoorClick(item) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        // Hero Showcase Window (Current Day)
                        val heroDay = if (state.settings.devModeEnabled) {
                            24
                        } else {
                            if (LocalDate.now().monthValue == 12) {
                                LocalDate.now().dayOfMonth.coerceIn(1, 24)
                            } else {
                                1
                            }
                        }

                        dayMap[heroDay]?.let { heroItem ->
                            HeroShowcaseWindow(
                                item = heroItem,
                                onClick = { handleDoorClick(heroItem) },
                            )
                        }
                    }
                }
            }
        }
    }

    // Reveal Modal Dialog
    val activeModalItem = modalDay?.let { dayMap[it] }
    if (activeModalItem != null) {
        RevealDayModal(
            item = activeModalItem,
            onDismiss = { modalDay = null },
            onCompleteTask = {
                onCompleteDay(activeModalItem.content.day)
                modalDay = null
            },
            onOpenDetails = {
                val d = activeModalItem.content.day
                modalDay = null
                onNavigateToDetail(d)
            },
        )
    }
}

@Composable
private fun LegendChip(
    label: String,
    borderColor: Color,
    textColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(10.dp))
                .background(palette.surfaceContainerLow.copy(alpha = 0.9f))
                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FacadePlanksAndFairyLightsCanvas(modifier: Modifier = Modifier) {
    val palette = LocalAdventPalette.current
    Canvas(modifier = modifier) {
        val step = 28.dp.toPx()
        var y = step
        while (y < size.height) {
            drawLine(
                color = palette.secondary.copy(alpha = 0.05f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
            )
            y += step
        }
        // Side garlands
        val leftWire =
            Path().apply {
                moveTo(10.dp.toPx(), 24.dp.toPx())
                cubicTo(
                    2.dp.toPx(),
                    size.height * 0.25f,
                    18.dp.toPx(),
                    size.height * 0.5f,
                    8.dp.toPx(),
                    size.height * 0.78f,
                )
            }
        val rightWire =
            Path().apply {
                moveTo(size.width - 10.dp.toPx(), 24.dp.toPx())
                cubicTo(
                    size.width - 2.dp.toPx(),
                    size.height * 0.25f,
                    size.width - 18.dp.toPx(),
                    size.height * 0.5f,
                    size.width - 8.dp.toPx(),
                    size.height * 0.78f,
                )
            }
        drawPath(
            leftWire,
            color = palette.secondary.copy(alpha = 0.28f),
            style = Stroke(width = 1.2.dp.toPx()),
        )
        drawPath(
            rightWire,
            color = palette.secondary.copy(alpha = 0.28f),
            style = Stroke(width = 1.2.dp.toPx()),
        )
        val bulbColors =
            listOf(palette.garlandGold, palette.garlandRuby, palette.garlandEmerald, palette.garlandGold)
        for (i in 0..5) {
            val frac = 0.12f + i * 0.15f
            val c = bulbColors[i % bulbColors.size]
            drawCircle(color = c.copy(alpha = 0.85f), radius = 2.6.dp.toPx(), center = Offset(9.dp.toPx(), size.height * frac))
            drawCircle(color = c.copy(alpha = 0.85f), radius = 2.6.dp.toPx(), center = Offset(size.width - 9.dp.toPx(), size.height * frac))
        }
    }
}

@Composable
private fun ArchedDay24Window(
    item: AdventDayItem,
    onClick: () -> Unit,
) {
    val palette = LocalAdventPalette.current
    val shape = RoundedCornerShape(topStart = 96.dp, topEnd = 96.dp, bottomStart = 10.dp, bottomEnd = 10.dp)
    val isLit = item.status == DoorStatus.AVAILABLE || item.status == DoorStatus.OPENED
    val isDone = item.status == DoorStatus.COMPLETED

    Box(
        modifier =
            Modifier.width(196.dp)
                .height(142.dp)
                .shadow(12.dp, shape)
                .clip(shape)
                .background(
                    when {
                        isLit -> Brush.radialGradient(listOf(palette.candleCenter, palette.secondary, palette.candleEdge))
                        isDone -> Brush.verticalGradient(listOf(palette.pineRich, palette.pineDark))
                        else -> Brush.verticalGradient(listOf(palette.pineMid, palette.pineDark))
                    }
                )
                .border(2.dp, palette.secondary.copy(alpha = 0.7f), shape)
                .clickable(onClick = onClick)
                .testTag("door_card_24")
    ) {
        // Snow cap at crown & mullions
        Canvas(modifier = Modifier.fillMaxSize()) {
            val mullionColor =
                if (isLit) palette.candleEdge.copy(alpha = 0.45f) else palette.secondary.copy(alpha = 0.35f)
            drawLine(
                color = mullionColor,
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width / 2f, size.height),
                strokeWidth = 1.5.dp.toPx(),
            )
            drawLine(
                color = mullionColor,
                start = Offset(0f, size.height * 0.55f),
                end = Offset(size.width, size.height * 0.55f),
                strokeWidth = 1.5.dp.toPx(),
            )
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "24",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = if (isLit) palette.onSecondary else palette.secondary,
                )
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = if (isLit) palette.rubyVelvet else palette.secondary,
                    modifier = Modifier.size(16.dp),
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector =
                        when (item.status) {
                            DoorStatus.COMPLETED -> Icons.Filled.Check
                            DoorStatus.LOCKED -> Icons.Filled.Lock
                            else -> Icons.Filled.Star
                        },
                    contentDescription = "День 24",
                    tint = if (isLit) palette.onSecondary else palette.secondary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "РОЖДЕСТВО",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = if (isLit) palette.onSecondary else palette.secondary,
                )
            }

            Text(
                text = "24 дек",
                style = MaterialTheme.typography.labelSmall,
                color = if (isLit) palette.onSecondary.copy(alpha = 0.8f) else palette.onSurfaceVariant,
            )
        }

        // Wooden sill
        Box(
            modifier =
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(palette.pineRich)
                    .border(1.dp, palette.secondary.copy(alpha = 0.5f))
        )
    }
}

@Composable
private fun FacadeWindowTile(
    item: AdventDayItem,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isArchedTop: Boolean = false,
    compact: Boolean = false,
) {
    val palette = LocalAdventPalette.current
    val shape =
        if (isArchedTop) {
            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
        } else {
            RoundedCornerShape(8.dp)
        }
    val day = item.content.day
    val isLit = item.status == DoorStatus.OPENED || item.status == DoorStatus.AVAILABLE
    val isDone = item.status == DoorStatus.COMPLETED
    val isLocked = item.status == DoorStatus.LOCKED

    val bgBrush =
        when {
            isDone -> Brush.verticalGradient(listOf(palette.pineRich, palette.pineDark))
            item.status == DoorStatus.AVAILABLE ->
                Brush.radialGradient(listOf(palette.candleCenter, palette.secondary, palette.candleEdge))
            item.status == DoorStatus.OPENED ->
                Brush.verticalGradient(listOf(Color(0xFF2A1705), palette.pineMid))
            else -> Brush.verticalGradient(listOf(palette.pineMid, palette.pineDark))
        }

    val borderColor =
        when {
            isDone -> palette.pineBorder
            isLit -> palette.secondary.copy(alpha = 0.8f)
            else -> palette.outlineVariant
        }

    Box(
        modifier =
            modifier
                .height(height)
                .clip(shape)
                .background(bgBrush)
                .border(if (isLit || isDone) 1.5.dp else 1.dp, borderColor, shape)
                .clickable(onClick = onClick)
                .testTag("door_card_$day")
    ) {
        // Snow cap along top edge + Mullions
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                color = Color.White.copy(alpha = 0.78f),
                start = Offset(0f, 1.5.dp.toPx()),
                end = Offset(size.width, 1.5.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
            )
            val mullionColor =
                if (item.status == DoorStatus.AVAILABLE) palette.candleEdge.copy(alpha = 0.35f)
                else palette.secondary.copy(alpha = 0.28f)
            drawLine(
                color = mullionColor,
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width / 2f, size.height),
                strokeWidth = 1.dp.toPx(),
            )
            if (!compact) {
                drawLine(
                    color = mullionColor,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            if (isLit || isDone) {
                drawRect(
                    color = palette.pineBorder,
                    style =
                        Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                        ),
                )
            }
        }

        val primaryTextColor =
            if (item.status == DoorStatus.AVAILABLE) palette.onSecondary else palette.secondary
        if (isDone) {
            WindowFairyLights(
                modifier = Modifier.fillMaxSize()
            )
        }
        val secondaryTextColor =
            if (item.status == DoorStatus.AVAILABLE) palette.onSecondary.copy(alpha = 0.8f)
            else palette.onSurfaceVariant

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = if (compact) 4.dp else 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$day",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.sp else 12.sp,
                    color = if (isLocked) palette.onSurfaceVariant else primaryTextColor,
                )
                if (isDone) {
                    Box(
                        modifier =
                            Modifier.size(9.dp)
                                .clip(CircleShape)
                                .background(palette.rubyVelvet)
                                .border(1.dp, palette.secondary, CircleShape)
                    )
                }
            }

            when {
                isDone -> {
                    Box(
                        modifier =
                            Modifier.size(if (compact) 22.dp else 28.dp)
                                .clip(CircleShape)
                                .background(palette.pineRich)
                                .border(1.5.dp, palette.secondary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Выполнено",
                            tint = palette.secondary,
                            modifier = Modifier.size(if (compact) 12.dp else 15.dp),
                        )
                    }
                }
                isLit -> {
                    Box(
                        modifier =
                            Modifier.size(if (compact) 22.dp else 28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (item.status == DoorStatus.AVAILABLE) palette.rubyVelvet.copy(alpha = 0.15f)
                                    else palette.secondary.copy(alpha = 0.2f)
                                )
                                .border(1.dp, palette.secondary.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = iconForBadge(item.content.badgeType),
                            contentDescription = item.content.shortLabel,
                            tint = primaryTextColor,
                            modifier = Modifier.size(if (compact) 13.dp else 16.dp),
                        )
                    }
                }
                else -> {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Закрыто",
                        tint = palette.secondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(if (compact) 13.dp else 15.dp),
                    )
                }
            }

            Text(
                text =
                    when {
                        isDone -> item.content.shortLabel
                        item.status == DoorStatus.AVAILABLE -> "Свет"
                        item.status == DoorStatus.OPENED -> item.content.shortLabel
                        else -> "$day дек"
                    },
                style = MaterialTheme.typography.labelSmall,
                fontSize = if (compact) 8.sp else 9.sp,
                fontWeight = if (isLocked) FontWeight.Normal else FontWeight.Bold,
                color = if (isLocked) palette.outline else if (isLit || isDone) primaryTextColor else secondaryTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransomStripWindow(
    item: AdventDayItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    val isLit = item.status == DoorStatus.OPENED || item.status == DoorStatus.AVAILABLE
    val isDone = item.status == DoorStatus.COMPLETED

    Row(
        modifier =
            modifier
                .height(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    when {
                        item.status == DoorStatus.AVAILABLE ->
                            Brush.horizontalGradient(listOf(palette.secondary, palette.candleCenter, palette.secondary))
                        isDone -> Brush.horizontalGradient(listOf(palette.pineRich, palette.pineMid))
                        else -> Brush.horizontalGradient(listOf(palette.pineMid, palette.pineDark))
                    }
                )
                .border(
                    1.dp,
                    if (isLit || isDone) palette.secondary.copy(alpha = 0.7f) else palette.outlineVariant,
                    RoundedCornerShape(8.dp),
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp)
                .testTag("door_card_${item.content.day}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        val fg =
            if (item.status == DoorStatus.AVAILABLE) palette.onSecondary
            else if (isDone || isLit) palette.secondary
            else palette.onSurfaceVariant

        Text(
            text = "${item.content.day}",
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = fg,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector =
                    when {
                        isDone -> Icons.Filled.Check
                        isLit -> Icons.Filled.Star
                        else -> Icons.Filled.Lock
                    },
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isDone) "Венок" else "${item.content.day} дек",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg,
            )
        }
        Box(
            modifier =
                Modifier.size(8.dp)
                    .clip(CircleShape)
                    .background(fg.copy(alpha = 0.55f))
        )
    }
}

@Composable
private fun HeroShowcaseWindow(
    item: AdventDayItem,
    onClick: () -> Unit,
) {
    val palette = LocalAdventPalette.current
    val pulseTransition = rememberInfiniteTransition(label = "hero_window_pulse")
    val giftOffset by
    pulseTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "gift_bounce",
    )

    val isDone = item.status == DoorStatus.COMPLETED
    val day = item.content.day

    Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(8.dp).clip(CircleShape).background(palette.secondary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text =
                        if (isDone) "СЕГОДНЯ • ВЕНОК СИЯЕТ" else "СЕГОДНЯ • ОКНО ГОТОВО К ОТКРЫТИЮ",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.9.sp,
                    color = palette.secondary,
                )
            }
            Text(
                text = "$day декабря",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = palette.secondary,
            )
        }

        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .height(132.dp)
                    .shadow(16.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isDone) {
                            Brush.verticalGradient(listOf(palette.pineRich, palette.pineDark))
                        } else {
                            Brush.radialGradient(
                                listOf(palette.candleCenter, palette.secondaryBright, palette.secondary, palette.candleEdge)
                            )
                        }
                    )
                    .border(2.dp, palette.secondary, RoundedCornerShape(14.dp))
                    .clickable(onClick = onClick)
                    .testTag("today_hero_door")
        ) {
            // Magical decoration for today's window
            TodayWindowMagic(
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier =
                    Modifier.align(Alignment.CenterStart)
                        .width(30.dp)
                        .height(132.dp)
                        .background(
                            Brush.horizontalGradient(listOf(palette.pineRich, palette.pineDark))
                        )
                        .border(1.dp, palette.pineBorder),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(palette.secondary))
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = palette.rubyVelvet,
                        modifier = Modifier.size(14.dp),
                    )
                    Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(palette.secondary))
                }
            }

            // Right Wooden Shutter with heart cutout
            Box(
                modifier =
                    Modifier.align(Alignment.CenterEnd)
                        .width(30.dp)
                        .height(132.dp)
                        .background(
                            Brush.horizontalGradient(listOf(palette.pineDark, palette.pineRich))
                        )
                        .border(1.dp, palette.pineBorder),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(palette.secondary))
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = palette.rubyVelvet,
                        modifier = Modifier.size(14.dp),
                    )
                    Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(palette.secondary))
                }
            }

            // Central Radiant Hearth Chamber
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 38.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "$day",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = if (isDone) palette.secondary else Color(0xFF2D1B03),
                    )
                    Text(
                        text = if (isDone) "ЗАВЕРШЕНО" else "СЮРПРИЗ ДНЯ",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = if (isDone) palette.secondary else Color(0xFF543505),
                    )
                }

                Box(
                    modifier =
                        Modifier.offset(y = if (isDone) 0.dp else giftOffset.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDone) palette.pineMid
                                else Color(0xFFFFF6D6)
                            )
                            .border(2.dp, palette.secondary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Filled.Check else Icons.Filled.CardGiftcard,
                        contentDescription = item.content.title,
                        tint = if (isDone) palette.secondary else palette.rubyVelvet,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Box(
                    modifier =
                        Modifier.clip(RoundedCornerShape(50))
                            .background(
                                if (isDone) {
                                    Brush.horizontalGradient(listOf(palette.pineRich, palette.pineMid))
                                } else {
                                    Brush.horizontalGradient(listOf(palette.rubyVelvet, palette.rubyDark))
                                }
                            )
                            .border(1.dp, palette.secondary, RoundedCornerShape(50))
                            .padding(horizontal = 18.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isDone) "ПОСМОТРЕТЬ ДЕНЬ" else "ОТКРЫТЬ ОКНО",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDone) palette.secondary else palette.onPrimary,
                        letterSpacing = 0.8.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun RevealDayModal(
    item: AdventDayItem,
    onDismiss: () -> Unit,
    onCompleteTask: () -> Unit,
    onOpenDetails: () -> Unit,
) {
    val palette = LocalAdventPalette.current
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(top = 24.dp)
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(listOf(palette.pineMid, palette.backgroundDeep))
                        )
                        .border(2.dp, palette.secondary.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = item.content.categoryTag.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.secondary,
                    letterSpacing = 1.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.content.title,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = palette.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.content.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, palette.outlineVariant, RoundedCornerShape(14.dp))
                ) {
                    FestiveAsyncImage(
                        imageUrl = item.content.imageUrl,
                        contentDescription = item.content.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!item.progress.isCompleted) {
                    Box(
                        modifier =
                            Modifier.fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(palette.rubyVelvet, palette.primaryContainer))
                                )
                                .border(1.5.dp, palette.secondary, RoundedCornerShape(12.dp))
                                .clickable(onClick = onCompleteTask)
                                .testTag("modal_complete_task_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Завершить задание (+${item.content.rewardStars} звёзд)",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.onPrimary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceContainerHigh)
                            .border(1.dp, palette.secondary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenDetails)
                            .testTag("modal_open_detail_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Открыть сказку и викторину дня",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.secondary,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier =
                        Modifier.clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("modal_close_button")
                ) {
                    Text(
                        text = "Закрыть окно",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.onSurfaceVariant,
                    )
                }
            }

            // Crest badge overlapping top
            Box(
                modifier =
                    Modifier.align(Alignment.TopCenter)
                        .offset(y = (-24).dp)
                        .size(54.dp)
                        .shadow(12.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(palette.rubyVelvet, palette.rubyDark))
                        )
                        .border(2.dp, palette.secondary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = palette.secondary,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

private fun iconForBadge(type: WindowBadgeType) =
    when (type) {
        WindowBadgeType.SNOWFLAKE -> Icons.Filled.AcUnit
        WindowBadgeType.CANDLE -> Icons.Filled.Whatshot
        WindowBadgeType.COCOA -> Icons.Filled.LocalCafe
        WindowBadgeType.COOKIE -> Icons.Filled.Cookie
        WindowBadgeType.MUSIC -> Icons.Filled.MusicNote
        WindowBadgeType.STAR -> Icons.Filled.Star
        WindowBadgeType.GIFT -> Icons.Filled.CardGiftcard
        WindowBadgeType.TREE -> Icons.Filled.Park
    }

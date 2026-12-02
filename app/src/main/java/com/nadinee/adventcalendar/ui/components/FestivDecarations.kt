package com.nadinee.adventcalendar.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.gms.common.util.CollectionUtils.listOf
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import com.nadinee.adventcalendar.ui.theme.PlayfairDisplayFontFamily
import com.nadinee.adventcalendar.util.StitchImages
import kotlinx.coroutines.delay

enum class NavTab(val route: String, val label: String) {
    CALENDAR("calendar", "Фасад"),
    PROGRESS("progress", "Прогресс"),
    TASKS("day_detail", "Задания"),
    SETTINGS("settings", "Опции"),
}

@Composable
fun FestiveAmbientBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalAdventPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "snow_twinkle")
    val drift by
    infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "snow_drift",
    )
    val twinkle by
    infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "star_twinkle",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush =
                Brush.verticalGradient(
                    colors = listOf(palette.background, palette.backgroundDeep, palette.surfaceContainerLowest)
                )
        )
        // Ambient emerald, ruby & golden glows
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(palette.pineRich.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.05f),
                    radius = size.width * 0.65f,
                ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.5f, size.height * 0.05f),
        )
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(palette.rubyVelvet.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.35f),
                    radius = size.width * 0.5f,
                ),
            radius = size.width * 0.5f,
            center = Offset(size.width * 0.1f, size.height * 0.35f),
        )
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(palette.secondary.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.7f),
                    radius = size.width * 0.55f,
                ),
            radius = size.width * 0.55f,
            center = Offset(size.width * 0.9f, size.height * 0.7f),
        )

        // Drifting snow specks
        val snowSeeds =
            listOf(
                0.10f to 0.12f,
                0.26f to 0.38f,
                0.44f to 0.18f,
                0.62f to 0.52f,
                0.79f to 0.27f,
                0.91f to 0.64f,
                0.18f to 0.75f,
                0.53f to 0.85f,
                0.73f to 0.09f,
                0.35f to 0.62f,
            )
        snowSeeds.forEachIndexed { idx, (sx, sy) ->
            val y = ((sy + drift + idx * 0.07f) % 1f) * size.height
            val x = ((sx + kotlin.math.sin((drift + idx) * 6.28f) * 0.025f)) * size.width
            val r = if (idx % 3 == 0) 2.6.dp.toPx() else 1.7.dp.toPx()
            val color =
                if (idx % 2 == 0) Color.White.copy(alpha = 0.45f * twinkle)
                else palette.secondary.copy(alpha = 0.5f * twinkle)
            drawCircle(color = color, radius = r, center = Offset(x, y))
        }
    }
}

@Composable
fun FestiveIciclesAndGarlandStrip(
    modifier: Modifier = Modifier,
    showIcicles: Boolean = true,
    height: Dp = 36.dp,
) {
    val palette = LocalAdventPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "garland_lights")
    val pulseA by
    infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "pulseA",
    )
    val pulseB by
    infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "pulseB",
    )

    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        val w = size.width
        val h = size.height

        if (showIcicles) {
            val iciclePath =
                Path().apply {
                    moveTo(0f, 0f)
                    val count = 18
                    val step = w / count
                    for (i in 0 until count) {
                        val xMid = i * step + step * 0.5f
                        val xEnd = (i + 1) * step
                        val depth = if (i % 3 == 0) h * 0.88f else if (i % 2 == 0) h * 0.55f else h * 0.68f
                        lineTo(xMid, depth)
                        lineTo(xEnd, 0f)
                    }
                    close()
                }
            drawPath(
                path = iciclePath,
                brush =
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.35f), palette.secondary.copy(alpha = 0.08f))
                    ),
            )
        }

        // Evergreen swag wire
        val swagPath =
            Path().apply {
                moveTo(0f, h * 0.22f)
                val arches = 4
                val archW = w / arches
                for (i in 0 until arches) {
                    val startX = i * archW
                    val ctrlX = startX + archW * 0.5f
                    val endX = (i + 1) * archW
                    quadraticTo(ctrlX, h * 0.65f, endX, h * 0.22f)
                }
            }
        drawPath(
            path = swagPath,
            color = palette.pineBorder,
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
        )

        // Twinkling Christmas bulbs along swag
        val bulbColors =
            listOf(
                palette.garlandGold,
                palette.garlandRuby,
                palette.garlandEmerald,
                palette.garlandGold,
                palette.garlandRuby,
                palette.garlandBlue,
                palette.garlandGold,
                palette.garlandEmerald,
            )
        bulbColors.forEachIndexed { idx, bulbColor ->
            val t = (idx + 0.5f) / bulbColors.size
            val x = w * t
            val archLocal = (t * 4f) % 1f
            val sag = 4f * archLocal * (1f - archLocal)
            val y = h * (0.22f + 0.24f * sag)
            val alpha = if (idx % 2 == 0) pulseA else pulseB

            drawLine(
                color = palette.pineDark,
                start = Offset(x, y - 3.dp.toPx()),
                end = Offset(x, y + 3.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
            )
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors = listOf(bulbColor.copy(alpha = alpha * 0.7f), Color.Transparent),
                        center = Offset(x, y + 4.dp.toPx()),
                        radius = 12.dp.toPx(),
                    ),
                radius = 12.dp.toPx(),
                center = Offset(x, y + 4.dp.toPx()),
            )
            drawCircle(
                color = bulbColor.copy(alpha = alpha),
                radius = 3.6.dp.toPx(),
                center = Offset(x, y + 4.dp.toPx()),
            )
        }
    }
}

@Composable
fun FestiveTopHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    devModeEnabled: Boolean = false,
    showDevModePill: Boolean = false,
    onDevModeClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
) {
    val palette = LocalAdventPalette.current
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(palette.background.copy(alpha = 0.94f))
                .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            FestiveIciclesAndGarlandStrip(showIcicles = false, height = 16.dp)
            Row(
                modifier =
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    if (showBackButton && onBackClick != null) {
                        Box(
                            modifier =
                                Modifier.minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(palette.surfaceContainer)
                                    .border(1.dp, palette.outlineVariant, CircleShape)
                                    .clickable(onClick = onBackClick)
                                    .testTag("header_back_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Назад",
                                tint = palette.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AcUnit,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = title,
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier =
                                    Modifier.size(7.dp)
                                        .clip(CircleShape)
                                        .background(palette.secondary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondary,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (showDevModePill && onDevModeClick != null) {
                        Row(
                            modifier =
                                Modifier.minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (devModeEnabled) palette.secondary else palette.surfaceContainerHigh
                                    )
                                    .border(
                                        1.dp,
                                        if (devModeEnabled) palette.secondaryBright else palette.secondary.copy(alpha = 0.55f),
                                        RoundedCornerShape(50),
                                    )
                                    .clickable(onClick = onDevModeClick)
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                    .testTag("header_dev_mode_pill"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (devModeEnabled) Icons.Filled.Check else Icons.Filled.AutoAwesome,
                                contentDescription = "Режим разработчика",
                                tint = if (devModeEnabled) palette.onSecondary else palette.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (devModeEnabled) "Все открыты" else "Dev Mode",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (devModeEnabled) palette.onSecondary else palette.secondary,
                            )
                        }
                    }

                    if (onProfileClick != null) {
                        Box(
                            modifier =
                                Modifier.minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(palette.surfaceContainerHigh)
                                    .border(1.dp, palette.secondary.copy(alpha = 0.45f), CircleShape)
                                    .clickable(onClick = onProfileClick)
                                    .testTag("header_profile_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = "Прогресс и достижения",
                                tint = palette.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .height(1.dp)
                    .background(palette.outlineVariant.copy(alpha = 0.8f))
        )
    }
}

@Composable
fun FestiveBottomNavBar(
    selectedTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.background.copy(alpha = 0.96f),
        tonalElevation = 8.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(1.dp)
                        .background(palette.outlineVariant.copy(alpha = 0.7f))
            )
            Row(
                modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val tint = if (isSelected) palette.secondary else palette.onSurfaceVariant.copy(alpha = 0.75f)
                    val icon =
                        when (tab) {
                            NavTab.CALENDAR -> if (isSelected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
                            NavTab.PROGRESS -> if (isSelected) Icons.Filled.Star else Icons.Outlined.Schedule
                            NavTab.TASKS -> if (isSelected) Icons.Filled.AutoAwesome else Icons.Outlined.StarBorder
                            NavTab.SETTINGS -> if (isSelected) Icons.Filled.AcUnit else Icons.Outlined.Settings
                        }
                    Column(
                        modifier =
                            Modifier.minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectTab(tab) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FestiveNavigationRail(
    selectedTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    NavigationRail(
        modifier = modifier.windowInsetsPadding(WindowInsets.statusBars),
        containerColor = palette.background.copy(alpha = 0.96f),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        NavTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            val icon =
                when (tab) {
                    NavTab.CALENDAR -> if (isSelected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
                    NavTab.PROGRESS -> if (isSelected) Icons.Filled.Star else Icons.Outlined.Schedule
                    NavTab.TASKS -> if (isSelected) Icons.Filled.AutoAwesome else Icons.Outlined.StarBorder
                    NavTab.SETTINGS -> if (isSelected) Icons.Filled.AcUnit else Icons.Outlined.Settings
                }
            NavigationRailItem(
                selected = isSelected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors =
                    NavigationRailItemDefaults.colors(
                        selectedIconColor = palette.onSecondary,
                        selectedTextColor = palette.secondary,
                        indicatorColor = palette.secondary,
                        unselectedIconColor = palette.onSurfaceVariant,
                        unselectedTextColor = palette.onSurfaceVariant,
                    ),
            )
        }
    }
}

@Composable
fun FestiveAsyncImage(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    @DrawableRes fallbackRes: Int = StitchImages.fallbackForUrl(imageUrl),
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    AsyncImage(
        model =
            ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build(),
        placeholder = painterResource(id = fallbackRes),
        error = painterResource(id = fallbackRes),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun FestiveToastOverlay(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    LaunchedEffect(message) {
        if (message != null) {
            delay(2600)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier,
    ) {
        if (message != null) {
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .shadow(16.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surfaceContainerHigh.copy(alpha = 0.96f))
                        .border(1.dp, palette.secondary.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = palette.onSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = palette.secondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

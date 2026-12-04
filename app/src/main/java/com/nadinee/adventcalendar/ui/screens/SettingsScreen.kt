package com.nadinee.adventcalendar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.adventcalendar.ui.components.FestiveIciclesAndGarlandStrip
import com.nadinee.adventcalendar.ui.components.FestiveTopHeader
import com.nadinee.adventcalendar.ui.theme.AdventThemeMode
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import com.nadinee.adventcalendar.ui.theme.PlayfairDisplayFontFamily
import com.nadinee.adventcalendar.ui.viewmodel.AdventUiState
import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: AdventUiState.Success,
    contentPadding: PaddingValues,
    onToggleReminder: (Boolean) -> Unit,
    onSelectReminderTime: (Int, Int) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectTheme: (AdventThemeMode) -> Unit,
    onToggleDevMode: (Boolean) -> Unit,
    onAdvanceDay: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    val settings = state.settings

    val context = LocalContext.current

    var showPermissionMessage by remember {
        mutableStateOf(false)
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { isGranted ->
            if (isGranted) {
                showPermissionMessage = false
                onToggleReminder(true)
            } else {
                showPermissionMessage = true
            }
        }

    fun handleReminderToggle(enabled: Boolean) {
        if (!enabled) {
            onToggleReminder(false)
            showPermissionMessage = false
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionGranted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED

            if (permissionGranted) {
                onToggleReminder(true)
            } else {
                notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        } else {
            onToggleReminder(true)
        }
    }

    fun showReminderTimePicker() {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onSelectReminderTime(hour, minute)
            },
            settings.reminderHour,
            settings.reminderMinute,
            true,
        ).show()
    }

    val countdownText =
        when (state.daysUntilChristmas) {
            0 -> "Йоль и Рождество наступили!"
            1 -> "До Йоля и Рождества 1 день"
            in 2..4 -> "До Йоля и Рождества ${state.daysUntilChristmas} дня"
            else -> "До Йоля и Рождества ${state.daysUntilChristmas} дней"
        }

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
                        .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Top Hero Card: Параметры уюта
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.surfaceContainerLow.copy(alpha = 0.96f))
                            .border(1.dp, palette.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier =
                            Modifier.size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceContainerHigh)
                                .border(1.dp, palette.secondary.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(8.dp).clip(CircleShape).background(palette.secondary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ПЕРСОНАЛИЗАЦИЯ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = palette.secondary,
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Параметры уюта",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = palette.onSurface,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Настройте колокольчики, визуальные темы и параметры стенда тестирования",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.onSurfaceVariant,
                        )
                    }
                }

                // Section 1: Рождественские уведомления
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitleRow(
                        icon = Icons.Filled.NotificationsActive,
                        iconTint = palette.secondary,
                        title = "Рождественские уведомления",
                    )

                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.surfaceContainerLow)
                                .border(1.dp, palette.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        SettingsToggleRow(
                            icon = Icons.Filled.Alarm,
                            title = "Напоминание об открытии",
                            subtitle = "Ежедневное напоминание",
                            checked = settings.reminderEnabled,
                            onCheckedChange = ::handleReminderToggle,
                            testTag = "settings_reminder_switch",
                        )

                        if (showPermissionMessage) {
                            Text(
                                text = "Чтобы получать напоминания, разреши приложению отправлять уведомления в настройках Android.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(palette.surfaceContainerHighest)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = ::showReminderTimePicker)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Время напоминания",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.onSurface,
                                )
                                Text(
                                    text = "Выбери удобное время для открытия календаря",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onSurfaceVariant,
                                )
                            }

                            val reminderTime = String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                settings.reminderHour,
                                settings.reminderMinute,
                            )

                            Text(
                                text = reminderTime,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.secondary,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(palette.surfaceContainerHighest)
                        )
                        SettingsToggleRow(
                            icon = Icons.Filled.Notifications,
                            title = "Звук колокольчиков",
                            subtitle = "Мелодичный хрустальный перезвон при открытии ячейки",
                            checked = settings.soundEnabled,
                            onCheckedChange = onToggleSound,
                            testTag = "settings_sound_switch",
                        )
                    }
                }

                // Section 2: Внешний вид и тема
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionTitleRow(
                            icon = Icons.Filled.Palette,
                            iconTint = palette.secondary,
                            title = "Внешний вид и тема",
                        )
                        Text(
                            text = "3 стиля",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary,
                            modifier =
                                Modifier.clip(RoundedCornerShape(50))
                                    .background(palette.surfaceContainerHigh)
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeOptionCard(
                            title = "Уютная классика",
                            subtitle = "Хвоя и Рубин • Тёплый рождественский дом",
                            swatches = listOf(Color(0xFF050A07), Color(0xFF991B1B), Color(0xFFFABC49)),
                            selected = settings.themeMode == AdventThemeMode.COZY_CLASSIC,
                            onClick = { onSelectTheme(AdventThemeMode.COZY_CLASSIC) },
                            testTag = "theme_cozy_classic",
                        )
                        ThemeOptionCard(
                            title = "Скандинавская зима",
                            subtitle = "Синий лёд и Серебро • Морозная тишина",
                            swatches = listOf(Color(0xFF0F1B26), Color(0xFF38BDF8), Color(0xFFE2E8F0)),
                            selected = settings.themeMode == AdventThemeMode.NORDIC_WINTER,
                            onClick = { onSelectTheme(AdventThemeMode.NORDIC_WINTER) },
                            testTag = "theme_nordic_winter",
                        )
                        ThemeOptionCard(
                            title = "Золотая ночь",
                            subtitle = "Тёмная тема • Мерцание свечей в сумерках",
                            swatches = listOf(Color(0xFF110D08), Color(0xFFB45309), Color(0xFFFDE047)),
                            selected = settings.themeMode == AdventThemeMode.GOLDEN_NIGHT,
                            onClick = { onSelectTheme(AdventThemeMode.GOLDEN_NIGHT) },
                            testTag = "theme_golden_night",
                        )
                    }
                }

                // Section 3: Для разработчиков (Dev Mode)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionTitleRow(
                            icon = Icons.Filled.Terminal,
                            iconTint = palette.primary,
                            title = "Для разработчиков",
                        )
                        Text(
                            text = "DEMO & TEST",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.onPrimaryContainer,
                            modifier =
                                Modifier.clip(RoundedCornerShape(50))
                                    .background(palette.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }

                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.surfaceContainerLow)
                                .border(1.dp, palette.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier =
                                        Modifier.size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(palette.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LockOpen,
                                        contentDescription = null,
                                        tint = palette.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Разблокировать все 24 дня",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Dev Mode",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.onPrimaryContainer,
                                            modifier =
                                                Modifier.clip(RoundedCornerShape(4.dp))
                                                    .background(palette.primaryContainer)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text =
                                            "Позволяет протестировать открытие любого дня календаря без ожидания реальных декабрьских дат",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = settings.devModeEnabled,
                                onCheckedChange = onToggleDevMode,
                                modifier = Modifier.testTag("settings_dev_mode_switch"),
                                colors =
                                    SwitchDefaults.colors(
                                        checkedThumbColor = palette.onSurface,
                                        checkedTrackColor = palette.primaryContainer,
                                        uncheckedThumbColor = palette.onSurfaceVariant,
                                        uncheckedTrackColor = palette.surfaceContainerHighest,
                                    ),
                            )
                        }

                        Box(
                            modifier =
                                Modifier.fillMaxWidth().height(1.dp).background(palette.surfaceContainerHighest)
                        )

                        // Action Buttons Grid: +1 день | Сбросить
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier =
                                    Modifier.weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.secondaryContainer)
                                        .clickable(onClick = onAdvanceDay)
                                        .testTag("settings_advance_day_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FastForward,
                                    contentDescription = null,
                                    tint = palette.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "+1 день (${settings.simulatedCurrentDay} дек)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.onSecondaryContainer,
                                )
                            }

                            Row(
                                modifier =
                                    Modifier.weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.surfaceContainerHigh)
                                        .clickable(onClick = onResetProgress)
                                        .testTag("settings_reset_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    tint = palette.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Сбросить",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Section 4: О проекте & Архитектурный стек
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitleRow(
                        icon = Icons.Filled.Info,
                        iconTint = palette.secondary,
                        title = "О проекте",
                    )

                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.surfaceContainerLow)
                                .border(1.dp, palette.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier =
                                    Modifier.size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.primaryContainer.copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Celebration,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "CHRISTMAS CODING CHALLENGE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = palette.secondary,
                                )
                                Text(
                                    text = "Проект #1",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.onSurface,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text =
                                        "Интерактивный рождественский адвент-календарь с подарками, викторинами и уютной атмосферой",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onSurfaceVariant,
                                )
                            }
                        }

                        // Stack Tags
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StackTagChip("Kotlin", palette.secondary)
                            StackTagChip("Jetpack Compose", palette.tertiary)
                            StackTagChip("Material 3", palette.primaryBright)
                            StackTagChip("Room Database", palette.secondaryContainer)
                        }

                        Box(
                            modifier =
                                Modifier.fillMaxWidth().height(1.dp).background(palette.surfaceContainerHighest)
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Версия 1.0.0 MVP • Сборка 2024.12.01",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "Счастливого Рождества!",
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = palette.secondary,
                                )
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Пусть каждый декабрьский день будет полон чудес, уюта и праздничного вдохновения.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
) {
    val palette = LocalAdventPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(19.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.onSurface,
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val palette = LocalAdventPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier =
                    Modifier.size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.secondary,
                    modifier = Modifier.size(21.dp),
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
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = palette.onSurface,
                    checkedTrackColor = palette.primaryContainer,
                    uncheckedThumbColor = palette.onSurfaceVariant,
                    uncheckedTrackColor = palette.surfaceContainerHighest,
                ),
        )
    }
}

@Composable
private fun ThemeOptionCard(
    title: String,
    subtitle: String,
    swatches: List<Color>,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = LocalAdventPalette.current
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (selected) palette.surfaceContainerHigh else palette.surfaceContainerLow
                )
                .border(
                    if (selected) 1.5.dp else 1.dp,
                    if (selected) palette.secondary.copy(alpha = 0.6f)
                    else palette.outlineVariant.copy(alpha = 0.4f),
                    RoundedCornerShape(14.dp),
                )
                .clickable(onClick = onClick)
                .padding(14.dp)
                .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Row(modifier = Modifier.padding(end = 12.dp)) {
                swatches.forEachIndexed { idx, swatchColor ->
                    Box(
                        modifier =
                            Modifier.offset(x = (idx * -5).dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.secondary else palette.onSurface,
                    )
                    if (selected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Выбрано",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary,
                            modifier =
                                Modifier.clip(RoundedCornerShape(4.dp))
                                    .background(palette.surfaceContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant,
                )
            }
        }

        Box(
            modifier =
                Modifier.size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) palette.secondary else palette.surfaceContainerHighest
                    ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Выбрано",
                    tint = palette.onSecondary,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun StackTagChip(label: String, dotColor: Color) {
    val palette = LocalAdventPalette.current
    Row(
        modifier =
            Modifier.clip(RoundedCornerShape(50))
                .background(palette.surfaceContainerHigh)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onSurface,
        )
    }
}

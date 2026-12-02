package com.nadinee.adventcalendar.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.adventcalendar.ui.components.FestiveAsyncImage
import com.nadinee.adventcalendar.ui.components.FestiveIciclesAndGarlandStrip
import com.nadinee.adventcalendar.ui.components.FestiveTopHeader
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import com.nadinee.adventcalendar.ui.theme.PlayfairDisplayFontFamily
import com.nadinee.adventcalendar.ui.viewmodel.AdventDayItem

private enum class DayDetailTab {
    TASK,
    STORY,
}

@Composable
fun DayDetailScreen(
    item: AdventDayItem,
    contentPadding: PaddingValues,
    onBackToCalendar: () -> Unit,
    onCompleteTask: (Int) -> Unit,
    onNavigateToQuiz: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    val context = LocalContext.current
    var activeTab by remember(item.content.day) { mutableStateOf(DayDetailTab.TASK) }
    var isFavorite by remember(item.content.day) { mutableStateOf(false) }
    var showFactDialog by remember { mutableStateOf(false) }

    val content = item.content
    val isCompleted = item.progress.isCompleted

    Column(modifier = modifier.fillMaxSize()) {
        FestiveTopHeader(
            title = "День открытий",
            subtitle = "${content.day} Декабря • Сюрприз дня",
            showBackButton = true,
            onBackClick = onBackToCalendar,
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
                        .padding(horizontal = 16.dp),
            ) {
                // Navigation subheader row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier =
                            Modifier.clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onBackToCalendar)
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                .testTag("back_to_calendar_link"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "К календарю",
                            tint = palette.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "К календарю",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.secondary,
                        )
                    }

                    Row(
                        modifier =
                            Modifier.clip(RoundedCornerShape(50))
                                .background(palette.surfaceContainerLow)
                                .border(1.dp, palette.secondary.copy(alpha = 0.35f), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${content.day} ДЕКАБРЯ • СЮРПРИЗ ДНЯ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.onSecondaryContainer,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Content Type Switcher Tabs: Задание | Сказка | Викторина
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceContainerLow)
                            .border(1.dp, palette.outlineVariant, RoundedCornerShape(14.dp))
                            .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    DetailTabPill(
                        label = "Задание",
                        icon = Icons.Filled.AutoAwesome,
                        selected = activeTab == DayDetailTab.TASK,
                        onClick = { activeTab = DayDetailTab.TASK },
                        modifier = Modifier.weight(1f).testTag("detail_tab_task"),
                    )
                    DetailTabPill(
                        label = "Сказка",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        selected = activeTab == DayDetailTab.STORY,
                        onClick = { activeTab = DayDetailTab.STORY },
                        modifier = Modifier.weight(1f).testTag("detail_tab_story"),
                    )
                    DetailTabPill(
                        label = "Викторина",
                        icon = Icons.Filled.HelpOutline,
                        selected = false,
                        onClick = { onNavigateToQuiz(content.day) },
                        modifier = Modifier.weight(1f).testTag("detail_tab_quiz"),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Advent Card
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .shadow(18.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(palette.surfaceContainer, palette.surfaceContainerLowest)
                                )
                            )
                            .border(1.dp, palette.secondary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                ) {
                    // Top Holiday Ribbon
                    Box(
                        modifier =
                            Modifier.fillMaxWidth()
                                .height(8.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.primaryContainer, palette.secondary, palette.pineBorder)
                                    )
                                )
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Top Metadata Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier =
                                    Modifier.clip(RoundedCornerShape(50))
                                        .background(palette.surfaceContainerHigh)
                                        .border(
                                            1.dp,
                                            palette.emeraldGlow.copy(alpha = 0.35f),
                                            RoundedCornerShape(50),
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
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
                                    text =
                                        if (activeTab == DayDetailTab.TASK) content.categoryTag.uppercase()
                                        else "СКАЗКА У КАМИНА • ${content.storyDuration.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.tertiary,
                                )
                            }

                            Box(
                                modifier =
                                    Modifier.size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(palette.surfaceContainerHighest, palette.surfaceContainerLow)
                                            )
                                        )
                                        .border(2.dp, palette.secondary.copy(alpha = 0.65f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${content.day}",
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = palette.secondary,
                                )
                            }
                        }

                        // Heading
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = content.badgeLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = palette.secondary,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (activeTab == DayDetailTab.TASK) content.title else content.storyTitle,
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                lineHeight = 34.sp,
                                color = palette.onSurface,
                            )
                            Text(
                                text = content.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = palette.tertiary,
                            )
                        }

                        // Coziness Illustration Card
                        Box(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .height(216.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, palette.secondary.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        ) {
                            FestiveAsyncImage(
                                imageUrl = content.imageUrl,
                                contentDescription = content.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier =
                                    Modifier.fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    palette.background.copy(alpha = 0.55f),
                                                    palette.background.copy(alpha = 0.9f),
                                                )
                                            )
                                        )
                            )
                            Row(
                                modifier =
                                    Modifier.align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier =
                                        Modifier.weight(1f, fill = false)
                                            .clip(RoundedCornerShape(50))
                                            .background(palette.background.copy(alpha = 0.85f))
                                            .border(1.dp, palette.secondary.copy(alpha = 0.4f), RoundedCornerShape(50))
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalCafe,
                                        contentDescription = null,
                                        tint = palette.secondary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = content.imageTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier =
                                        Modifier.size(36.dp)
                                            .clip(CircleShape)
                                            .background(palette.background.copy(alpha = 0.8f))
                                            .border(1.dp, palette.secondary.copy(alpha = 0.45f), CircleShape)
                                            .clickable { isFavorite = !isFavorite }
                                            .testTag("detail_favorite_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector =
                                            if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "В избранное",
                                        tint = if (isFavorite) palette.primary else palette.secondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        // Description / Story Content Box
                        Box(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.surfaceContainerHigh.copy(alpha = 0.75f))
                                    .border(1.dp, palette.outlineVariant, RoundedCornerShape(14.dp))
                                    .padding(16.dp)
                        ) {
                            Text(
                                text =
                                    if (activeTab == DayDetailTab.TASK) content.description else content.storyText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.onSurface,
                                lineHeight = 22.sp,
                            )
                        }

                        // Tip Box ("Совет дня")
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.surfaceContainerHigh.copy(alpha = 0.9f))
                                    .border(1.dp, palette.secondary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier =
                                    Modifier.size(34.dp)
                                        .clip(CircleShape)
                                        .background(palette.secondary.copy(alpha = 0.2f))
                                        .border(1.dp, palette.secondary.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "СОВЕТ ДНЯ",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.secondary,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = content.tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onSurface.copy(alpha = 0.92f),
                                    lineHeight = 19.sp,
                                )
                            }
                        }

                        // Action Buttons
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Primary Complete CTA
                            Box(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isCompleted) {
                                                Brush.horizontalGradient(listOf(palette.pineRich, palette.pineMid))
                                            } else {
                                                Brush.horizontalGradient(
                                                    listOf(palette.rubyDark, palette.primaryContainer, palette.primary)
                                                )
                                            }
                                        )
                                        .border(
                                            1.5.dp,
                                            if (isCompleted) palette.secondary.copy(alpha = 0.5f)
                                            else palette.primaryBright.copy(alpha = 0.45f),
                                            RoundedCornerShape(14.dp),
                                        )
                                        .clickable(enabled = !isCompleted) { onCompleteTask(content.day) }
                                        .testTag("detail_complete_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector =
                                            if (isCompleted) Icons.Filled.Verified else Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = palette.secondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text =
                                            if (isCompleted) "Выполнено! +${content.rewardStars} баллов"
                                            else "Отметить как выполненное",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isCompleted) palette.secondary else palette.onPrimary,
                                    )
                                }
                            }

                            // Secondary Share Button
                            Box(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.surfaceContainerHigh)
                                        .border(1.dp, palette.secondary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                        .clickable {
                                            val shareText =
                                                "День ${content.day} Адвент-календаря: «${content.title}»\n${content.description}\n#AdventCalendar"
                                            val intent =
                                                Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                            context.startActivity(
                                                Intent.createChooser(intent, "Поделиться праздничным сюрпризом")
                                            )
                                        }
                                        .testTag("detail_share_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Share,
                                        contentDescription = null,
                                        tint = palette.secondary,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Поделиться в Telegram / Stories",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.secondary,
                                    )
                                }
                            }

                            // Historical Fact Link
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    modifier =
                                        Modifier.clip(RoundedCornerShape(8.dp))
                                            .clickable { showFactDialog = true }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .testTag("detail_fact_link"),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = palette.secondary,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Смотреть факт дня",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.secondary,
                                        textDecoration = TextDecoration.Underline,
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = palette.secondary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Related Mini Previews Row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ЕЩЕ В СЕГОДНЯШНЕЙ ДВЕРЦЕ",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.tertiary,
                    )
                    Text(
                        text = "2 открыто",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.secondary,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Story preview card
                    Column(
                        modifier =
                            Modifier.weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceContainerLow)
                                .border(1.dp, palette.outlineVariant, RoundedCornerShape(14.dp))
                                .clickable { activeTab = DayDetailTab.STORY }
                                .padding(14.dp)
                                .testTag("detail_preview_story")
                    ) {
                        Box(
                            modifier =
                                Modifier.size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceContainerHigh)
                                    .border(
                                        1.dp,
                                        palette.emeraldGlow.copy(alpha = 0.35f),
                                        RoundedCornerShape(10.dp),
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = palette.tertiary,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = content.storyTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Сказка у камина на ${content.storyDuration}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.tertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Quiz preview card
                    Column(
                        modifier =
                            Modifier.weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceContainerLow)
                                .border(1.dp, palette.outlineVariant, RoundedCornerShape(14.dp))
                                .clickable { onNavigateToQuiz(content.day) }
                                .padding(14.dp)
                                .testTag("detail_preview_quiz")
                    ) {
                        Box(
                            modifier =
                                Modifier.size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceContainerHigh)
                                    .border(
                                        1.dp,
                                        palette.secondary.copy(alpha = 0.35f),
                                        RoundedCornerShape(10.dp),
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Quiz,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Зимний квиз",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "+${content.quizRewardStars} звёзд к подарку",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.tertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    if (showFactDialog) {
        AlertDialog(
            onDismissRequest = { showFactDialog = false },
            containerColor = palette.surfaceContainer,
            title = {
                Text(
                    text = "Интересный факт дня ${content.day}",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.secondary,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = content.historicalFact,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onSurface,
                    )
                    Text(
                        text = content.historicalEra,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.tertiary,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFactDialog = false }) {
                    Text("Чудесно", color = palette.secondary)
                }
            },
        )
    }
}

@Composable
private fun DetailTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    Row(
        modifier =
            modifier
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (selected) palette.surfaceContainerHigh else Color.Transparent
                )
                .then(
                    if (selected) {
                        Modifier.border(
                            1.dp,
                            palette.secondary.copy(alpha = 0.35f),
                            RoundedCornerShape(10.dp),
                        )
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) palette.secondary else palette.tertiary.copy(alpha = 0.7f),
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) palette.secondary else palette.tertiary.copy(alpha = 0.7f),
        )
    }
}

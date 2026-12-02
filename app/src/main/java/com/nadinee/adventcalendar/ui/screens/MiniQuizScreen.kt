package com.nadinee.adventcalendar.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Fireplace
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.adventcalendar.ui.components.FestiveAsyncImage
import com.nadinee.adventcalendar.ui.components.FestiveIciclesAndGarlandStrip
import com.nadinee.adventcalendar.ui.components.FestiveTopHeader
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import com.nadinee.adventcalendar.ui.theme.PlayfairDisplayFontFamily
import com.nadinee.adventcalendar.ui.viewmodel.AdventDayItem
import com.nadinee.adventcalendar.util.StitchImages

@Composable
fun MiniQuizScreen(
    item: AdventDayItem,
    daysUntilChristmas: Int,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onSubmitAnswer: (Int, Int) -> Unit,
    onClaimAndCompleteDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdventPalette.current
    val content = item.content

    // Allow user to try again locally if they clicked a wrong answer before solving it
    var localSelectedIndex by
    remember(content.day, item.progress.selectedQuizOption) {
        mutableStateOf(item.progress.selectedQuizOption)
    }

    val isCorrectSelected =
        item.progress.quizCorrect || (localSelectedIndex == content.correctOptionIndex)
    val isClaimed = item.progress.isCompleted && isCorrectSelected

    val countdownText =
        when (daysUntilChristmas) {
            0 -> "Сегодня Сочельник!"
            1 -> "До Рождества 1 день"
            in 2..4 -> "До Рождества $daysUntilChristmas дня"
            else -> "До Рождества $daysUntilChristmas дней"
        }

    Column(modifier = modifier.fillMaxSize()) {
        FestiveTopHeader(
            title = "Quiz Surprise",
            subtitle = countdownText.uppercase(),
            showBackButton = true,
            onBackClick = onBack,
            onProfileClick = onNavigateToProgress,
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Progress & Badging Header
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                        palette.primaryContainer.copy(alpha = 0.65f),
                                        RoundedCornerShape(50),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NORDIC TRIVIA & GAME",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.onPrimaryContainer,
                                letterSpacing = 0.8.sp,
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AcUnit,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${content.day} Декабря",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.tertiary,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "ВОПРОС 1 ИЗ 1 • ЕЖЕДНЕВНЫЙ БЛИЦ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.secondary,
                            letterSpacing = 0.7.sp,
                        )
                        Text(
                            text = if (isCorrectSelected) "100%" else "0%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.secondary,
                        )
                    }

                    // Warm Gold Progress Bar
                    Box(
                        modifier =
                            Modifier.fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.surfaceContainerLow)
                                .border(1.dp, palette.outlineVariant, RoundedCornerShape(50))
                    ) {
                        Box(
                            modifier =
                                Modifier.fillMaxWidth(if (isCorrectSelected) 1f else 0.25f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(palette.secondaryContainer, palette.secondary, palette.onSecondaryContainer)
                                        )
                                    )
                        )
                    }
                }

                // Atmospheric Storybook Image Card
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .height(176.dp)
                            .shadow(14.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, palette.outlineVariant, RoundedCornerShape(16.dp))
                ) {
                    val quizImage =
                        if (content.day == 8) StitchImages.QUIZ_RENAISSANCE_TREE_URL else content.imageUrl
                    FestiveAsyncImage(
                        imageUrl = quizImage,
                        contentDescription = content.quizSceneTitle,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier =
                            Modifier.fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, palette.background.copy(alpha = 0.88f))
                                    )
                                )
                    )
                    Row(
                        modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier =
                                Modifier.size(30.dp)
                                    .clip(CircleShape)
                                    .background(palette.surfaceContainerHigh.copy(alpha = 0.95f))
                                    .border(1.dp, palette.secondary.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fireplace,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = content.quizSceneTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = palette.onSurface,
                        )
                    }
                }

                // Main Question Card
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .shadow(16.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.surfaceContainer.copy(alpha = 0.94f))
                            .border(1.5.dp, palette.pineBorder, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                            text = "ВОПРОС ДНЯ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = palette.secondary,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "★ Праздничный квиз",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primaryBright,
                            modifier =
                                Modifier.clip(RoundedCornerShape(50))
                                    .background(palette.primaryContainer.copy(alpha = 0.3f))
                                    .border(
                                        1.dp,
                                        palette.primaryContainer.copy(alpha = 0.65f),
                                        RoundedCornerShape(50),
                                    )
                                    .padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }

                    Text(
                        text = content.quizQuestion,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 21.sp,
                        lineHeight = 27.sp,
                        color = palette.onSurface,
                    )

                    // Options A, B, C, D
                    val optionLetters = listOf("A", "B", "C", "D")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        content.quizOptions.forEachIndexed { idx, optionText ->
                            val isCorrectOption = idx == content.correctOptionIndex
                            val isSelected = localSelectedIndex == idx
                            val showAsCorrect = isCorrectSelected && isCorrectOption
                            val showAsWrong = isSelected && !isCorrectOption

                            val containerBrush =
                                when {
                                    showAsCorrect ->
                                        Brush.horizontalGradient(
                                            listOf(palette.pineRich, palette.pineMid, palette.pineDark)
                                        )
                                    showAsWrong ->
                                        Brush.horizontalGradient(
                                            listOf(palette.rubyDark.copy(alpha = 0.7f), palette.surfaceContainerLow)
                                        )
                                    else ->
                                        Brush.horizontalGradient(
                                            listOf(palette.surfaceContainerLow, palette.surfaceContainerLow)
                                        )
                                }

                            val borderColor =
                                when {
                                    showAsCorrect -> palette.emeraldGlow
                                    showAsWrong -> palette.primary
                                    else -> palette.outlineVariant
                                }

                            Column(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(containerBrush)
                                        .border(
                                            if (showAsCorrect || showAsWrong) 1.5.dp else 1.dp,
                                            borderColor,
                                            RoundedCornerShape(12.dp),
                                        )
                                        .clickable(enabled = !isCorrectSelected) {
                                            localSelectedIndex = idx
                                            onSubmitAnswer(content.day, idx)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier.size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            showAsCorrect -> palette.secondary.copy(alpha = 0.2f)
                                                            showAsWrong -> palette.primary.copy(alpha = 0.25f)
                                                            else -> palette.surfaceContainerHigh
                                                        }
                                                    )
                                                    .border(
                                                        1.dp,
                                                        when {
                                                            showAsCorrect -> palette.secondary
                                                            showAsWrong -> palette.primary
                                                            else -> palette.outlineVariant
                                                        },
                                                        CircleShape,
                                                    ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = optionLetters.getOrElse(idx) { "?" },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color =
                                                    when {
                                                        showAsCorrect -> palette.secondary
                                                        showAsWrong -> palette.primaryBright
                                                        else -> palette.tertiary
                                                    },
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (showAsCorrect) FontWeight.Bold else FontWeight.Normal,
                                            color =
                                                if (isCorrectSelected && !showAsCorrect) {
                                                    palette.onSurface.copy(alpha = 0.55f)
                                                } else {
                                                    palette.onSurface
                                                },
                                        )
                                    }

                                    if (showAsCorrect) {
                                        Box(
                                            modifier =
                                                Modifier.size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.pineBorder)
                                                    .border(1.dp, palette.emeraldGlow, CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Верно",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    } else if (showAsWrong) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Попробуйте другой вариант",
                                            tint = palette.primaryBright,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }

                                if (showAsCorrect) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier =
                                            Modifier.fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(palette.backgroundDeep.copy(alpha = 0.9f))
                                                .border(1.dp, palette.pineBorder, RoundedCornerShape(10.dp))
                                                .padding(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Eco,
                                            contentDescription = null,
                                            tint = palette.secondary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text =
                                                buildAnnotatedString {
                                                    withStyle(
                                                        SpanStyle(color = palette.secondary, fontWeight = FontWeight.Bold)
                                                    ) {
                                                        append("Верно! ")
                                                    }
                                                    append(content.quizCorrectFeedback)
                                                },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.tertiary,
                                        )
                                    }
                                } else if (showAsWrong) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Не совсем так — попробуйте другой вариант!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.primaryBright,
                                    )
                                }
                            }
                        }
                    }
                }

                // Reward Card
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.surfaceContainer, palette.surfaceContainerHigh, palette.surfaceContainer)
                                )
                            )
                            .border(1.5.dp, palette.secondary.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier =
                                Modifier.size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(palette.onSecondaryContainer, palette.secondary, palette.secondaryContainer)
                                        )
                                    )
                                    .border(2.dp, palette.onSecondaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = palette.onSecondary,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "НАГРАДА ЗА СМЕКАЛКУ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.secondary,
                            )
                            Text(
                                text = "+${content.quizRewardStars} рождественских звёзд",
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = palette.onSurface,
                            )
                        }
                    }

                    Text(
                        text = if (isCorrectSelected) "Получено" else "Ожидает",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isCorrectSelected) palette.secondary else palette.onSurfaceVariant,
                        modifier =
                            Modifier.clip(RoundedCornerShape(50))
                                .background(palette.background.copy(alpha = 0.85f))
                                .border(1.dp, palette.secondary.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                    )
                }

                // Historical Fact Box
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.surfaceContainerLow.copy(alpha = 0.88f))
                            .border(1.dp, palette.outlineVariant, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Интересный факт",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = palette.onSurface,
                        )
                    }
                    Text(
                        text = "«${content.historicalFact}»",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = palette.tertiary,
                        lineHeight = 21.sp,
                    )
                    Box(
                        modifier =
                            Modifier.fillMaxWidth()
                                .height(1.dp)
                                .background(palette.outlineVariant.copy(alpha = 0.6f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = content.historicalEra,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.outline,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Park,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(15.dp),
                            )
                            Icon(
                                imageVector = Icons.Filled.AcUnit,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }

                // Claim Reward & Complete Day CTA
                Box(
                    modifier =
                        Modifier.fillMaxWidth()
                            .height(54.dp)
                            .shadow(14.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isClaimed) {
                                    Brush.horizontalGradient(listOf(palette.pineRich, palette.pineMid))
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(palette.primaryContainer, palette.primary, palette.primaryContainer)
                                    )
                                }
                            )
                            .border(2.dp, palette.secondary, RoundedCornerShape(14.dp))
                            .clickable {
                                if (!isCorrectSelected) {
                                    onSubmitAnswer(content.day, content.correctOptionIndex)
                                    localSelectedIndex = content.correctOptionIndex
                                }
                                onClaimAndCompleteDay(content.day)
                            }
                            .testTag("quiz_claim_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isClaimed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = if (isClaimed) palette.secondary else palette.onSecondaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text =
                                if (isClaimed) "Награда сохранена"
                                else "Завершить день и забрать награду",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isClaimed) palette.onSurface else palette.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

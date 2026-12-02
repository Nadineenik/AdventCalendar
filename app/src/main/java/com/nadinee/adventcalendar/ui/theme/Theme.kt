package com.nadinee.adventcalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

val LocalAdventPalette = staticCompositionLocalOf { CozyClassicPalette }

val AdventShapes =
    Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(24.dp),
    )

@Composable
fun AdventCalendarTheme(
    themeMode: AdventThemeMode = AdventThemeMode.COZY_CLASSIC,
    content: @Composable () -> Unit,
) {
    val palette =
        when (themeMode) {
            AdventThemeMode.COZY_CLASSIC -> CozyClassicPalette
            AdventThemeMode.NORDIC_WINTER -> NordicWinterPalette
            AdventThemeMode.GOLDEN_NIGHT -> GoldenNightPalette
        }

    val colorScheme =
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.onPrimaryContainer,
            secondary = palette.secondary,
            onSecondary = palette.onSecondary,
            secondaryContainer = palette.secondaryContainer,
            onSecondaryContainer = palette.onSecondaryContainer,
            tertiary = palette.tertiary,
            onTertiary = palette.onTertiary,
            tertiaryContainer = palette.tertiaryContainer,
            onTertiaryContainer = palette.onSurface,
            background = palette.background,
            onBackground = palette.onSurface,
            surface = palette.background,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceContainerHighest,
            onSurfaceVariant = palette.onSurfaceVariant,
            outline = palette.outline,
            outlineVariant = palette.outlineVariant,
            surfaceContainerLowest = palette.surfaceContainerLowest,
            surfaceContainerLow = palette.surfaceContainerLow,
            surfaceContainer = palette.surfaceContainer,
            surfaceContainerHigh = palette.surfaceContainerHigh,
            surfaceContainerHighest = palette.surfaceContainerHighest,
        )

    CompositionLocalProvider(LocalAdventPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AdventTypography,
            shapes = AdventShapes,
            content = content,
        )
    }
}

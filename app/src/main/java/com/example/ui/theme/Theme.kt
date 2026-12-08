package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class SafeenaExtendedColors(
    val headerGreen: Color,
    val goldAccent: Color,
    val goldBorder: Color,
    val readingPaper: Color,
    val readingInk: Color,
    val readingMutedInk: Color,
    val softBannerBg: Color
)

val LocalSafeenaColors = staticCompositionLocalOf {
    SafeenaExtendedColors(
        headerGreen = EmeraldDeep,
        goldAccent = GoldAntique,
        goldBorder = BorderGoldLight,
        readingPaper = CreamSurface,
        readingInk = InkPrimary,
        readingMutedInk = InkSecondary,
        softBannerBg = CreamVariant
    )
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun SafeenatUlQuranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    primaryGreenColor: Color = EmeraldDeep,
    goldAccentColor: Color = GoldAntique,
    content: @Composable () -> Unit
) {
    val lightScheme = lightColorScheme(
        primary = primaryGreenColor,
        onPrimary = Color.White,
        primaryContainer = CreamVariant,
        onPrimaryContainer = primaryGreenColor,
        secondary = goldAccentColor,
        onSecondary = InkPrimary,
        secondaryContainer = GoldSoft,
        onSecondaryContainer = InkPrimary,
        tertiary = EmeraldSoft,
        onTertiary = Color.White,
        background = CreamBackground,
        onBackground = InkPrimary,
        surface = CreamSurface,
        onSurface = InkPrimary,
        surfaceVariant = CreamVariant,
        onSurfaceVariant = InkSecondary,
        outline = goldAccentColor.copy(alpha = 0.45f),
        outlineVariant = goldAccentColor.copy(alpha = 0.22f),
        error = ErrorCrimson,
        onError = Color.White
    )

    val darkScheme = darkColorScheme(
        primary = goldAccentColor,
        onPrimary = EmeraldNight,
        primaryContainer = EmeraldNightCard,
        onPrimaryContainer = IvoryText,
        secondary = goldAccentColor,
        onSecondary = EmeraldNight,
        secondaryContainer = EmeraldRich,
        onSecondaryContainer = GoldSoft,
        tertiary = EmeraldSoft,
        onTertiary = IvoryText,
        background = EmeraldNight,
        onBackground = IvoryText,
        surface = EmeraldNightSurface,
        onSurface = IvoryText,
        surfaceVariant = EmeraldNightCard,
        onSurfaceVariant = SageMutedText,
        outline = goldAccentColor.copy(alpha = 0.50f),
        outlineVariant = goldAccentColor.copy(alpha = 0.25f),
        error = ErrorCoral,
        onError = EmeraldNight
    )

    val extendedColors = if (darkTheme) {
        SafeenaExtendedColors(
            headerGreen = EmeraldNightSurface,
            goldAccent = goldAccentColor,
            goldBorder = goldAccentColor.copy(alpha = 0.45f),
            readingPaper = EmeraldNightSurface,
            readingInk = IvoryText,
            readingMutedInk = SageMutedText,
            softBannerBg = EmeraldNightCard
        )
    } else {
        SafeenaExtendedColors(
            headerGreen = primaryGreenColor,
            goldAccent = goldAccentColor,
            goldBorder = goldAccentColor.copy(alpha = 0.40f),
            readingPaper = CreamSurface,
            readingInk = InkPrimary,
            readingMutedInk = InkSecondary,
            softBannerBg = CreamVariant
        )
    }

    CompositionLocalProvider(LocalSafeenaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) darkScheme else lightScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

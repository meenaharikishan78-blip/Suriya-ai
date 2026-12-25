package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SuryaDarkColorScheme = darkColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color(0xFF1A0F00),
    primaryContainer = SaffronContainerDark,
    onPrimaryContainer = SolarAmber,
    secondary = SaffronGold,
    onSecondary = Color(0xFF1E1302),
    secondaryContainer = Color(0xFF262018),
    onSecondaryContainer = SolarAmber,
    tertiary = SolarAmber,
    onTertiary = Color(0xFF221600),
    background = ObsidianBg,
    onBackground = TextWarmWhite,
    surface = ObsidianSurface,
    onSurface = TextWarmWhite,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondarySlate,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ObsidianCard,
    surfaceContainerHighest = Color(0xFF212B3A),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineBright,
    error = ErrorSoftRed,
    onError = Color(0xFF3E0A08),
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorSoftRed,
)

private val SuryaLightColorScheme = lightColorScheme(
    primary = DeepSaffron,
    onPrimary = Color.White,
    primaryContainer = SaffronContainerLight,
    onPrimaryContainer = Color(0xFF3B1E00),
    secondary = SaffronPrimary,
    onSecondary = Color(0xFF1E1302),
    background = WarmIvoryBg,
    onBackground = WarmInk,
    surface = WarmIvorySurface,
    onSurface = WarmInk,
    surfaceVariant = WarmIvoryVariant,
    onSurfaceVariant = WarmInkMuted,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
)

val SuryaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SuryaAITheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SuryaDarkColorScheme else SuryaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SuryaTypography,
        shapes = SuryaShapes,
        content = content,
    )
}

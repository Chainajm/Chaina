package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StadiumDarkColorScheme = darkColorScheme(
    primary = PitchEmerald,
    onPrimary = ObsidianBg,
    primaryContainer = PitchEmeraldContainer,
    onPrimaryContainer = PitchEmerald,
    secondary = TrophyGold,
    onSecondary = ObsidianBg,
    secondaryContainer = TrophyGoldContainer,
    onSecondaryContainer = TrophyGold,
    tertiary = BroadcastCyan,
    onTertiary = ObsidianBg,
    tertiaryContainer = BroadcastCyanContainer,
    onTertiaryContainer = BroadcastCyan,
    background = ObsidianBg,
    onBackground = FloodlightWhite,
    surface = StadiumSurface,
    onSurface = FloodlightWhite,
    surfaceVariant = StadiumSurfaceElevated,
    onSurfaceVariant = MistGrey,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = StadiumSurface,
    surfaceContainer = StadiumSurfaceElevated,
    surfaceContainerHigh = StadiumSurfaceHigh,
    surfaceContainerHighest = StadiumBorder,
    outline = StadiumBorder,
    outlineVariant = DimSlate,
    error = CardCrimson,
    onError = FloodlightWhite,
    errorContainer = CardCrimsonContainer,
    onErrorContainer = CardCrimson,
)

private val StadiumShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ChainaFootballTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = StadiumDarkColorScheme,
        typography = Typography,
        shapes = StadiumShapes,
        content = content,
    )
}

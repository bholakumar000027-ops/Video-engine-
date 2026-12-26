package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorElevatedHighest = androidx.compose.ui.graphics.Color(0xFF282842)

private val VideoEngineDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = TextPrimary,
    primaryContainer = ElectricVioletDim,
    onPrimaryContainer = TextPrimary,
    secondary = NeonCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = NeonCyanDim,
    onSecondaryContainer = TextPrimary,
    tertiary = TrackTextColor,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = StudioBg,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = StudioBg,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardSurfaceElevated,
    surfaceContainerHighest = ColorElevatedHighest,
    outline = GlassBorder,
    outlineVariant = HairlineDivider,
    error = StatusError,
    onError = TextPrimary,
)

val VideoEngineShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VideoEngineTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = VideoEngineDarkColorScheme,
        typography = VideoEngineTypography,
        shapes = VideoEngineShapes,
        content = content,
    )
}

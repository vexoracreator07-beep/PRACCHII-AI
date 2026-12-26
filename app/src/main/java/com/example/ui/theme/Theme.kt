package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PracchiiDarkColorScheme = darkColorScheme(
    primary = OrchidPink,
    onPrimary = FrostWhite,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = SoftBlush,
    secondary = AmethystViolet,
    onSecondary = FrostWhite,
    secondaryContainer = VelvetSurfaceHigh,
    onSecondaryContainer = LavenderMist,
    tertiary = OnlineEmerald,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = FrostWhite,
    surface = DeepMidnight,
    onSurface = FrostWhite,
    surfaceVariant = VelvetSurface,
    onSurfaceVariant = SoftLilacText,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = DeepMidnight,
    surfaceContainer = RoyalPlum,
    surfaceContainerHigh = VelvetSurface,
    surfaceContainerHighest = VelvetSurfaceHigh,
    outline = CardBorderGlow,
    outlineVariant = ColorTokens.OutlineSubtle,
    error = ErrorRose,
    onError = ObsidianVoid,
    errorContainer = ErrorContainerDark,
    onErrorContainer = SoftBlush
)

private object ColorTokens {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF53133D)
    val OutlineSubtle = androidx.compose.ui.graphics.Color(0x26A855F7)
}

val PracchiiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun PracchiiAiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PracchiiDarkColorScheme,
        typography = PracchiiTypography,
        shapes = PracchiiShapes,
        content = content
    )
}

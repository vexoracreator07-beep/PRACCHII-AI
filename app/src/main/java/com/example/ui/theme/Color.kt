package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Obsidian-Purple-Pink futuristic palette for PRACCHII AI
val ObsidianVoid = Color(0xFF090410)
val DeepMidnight = Color(0xFF10071D)
val RoyalPlum = Color(0xFF1D0D33)
val VelvetSurface = Color(0xFF23113D)
val VelvetSurfaceHigh = Color(0xFF2E174E)
val CardBorderGlow = Color(0x44C084FC)

val OrchidPink = Color(0xFFEC4899)
val RoseGlow = Color(0xFFF472B6)
val SoftBlush = Color(0xFFFBCFE8)
val AmethystViolet = Color(0xFF8B5CF6)
val ElectricIris = Color(0xFFA855F7)
val LavenderMist = Color(0xFFC4B5FD)
val FrostWhite = Color(0xFFF7F2FF)
val SoftLilacText = Color(0xFFBBA8D9)

val OnlineEmerald = Color(0xFF34D399)
val WarningAmber = Color(0xFFFBBF24)
val ErrorRose = Color(0xFFFB7185)
val ErrorContainerDark = Color(0xFF4C0D22)

// Signature gradients used across cards, buttons, and aura rings
val PracchiiPrimaryGradient = Brush.linearGradient(
    colors = listOf(OrchidPink, ElectricIris, AmethystViolet)
)

val PracchiiAccentGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFEC4899), Color(0xFF9333EA))
)

val PracchiiBackdropGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF160829),
        Color(0xFF0B0415),
        Color(0xFF07020D)
    )
)

val PracchiiCardGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xD924113E),
        Color(0xD9160A28)
    )
)

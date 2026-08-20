package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// AIvanta Brand & Royal Cyber Palette
val AIvantaBlue = Color(0xFF00D2FF)
val AIvantaRoyalBlue = Color(0xFF2563EB)
val AIvantaCyan = Color(0xFF06B6D4)
val AIvantaPurple = Color(0xFF8B5CF6)
val AIvantaViolet = Color(0xFF7C3AED)
val AIvantaMagenta = Color(0xFFEC4899)
val AIvantaCrownSilver = Color(0xFFE0E7FF)
val AIvantaGlow = Color(0xFF38BDF8)
val AIvantaEmerald = Color(0xFF10B981)
val AIvantaAmber = Color(0xFFF59E0B)

// Dark Surfaces & Backgrounds
val AIvantaBackground = Color(0xFF070914)
val AIvantaSurface = Color(0xFF0E1326)
val AIvantaSurfaceCard = Color(0xFF141C36)
val AIvantaSurfaceElevated = Color(0xFF1C274A)
val AIvantaBorder = Color(0xFF233258)
val AIvantaBorderGlow = Color(0x6600D2FF)

// Compatibility Aliases for Punsu
val PunsuPurple = AIvantaPurple
val PunsuViolet = AIvantaViolet
val PunsuDeepPurple = Color(0xFF5B21B6)
val PunsuCyan = AIvantaCyan
val PunsuSky = AIvantaBlue
val PunsuMagenta = AIvantaMagenta
val PunsuPink = Color(0xFFF43F5E)
val PunsuEmerald = AIvantaEmerald
val PunsuAmber = AIvantaAmber

val PunsuBackground = AIvantaBackground
val PunsuSurface = AIvantaSurface
val PunsuSurfaceCard = AIvantaSurfaceCard
val PunsuSurfaceElevated = AIvantaSurfaceElevated
val PunsuBorder = AIvantaBorder
val PunsuBorderGlow = AIvantaBorderGlow

// Message Bubbles
val UserBubbleColor = Color(0xFF1E2958)
val AiBubbleColor = Color(0xFF10172E)
val AiCodeBg = Color(0xFF090D1C)

// Text Colors
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

// Gradients
val AIvantaBrandGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF00E5FF),
        Color(0xFF3B82F6),
        Color(0xFFA855F7)
    )
)

val AIvantaRoyalGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF00F2FE),
        Color(0xFF4FACFE),
        Color(0xFF000851)
    )
)

val PunsuBrandGradient = AIvantaBrandGradient
val PunsuPurpleGradient = AIvantaRoyalGradient

val CardGlowGradient = Brush.radialGradient(
    colors = listOf(
        Color(0x3300D2FF),
        Color(0x000E1326)
    )
)


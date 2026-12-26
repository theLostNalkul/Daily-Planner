package com.momentum.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Exact Dual Polarity Color Token System:
 * "Architectural Daybook meets Chronometer"
 *
 * Strictly zero purple/indigo gradients, zero raw #FFFFFF / #000000 slabs,
 * and >= 4.5:1 WCAG AA contrast for all body/caption ink tokens.
 */
@Immutable
data class DaybookColors(
    val isDark: Boolean,
    val bgCanvas: Color,
    val bgSurface1: Color,
    val bgSurface2: Color,
    val borderHairline: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accentSignal: Color,
    val accentSage: Color,
    val accentSlate: Color,
    val accentOchre: Color,
    val inkOnAccent: Color,
)

val DaybookLightColors = DaybookColors(
    isDark = false,
    bgCanvas = Color(0xFFF5F2EB),      // Warm Linen
    bgSurface1 = Color(0xFFECE8DE),    // Pressed Paper
    bgSurface2 = Color(0xFFE3DEC8),    // Archival Buff
    borderHairline = Color(0xFFD7D1C3),
    inkPrimary = Color(0xFF161614),
    inkSecondary = Color(0xFF5E5C56),
    inkMuted = Color(0xFF6D6A62),      // >= 4.5:1 against Warm Linen
    accentSignal = Color(0xFFBF3B1B),  // Signal Vermilion
    accentSage = Color(0xFF2E6A4E),    // Botanical Ink
    accentSlate = Color(0xFF2B506E),   // Blueprint Slate
    accentOchre = Color(0xFF9A6B1A),   // Drafting Ochre
    inkOnAccent = Color(0xFFF5F2EB),
)

val GraphiteDarkColors = DaybookColors(
    isDark = true,
    bgCanvas = Color(0xFF111110),      // Carbon Ink
    bgSurface1 = Color(0xFF181816),    // Matte Graphite
    bgSurface2 = Color(0xFF22221F),    // Slate Charcoal
    borderHairline = Color(0xFF2B2A26),
    inkPrimary = Color(0xFFEDE9DF),
    inkSecondary = Color(0xFF9C988E),
    inkMuted = Color(0xFF89857C),      // >= 4.5:1 against Carbon Ink
    accentSignal = Color(0xFFE85D38),  // Ember Orange
    accentSage = Color(0xFF5DA57D),    // Muted Sage
    accentSlate = Color(0xFF6EA3C9),   // Drafting Blue
    accentOchre = Color(0xFFD4A34A),   // Warm Brass
    inkOnAccent = Color(0xFF161614),
)

val DarkNightColors = DaybookColors(
    isDark = true,
    bgCanvas = Color(0xFF040404),      // Obsidian OLED Black
    bgSurface1 = Color(0xFF0D0D0D),    // Deep Night Surface
    bgSurface2 = Color(0xFF161616),    // Elevated Charcoal
    borderHairline = Color(0xFF232322),
    inkPrimary = Color(0xFFF2EFE9),
    inkSecondary = Color(0xFFA09C92),
    inkMuted = Color(0xFF8B877E),
    accentSignal = Color(0xFFE85D38),  // Editable secondary color
    accentSage = Color(0xFF5DA57D),
    accentSlate = Color(0xFF6EA3C9),
    accentOchre = Color(0xFFD4A34A),
    inkOnAccent = Color(0xFF111110),
)

fun parseHexColor(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    val cleaned = hex.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    return runCatching {
        Color(android.graphics.Color.parseColor("#$cleaned"))
    }.getOrNull()
}

val LocalDaybookColors = staticCompositionLocalOf { DaybookLightColors }

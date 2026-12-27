package com.momentum.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Modern dual-polarity color token system with true OLED black support
 * and frosted-glass surface tokens.
 *
 * Keeps high WCAG AA contrast across Light, Dark, and OLED Black modes,
 * with zero hardcoded orange/editorial-serif defaults.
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
    val accentSignal: Color,   // Primary interactive accent (user-customizable)
    val accentSage: Color,     // Success / completed / habits
    val accentSlate: Color,    // Hydration / info
    val accentOchre: Color,    // Study / academics / streak highlight
    val accentDanger: Color = Color(0xFFFB7185),
    val inkOnAccent: Color,
    val glassSurface: Color = bgSurface1.copy(alpha = 0.80f),
    val glassBorder: Color = borderHairline.copy(alpha = 0.70f),
    val glassHighlight: Color = Color.White.copy(alpha = if (isDark) 0.08f else 0.65f),
)

val DaybookLightColors = DaybookColors(
    isDark = false,
    bgCanvas = Color(0xFFFAFAFA),       // Pure minimal light canvas
    bgSurface1 = Color(0xFFFFFFFF),     // Pure white card
    bgSurface2 = Color(0xFFF0F0F0),     // Subtle surface tint
    borderHairline = Color(0xFFE0E0E0),
    inkPrimary = Color(0xFF000000),     // Pure black ink
    inkSecondary = Color(0xFF555555),   // Monotone gray
    inkMuted = Color(0xFF888888),
    accentSignal = Color(0xFF000000),   // Nothing monochromatic accent (Black)
    accentSage = Color(0xFF333333),     // Neutral dark gray
    accentSlate = Color(0xFF444444),
    accentOchre = Color(0xFF222222),
    accentDanger = Color(0xFF000000),
    inkOnAccent = Color(0xFFFFFFFF),
    glassSurface = Color(0xEEFFFFFF),   // Clean frosted white glass
    glassBorder = Color(0x33000000),
    glassHighlight = Color(0x11000000),
)

val GraphiteDarkColors = DaybookColors(
    isDark = true,
    bgCanvas = Color(0xFF161618),       // Distinct matte charcoal (clearly separate from OLED black)
    bgSurface1 = Color(0xFF202024),     // Elevated graphite card
    bgSurface2 = Color(0xFF2B2B31),     // Interactive surface
    borderHairline = Color(0xFF36363E), // Crisp neutral hairline
    inkPrimary = Color(0xFFF5F5F7),     // Clean white ink
    inkSecondary = Color(0xFFA8A8B0),   // Readable monochrome secondary
    inkMuted = Color(0xFF7E7E86),
    accentSignal = Color(0xFFFFFFFF),   // Monochromatic accent (White)
    accentSage = Color(0xFFD0D0D4),
    accentSlate = Color(0xFFDFDFE3),
    accentOchre = Color(0xFFEEEEF2),
    accentDanger = Color(0xFFFFFFFF),
    inkOnAccent = Color(0xFF141416),
    glassSurface = Color(0xDC222227),   // Frosted charcoal glass
    glassBorder = Color(0x36FFFFFF),
    glassHighlight = Color(0x1EFFFFFF),
)

val DarkNightColors = DaybookColors(
    isDark = true,
    bgCanvas = Color(0xFF000000),       // True OLED pixel-off black
    bgSurface1 = Color(0xFF080808),     // Near-black elevated card
    bgSurface2 = Color(0xFF121212),     // Subtle interactive surface
    borderHairline = Color(0xFF1F1F1F),
    inkPrimary = Color(0xFFFFFFFF),
    inkSecondary = Color(0xFF949494),
    inkMuted = Color(0xFF6B6B6B),
    accentSignal = Color(0xFFFFFFFF),   // Monochromatic accent (White)
    accentSage = Color(0xFFCCCCCC),
    accentSlate = Color(0xFFDDDDDD),
    accentOchre = Color(0xFFEEEEEE),
    accentDanger = Color(0xFFFFFFFF),
    inkOnAccent = Color(0xFF000000),
    glassSurface = Color(0xE80A0A0A),   // Frosted OLED glass
    glassBorder = Color(0x33FFFFFF),
    glassHighlight = Color(0x18FFFFFF),
)

fun parseHexColor(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    val cleaned = hex.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    return runCatching {
        Color(android.graphics.Color.parseColor("#$cleaned"))
    }.getOrNull()
}

fun contrastInkFor(background: Color): Color {
    val luminance = 0.2126f * background.red + 0.7152f * background.green + 0.0722f * background.blue
    return if (luminance > 0.58f) Color(0xFF0B1120) else Color(0xFFFFFFFF)
}

val LocalDaybookColors = staticCompositionLocalOf { DaybookLightColors }

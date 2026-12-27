package com.momentum.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.theme.DaybookTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight, draw-phase-only atmospheric halftone dot-wave backdrop.
 *
 * Keeps the upper canvas pure (including true #000000 on OLED Black) while a
 * slow-drifting ambient glow and halftone dot wave breathe gently along the
 * bottom edge — inspired by modern editorial dark interfaces.
 */
@Composable
fun AmbientHalftoneBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    completionProgress: Float = 0f,
) {
    val colors = DaybookTheme.colors
    val isDark = colors.isDark
    val isMonochrome =
        colors.accentSignal.red == colors.accentSignal.green &&
            colors.accentSignal.green == colors.accentSignal.blue
    val doneBlend = completionProgress.coerceIn(0f, 1f)
    val isDayComplete = doneBlend >= 0.995f

    // In default monochrome mode, use refined cobalt/teal mist that gently warms
    // into serene emerald as daily progress reaches 100%.
    val basePrimary = when {
        !isMonochrome -> colors.accentSignal
        isDark -> Color(0xFF1D4E89)
        else -> Color(0xFF64748B)
    }
    val baseSecondary = when {
        !isMonochrome -> Color(
            red = (colors.accentSignal.red * 0.65f + 0.12f).coerceIn(0f, 1f),
            green = (colors.accentSignal.green * 0.65f + 0.24f).coerceIn(0f, 1f),
            blue = (colors.accentSignal.blue * 0.65f + 0.35f).coerceIn(0f, 1f),
        )
        isDark -> Color(0xFF164E63)
        else -> Color(0xFF94A3B8)
    }
    val completeEmerald = if (isDark) Color(0xFF10B981) else Color(0xFF059669)
    val completeTeal = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val moodWeight = if (isDayComplete) 0.58f else doneBlend * 0.22f

    val primaryGlow = lerpColor(basePrimary, completeEmerald, moodWeight)
    val secondaryGlow = lerpColor(baseSecondary, completeTeal, moodWeight)
    val dotTint = lerpColor(
        when {
            !isMonochrome -> colors.accentSignal
            isDark -> Color(0xFF9CC5F5)
            else -> Color(0xFF334155)
        },
        if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857),
        moodWeight,
    )

    val transition = rememberInfiniteTransition(label = "halftoneBackdrop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "halftonePhase",
    )

    val safeIntensity = (intensity + if (isDayComplete) 0.16f else doneBlend * 0.06f).coerceIn(0.15f, 1.2f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Solid base canvas (preserves pure #000000 pixel-off OLED black above the horizon)
        drawRect(color = colors.bgCanvas)

        // Drifting dual radial glow blobs anchored cleanly near the bottom edge
        val driftX1 = sin(phase) * w * 0.08f
        val driftY1 = cos(phase * 0.5f) * h * 0.02f
        val glowAlpha1 = (if (isDark) 0.34f else 0.11f) * safeIntensity
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryGlow.copy(alpha = glowAlpha1),
                    primaryGlow.copy(alpha = glowAlpha1 * 0.38f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.56f + driftX1, h * 0.96f + driftY1),
                radius = w * 0.92f,
            ),
            radius = w * 0.92f,
            center = Offset(w * 0.56f + driftX1, h * 0.96f + driftY1),
        )

        val driftX2 = cos(phase) * w * 0.09f
        val glowAlpha2 = (if (isDark) 0.24f else 0.08f) * safeIntensity
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryGlow.copy(alpha = glowAlpha2),
                    Color.Transparent,
                ),
                center = Offset(w * 0.18f + driftX2, h * 1.02f),
                radius = w * 0.78f,
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.18f + driftX2, h * 1.02f),
        )

        // Subtle animated halftone dot-wave grid across the lower band
        val spacingPx = 14.dp.toPx()
        val maxDotRadius = 2.05.dp.toPx()
        val startY = h * 0.50f
        val bandHeight = (h - startY).coerceAtLeast(1f)
        val cols = (w / spacingPx).toInt() + 1
        val rows = (bandHeight / spacingPx).toInt() + 1
        val baseDotAlpha = (if (isDark) 0.42f else 0.22f) * safeIntensity

        for (r in 0 until rows) {
            val y = startY + r * spacingPx
            val vNorm = (y - startY) / bandHeight // 0 at horizon -> 1 at bottom edge
            // Smooth vertical envelope peaking near bottom-middle
            val verticalFade = vNorm * vNorm * (1f - 0.15f * vNorm)
            if (verticalFade <= 0.01f) continue

            val rowOffsetX = if (r % 2 == 1) spacingPx * 0.5f else 0f

            for (c in 0 until cols) {
                val x = c * spacingPx + rowOffsetX
                val uNorm = x / w

                // Layered slow wave interference creating organic halftone "hills"
                val wave1 = sin(uNorm * 5.2f + phase) * 0.5f + 0.5f
                val wave2 = cos((uNorm * 3.1f - vNorm * 4.4f) - phase) * 0.5f + 0.5f
                val ridge = sin(vNorm * 6.5f - uNorm * 2.4f + phase * 1.0f) * 0.5f + 0.5f
                val energy = (wave1 * 0.45f + wave2 * 0.35f + ridge * 0.20f) * verticalFade

                if (energy < 0.08f) continue

                val radius = maxDotRadius * (0.28f + energy * 0.78f)
                val alpha = (baseDotAlpha * energy).coerceIn(0f, 0.55f)
                drawCircle(
                    color = dotTint.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y),
                )
            }
        }
    }
}

private fun lerpColor(start: Color, stop: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (stop.red - start.red) * t,
        green = start.green + (stop.green - start.green) * t,
        blue = start.blue + (stop.blue - start.blue) * t,
        alpha = start.alpha + (stop.alpha - start.alpha) * t,
    )
}

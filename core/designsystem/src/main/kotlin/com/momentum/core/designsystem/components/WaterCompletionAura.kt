package com.momentum.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/**
 * Reusable Gemini-style luminous aura sweep along a card's edges from right → left,
 * accompanied by a subtle interior shimmer, then fading cleanly back to normal.
 *
 * Guarded by [consumedCount] so scrolling off/on screen inside a LazyColumn never replays.
 */
@Composable
fun CompletionPulseAuraBox(
    triggerCount: Int,
    consumedCount: Int,
    onAuraStarted: (Int) -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    durationMillis: Int = 1_500,
    auraCore: Color = Color(0xFF34D399),
    auraDeep: Color = Color(0xFF059669),
    auraHighlight: Color = Color(0xFFA7F3D0),
    auraTeal: Color = Color(0xFF2DD4BF),
    showSparkles: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val sweep = remember { Animatable(0f) }

    LaunchedEffect(triggerCount) {
        if (triggerCount > consumedCount) {
            onAuraStarted(triggerCount)
            sweep.snapTo(0f)
            sweep.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
            )
            sweep.snapTo(0f)
        }
    }

    Box(
        modifier = modifier.drawWithContent {
            drawContent()

            val t = sweep.value
            if (t <= 0.001f || t >= 0.999f) return@drawWithContent

            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@drawWithContent

            val envelope = sin(t * Math.PI).toFloat().coerceIn(0f, 1f)
            val cornerPx = cornerRadius.toPx()

            val headX = w * (1.25f - 1.50f * t)
            val bandHalfW = w * 0.42f

            // 1. Subtle interior shimmer sweeping right -> left
            val washBrush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    auraTeal.copy(alpha = 0.09f * envelope),
                    auraCore.copy(alpha = 0.22f * envelope),
                    auraHighlight.copy(alpha = 0.16f * envelope),
                    Color.Transparent,
                ),
                start = Offset(headX - bandHalfW, h * 0.5f),
                end = Offset(headX + bandHalfW, h * 0.5f),
            )
            drawRoundRect(
                brush = washBrush,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
            )

            // 2. Soft diffused outer aura glow along the full perimeter
            val perimeterBaseBrush = Brush.horizontalGradient(
                colors = listOf(
                    auraTeal.copy(alpha = 0.30f * envelope),
                    auraCore.copy(alpha = 0.46f * envelope),
                    auraDeep.copy(alpha = 0.36f * envelope),
                ),
            )
            drawRoundRect(
                brush = perimeterBaseBrush,
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
                style = Stroke(width = 6.5.dp.toPx()),
            )

            // 3. Vibrant sweeping Gemini-style edge glow travelling right -> left
            val edgeSweepBrush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    auraDeep.copy(alpha = 0.72f * envelope),
                    auraCore.copy(alpha = 0.95f * envelope),
                    auraHighlight.copy(alpha = 1.00f * envelope),
                    auraTeal.copy(alpha = 0.80f * envelope),
                    Color.Transparent,
                ),
                start = Offset(headX - bandHalfW * 0.95f, 0f),
                end = Offset(headX + bandHalfW * 0.95f, h),
            )
            drawRoundRect(
                brush = edgeSweepBrush,
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
                style = Stroke(width = 3.2.dp.toPx()),
            )

            // 4. Crisp inner specular rim spark
            drawRoundRect(
                brush = edgeSweepBrush,
                topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                size = Size(w - 1.dp.toPx(), h - 1.dp.toPx()),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
                style = Stroke(width = 1.5.dp.toPx()),
            )

            // 5. Optional subtle halftone sparkle dots blooming outward on hero 100% completion
            if (showSparkles) {
                val sparkCount = 12
                val cx = w * 0.22f
                val cy = h * 0.5f
                val maxR = minOf(w, h) * 0.62f
                val rNow = maxR * (0.35f + 0.65f * t)
                val dotAlpha = (1f - t) * 0.9f
                for (i in 0 until sparkCount) {
                    val angle = (i.toDouble() / sparkCount) * 2.0 * Math.PI
                    val px = cx + kotlin.math.cos(angle).toFloat() * rNow
                    val py = cy + kotlin.math.sin(angle).toFloat() * rNow
                    val rad = (if (i % 2 == 0) 3.2.dp else 2.0.dp).toPx() * (1f - 0.5f * t)
                    drawCircle(
                        color = (if (i % 2 == 0) auraHighlight else auraCore).copy(alpha = dotAlpha),
                        radius = rad,
                        center = Offset(px, py),
                    )
                }
            }
        },
        content = content,
    )
}

@Composable
fun WaterCompletionAuraBox(
    triggerCount: Int,
    consumedCount: Int,
    onAuraStarted: (Int) -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit,
) = CompletionPulseAuraBox(
    triggerCount = triggerCount,
    consumedCount = consumedCount,
    onAuraStarted = onAuraStarted,
    modifier = modifier,
    cornerRadius = cornerRadius,
    durationMillis = 1_500,
    content = content,
)

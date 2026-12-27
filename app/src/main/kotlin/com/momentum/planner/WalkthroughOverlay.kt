package com.momentum.planner

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.model.FocusModule
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class SpotlightRegistry {
    private val targets = mutableStateMapOf<String, Rect>()

    fun register(key: String, bounds: Rect) {
        targets[key] = bounds
    }

    fun get(key: String): Rect? = targets[key]
}

val LocalSpotlightRegistry = staticCompositionLocalOf { SpotlightRegistry() }

fun Modifier.spotlightTarget(key: String): Modifier = composed {
    val registry = LocalSpotlightRegistry.current
    onGloballyPositioned { coords ->
        val bounds = coords.boundsInRoot()
        if (bounds.width > 0f && bounds.height > 0f) {
            registry.register(key, bounds)
        }
    }
}

private data class WalkthroughStep(
    val targetKey: String,
    val icon: ImageVector,
    val title: String,
    val body: String,
    val route: MomentumRoute,
)

private fun buildWalkthroughSteps(enabledModules: Set<FocusModule>): List<WalkthroughStep> {
    val steps = mutableListOf(
        WalkthroughStep(
            targetKey = "nav_tab_Dashboard",
            icon = Icons.Outlined.Home,
            title = "Start in Today",
            body = "Your calm daily overview — see what’s due, check things off, and stay on track without clutter.",
            route = MomentumRoute.Dashboard,
        ),
    )

    if (FocusModule.TASKS in enabledModules) {
        steps += WalkthroughStep(
            targetKey = "nav_tab_Tasks",
            icon = Icons.Outlined.CheckBox,
            title = "Tasks & routines",
            body = "Plan one-off or recurring tasks. Completing today never alters future occurrences.",
            route = MomentumRoute.Dashboard,
        )
    }

    if (FocusModule.HABITS in enabledModules ||
        FocusModule.HYDRATION in enabledModules ||
        FocusModule.WORKOUTS in enabledModules
    ) {
        steps += WalkthroughStep(
            targetKey = "nav_tab_Health",
            icon = Icons.Outlined.FavoriteBorder,
            title = "Habits & hydration",
            body = "Log water, daily check-ins, and sessions right here to build steady streaks.",
            route = MomentumRoute.Dashboard,
        )
    }

    steps += WalkthroughStep(
        targetKey = "top_more",
        icon = Icons.Outlined.Tune,
        title = "Menu, themes & setup",
        body = "Find Weekly Reports, OLED Black mode, custom accent colors, backups, and your module switches here.",
        route = MomentumRoute.Dashboard,
    )

    return steps
}

@Composable
fun WalkthroughOverlay(
    enabledModules: Set<FocusModule>,
    onNavigateTo: (MomentumRoute) -> Unit,
    onFinish: () -> Unit,
) {
    val registry = LocalSpotlightRegistry.current
    val steps = remember(enabledModules) { buildWalkthroughSteps(enabledModules) }
    var stepIndex by remember { mutableIntStateOf(0) }
    val safeIndex = stepIndex.coerceIn(0, steps.lastIndex)
    val step = steps[safeIndex]
    val accent = DaybookTheme.colors.accentSignal

    LaunchedEffect(safeIndex) {
        if (safeIndex > 0) {
            onNavigateTo(step.route)
        }
    }

    val rawTarget = registry.get(step.targetKey)
    val density = LocalDensity.current
    val padPx = with(density) { 8.dp.toPx() }
    val cornerPx = with(density) { 18.dp.toPx() }

    val targetRect = rawTarget?.let {
        Rect(
            left = it.left - padPx,
            top = it.top - padPx,
            right = it.right + padPx,
            bottom = it.bottom + padPx,
        )
    }

    // Reusable paths to avoid per-frame allocations during animation
    val shaftPath = remember { Path() }
    val headPath = remember { Path() }

    // Draw-phase Animatables — read ONLY inside Canvas & graphicsLayer (zero recomposition!)
    val spotlightAnim = remember { Animatable(Rect.Zero, Rect.VectorConverter) }
    val cardTopAnim = remember { Animatable(0f) }
    val arrowAlphaAnim = remember { Animatable(0f) }
    var hasInitializedPositions by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = true, onClick = {}),
    ) {
        val screenW = with(density) { maxWidth.toPx() }
        val screenH = with(density) { maxHeight.toPx() }

        val cardHorizontalMargin = 20.dp
        val cardWidthPx = (screenW - with(density) { cardHorizontalMargin.toPx() * 2 }).coerceAtLeast(100f)
        val defaultCardHeightPx = with(density) { 216.dp.toPx() }
        var measuredCardHeightPx by remember { mutableFloatStateOf(defaultCardHeightPx) }
        val gapPx = with(density) { 52.dp.toPx() }
        val minTopPx = with(density) { 48.dp.toPx() }
        val maxTopPx = (screenH - measuredCardHeightPx - minTopPx).coerceAtLeast(minTopPx)

        // Compute DESTINATION card position from targetRect (NOT animated rect) so it never flips mid-flight!
        val destInLowerHalf = targetRect != null && targetRect.center.y > screenH * 0.52f
        val destCardTopPx = if (targetRect == null) {
            (screenH - measuredCardHeightPx) / 2f
        } else if (destInLowerHalf) {
            (targetRect.top - gapPx - measuredCardHeightPx).coerceIn(minTopPx, maxTopPx)
        } else {
            (targetRect.bottom + gapPx).coerceIn(minTopPx, maxTopPx)
        }

        // Launch smooth parallel GPU-friendly transitions whenever the step target changes
        LaunchedEffect(targetRect, destCardTopPx) {
            if (targetRect == null) return@LaunchedEffect
            val isFirstSnap = !hasInitializedPositions
            val isLongJump = !isFirstSnap && kotlin.math.abs(spotlightAnim.value.center.y - targetRect.center.y) > screenH * 0.25f

            if (isFirstSnap) {
                hasInitializedPositions = true
                spotlightAnim.snapTo(targetRect)
                cardTopAnim.snapTo(destCardTopPx)
                arrowAlphaAnim.animateTo(1f, tween(220))
            } else if (isLongJump) {
                // Hide arrow during large bottom <-> top travel so it doesn't slash across the screen
                launch { arrowAlphaAnim.animateTo(0f, tween(110)) }
                val moveSpotlight = launch {
                    spotlightAnim.animateTo(
                        targetValue = targetRect,
                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                    )
                }
                val moveCard = launch {
                    cardTopAnim.animateTo(
                        targetValue = destCardTopPx,
                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                    )
                }
                moveSpotlight.join()
                moveCard.join()
                arrowAlphaAnim.animateTo(1f, tween(200))
            } else {
                // Short horizontal hop between bottom tabs — crisp spring!
                launch {
                    spotlightAnim.animateTo(
                        targetValue = targetRect,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
                launch {
                    cardTopAnim.animateTo(
                        targetValue = destCardTopPx,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
                launch { arrowAlphaAnim.animateTo(1f, tween(160)) }
            }
        }

        // Dimmed backdrop with real spotlight cutout + accent ring + curved arrow (pure draw phase!)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.72f))

            val rect = spotlightAnim.value
            val hasTarget = rect.width > 4f && rect.height > 4f
            if (!hasTarget) return@Canvas

            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(rect.left, rect.top),
                size = Size(rect.width, rect.height),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
                blendMode = BlendMode.Clear,
            )

            // Clean single spotlight ring around the actual element
            drawRoundRect(
                color = accent,
                topLeft = Offset(rect.left, rect.top),
                size = Size(rect.width, rect.height),
                cornerRadius = CornerRadius(cornerPx, cornerPx),
                style = Stroke(width = 2.dp.toPx()),
            )

            val alpha = arrowAlphaAnim.value
            if (alpha <= 0.01f) return@Canvas

            val currentCardTop = cardTopAnim.value
            val cardIsAbove = (currentCardTop + measuredCardHeightPx * 0.5f) < rect.center.y

            val arrowStartMin = (cardWidthPx * 0.2f).coerceAtMost(screenW * 0.5f)
            val arrowStartMax = (screenW - arrowStartMin).coerceAtLeast(arrowStartMin)
            val arrowStartX = if (cardIsAbove) {
                (rect.center.x + (screenW * 0.5f - rect.center.x) * 0.35f)
                    .coerceIn(arrowStartMin, arrowStartMax)
            } else {
                (rect.center.x + (screenW * 0.5f - rect.center.x) * 0.45f)
                    .coerceIn(arrowStartMin, arrowStartMax)
            }
            val arrowStartY = if (cardIsAbove) {
                currentCardTop + measuredCardHeightPx + 8.dp.toPx()
            } else {
                currentCardTop - 8.dp.toPx()
            }
            val endInset = 8.dp.toPx()
            val arrowEndMin = rect.left + endInset
            val arrowEndMax = rect.right - endInset
            val arrowEndX = if (arrowEndMin <= arrowEndMax) {
                rect.center.x.coerceIn(arrowEndMin, arrowEndMax)
            } else {
                rect.center.x
            }
            val arrowEndY = if (cardIsAbove) {
                rect.top - 6.dp.toPx()
            } else {
                rect.bottom + 6.dp.toPx()
            }

            val controlX = (arrowStartX + arrowEndX) / 2f + (if (arrowEndX >= arrowStartX) -18.dp.toPx() else 18.dp.toPx())
            val controlY = (arrowStartY + arrowEndY) / 2f

            shaftPath.reset()
            shaftPath.moveTo(arrowStartX, arrowStartY)
            shaftPath.quadraticTo(controlX, controlY, arrowEndX, arrowEndY)
            drawPath(
                path = shaftPath,
                color = accent.copy(alpha = alpha),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            // Arrowhead aligned with tangent at end of quadratic curve
            val angle = atan2(arrowEndY - controlY, arrowEndX - controlX)
            val headLen = 10.dp.toPx()
            val spread = Math.toRadians(28.0).toFloat()
            val wing1 = Offset(
                arrowEndX - headLen * cos(angle - spread),
                arrowEndY - headLen * sin(angle - spread),
            )
            val wing2 = Offset(
                arrowEndX - headLen * cos(angle + spread),
                arrowEndY - headLen * sin(angle + spread),
            )
            headPath.reset()
            headPath.moveTo(wing1.x, wing1.y)
            headPath.lineTo(arrowEndX, arrowEndY)
            headPath.lineTo(wing2.x, wing2.y)
            drawPath(
                path = headPath,
                color = accent.copy(alpha = alpha),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        // Focused tooltip card positioned strictly in draw phase (zero relayout jank!)
        Column(
            modifier = Modifier
                .graphicsLayer {
                    translationY = cardTopAnim.value
                }
                .fillMaxWidth()
                .padding(horizontal = cardHorizontalMargin)
                .onSizeChanged { size ->
                    if (size.height > 0) {
                        measuredCardHeightPx = size.height.toFloat()
                    }
                }
                .clip(RoundedCornerShape(22.dp))
                .background(DaybookTheme.colors.bgSurface1)
                .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Meaningful icon tile matching the spotlighted destination
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = step.icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = "Skip",
                    style = DaybookTheme.typography.monoSmall,
                    color = DaybookTheme.colors.inkSecondary,
                    modifier = Modifier
                        .clickable(onClick = onFinish)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "walkthroughText",
            ) { s ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = s.title,
                        style = DaybookTheme.typography.editorialHeadline,
                        color = DaybookTheme.colors.inkPrimary,
                    )
                    Text(
                        text = s.body,
                        style = DaybookTheme.typography.body,
                        color = DaybookTheme.colors.inkSecondary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    steps.indices.forEach { idx ->
                        val active = idx == safeIndex
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(if (active) 22.dp else 8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) accent else DaybookTheme.colors.borderHairline),
                        )
                    }
                }
                Text(
                    text = "${safeIndex + 1} / ${steps.size}",
                    style = DaybookTheme.typography.monoSmall,
                    color = DaybookTheme.colors.inkMuted,
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (safeIndex > 0) {
                    DaybookSecondaryButton(
                        text = "Back",
                        onClick = { stepIndex = (safeIndex - 1).coerceAtLeast(0) },
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                DaybookPrimaryButton(
                    text = if (safeIndex == steps.lastIndex) "Done" else "Next",
                    accentColor = accent,
                    onClick = {
                        if (safeIndex < steps.lastIndex) {
                            stepIndex = safeIndex + 1
                        } else {
                            onNavigateTo(MomentumRoute.Dashboard)
                            onFinish()
                        }
                    },
                )
            }
        }
    }
}

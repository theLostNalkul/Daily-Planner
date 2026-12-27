package com.momentum.core.designsystem.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.theme.DaybookTheme
import kotlin.math.roundToInt

/**
 * Minimal architectural ring gauge chart for Task Completion %.
 */
@Composable
fun CompletionRingChart(
    progressPercent: Double?,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    strokeWidth: Dp = 8.dp,
    trackColor: Color = DaybookTheme.colors.bgSurface2,
    fillColor: Color = DaybookTheme.colors.accentSage,
) {
    val targetPct = ((progressPercent ?: 0.0) / 100.0).coerceIn(0.0, 1.0).toFloat()
    val animatedPct by animateFloatAsState(
        targetValue = targetPct,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "ringArcProgress",
    )
    val animatedNumber by animateIntAsState(
        targetValue = progressPercent?.roundToInt()?.coerceIn(0, 100) ?: 0,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "ringNumberRoll",
    )
    val displayText = if (progressPercent == null) "—" else "$animatedNumber%"

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (animatedPct > 0.002f) {
                drawArc(
                    color = fillColor,
                    startAngle = -90f,
                    sweepAngle = animatedPct * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = displayText,
                style = DaybookTheme.typography.kpiValue,
                color = DaybookTheme.colors.inkPrimary,
            )
            MicroLabel(text = "done")
        }
    }
}

data class ChartSeriesPoint(
    val label: String,
    val fullDate: String,
    val value: Double?,
)

/**
 * Hairline line chart with optional interactive touch scrub tooltip.
 */
@Composable
fun MomentumLineChart(
    points: List<ChartSeriesPoint>,
    modifier: Modifier = Modifier,
    height: Dp = 152.dp,
    lineColor: Color = DaybookTheme.colors.accentSignal,
    gridColor: Color = DaybookTheme.colors.borderHairline,
    interactive: Boolean = true,
) {
    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (interactive && selectedIndex != null) {
            val p = points.getOrNull(selectedIndex!!)
            if (p != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = p.fullDate,
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.inkSecondary,
                    )
                    Text(
                        text = if (p.value == null) "completion : no data"
                        else "completion : ${p.value.roundToInt()}%",
                        style = DaybookTheme.typography.monoSmall,
                        color = lineColor,
                    )
                }
            }
        }

        val bgFill = lineColor.copy(alpha = 0.08f)
        val dotStroke = DaybookTheme.colors.bgSurface1

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .then(
                    if (interactive && points.isNotEmpty()) {
                        Modifier
                            .pointerInput(points) {
                                detectTapGestures { offset ->
                                    val idx = ((offset.x / size.width.coerceAtLeast(1)) * (points.size - 1))
                                        .roundToInt()
                                        .coerceIn(0, points.lastIndex)
                                    selectedIndex = if (selectedIndex == idx) null else idx
                                }
                            }
                            .pointerInput(points) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {},
                                    onHorizontalDrag = { change, _ ->
                                        val idx = ((change.position.x / size.width.coerceAtLeast(1)) * (points.size - 1))
                                            .roundToInt()
                                            .coerceIn(0, points.lastIndex)
                                        selectedIndex = idx
                                    },
                                )
                            }
                    } else Modifier,
                ),
        ) {
            val padTop = 10.dp.toPx()
            val padBottom = 10.dp.toPx()
            val padH = 6.dp.toPx()
            val plotW = size.width - padH * 2
            val plotH = size.height - padTop - padBottom

            // Hairline reference lines (0%, 50%, 100%)
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = padTop + plotH * (1f - frac)
                drawLine(
                    color = gridColor,
                    start = Offset(padH, y),
                    end = Offset(size.width - padH, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (frac == 0.5f) dash else null,
                )
            }

            if (points.isEmpty()) return@Canvas
            val stepX = if (points.size > 1) plotW / (points.size - 1) else 0f

            val coords = points.mapIndexedNotNull { idx, pt ->
                val v = pt.value ?: return@mapIndexedNotNull null
                val x = padH + idx * stepX
                val y = padTop + plotH * (1f - (v / 100.0).coerceIn(0.0, 1.0).toFloat())
                idx to Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    coords.forEachIndexed { i, (_, off) ->
                        if (i == 0) moveTo(off.x, off.y) else lineTo(off.x, off.y)
                    }
                }
                val fillPath = Path().apply {
                    moveTo(coords.first().second.x, padTop + plotH)
                    coords.forEach { (_, off) -> lineTo(off.x, off.y) }
                    lineTo(coords.last().second.x, padTop + plotH)
                    close()
                }
                drawPath(fillPath, color = bgFill)
                drawPath(linePath, color = lineColor, style = Stroke(width = 1.75.dp.toPx()))
            }

            // Selected scrub rule
            selectedIndex?.let { sel ->
                val sx = padH + sel * stepX
                drawLine(
                    color = lineColor.copy(alpha = 0.5f),
                    start = Offset(sx, padTop),
                    end = Offset(sx, padTop + plotH),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash,
                )
            }

            // Data point ticks
            coords.forEach { (idx, off) ->
                val isSelected = selectedIndex == idx
                drawCircle(
                    color = dotStroke,
                    radius = if (isSelected) 5.5.dp.toPx() else 3.5.dp.toPx(),
                    center = off,
                )
                drawCircle(
                    color = lineColor,
                    radius = if (isSelected) 4.dp.toPx() else 2.5.dp.toPx(),
                    center = off,
                )
            }
        }

        if (points.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val showIndices = if (points.size <= 4) points.indices.toList()
                else listOf(0, points.size / 2, points.lastIndex)
                showIndices.forEach { idx ->
                    Text(
                        text = points[idx].label,
                        style = DaybookTheme.typography.microLabel,
                        color = DaybookTheme.colors.inkMuted,
                    )
                }
            }
        }
    }
}

data class BarChartPoint(
    val label: String,
    val value: Float,
    val goalMet: Boolean,
)

/**
 * 14-day hydration bar chart with horizontal dashed target line.
 */
@Composable
fun HydrationBarChart(
    points: List<BarChartPoint>,
    targetValue: Float,
    modifier: Modifier = Modifier,
    height: Dp = 140.dp,
) {
    val barColor = DaybookTheme.colors.accentSlate
    val metColor = DaybookTheme.colors.accentSage
    val gridColor = DaybookTheme.colors.borderHairline
    val targetLineColor = DaybookTheme.colors.inkMuted

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
        ) {
            val safeTarget = targetValue.coerceAtLeast(1f)
            val maxVal = maxOf(safeTarget * 1.15f, points.maxOfOrNull { it.value } ?: safeTarget)
            val padTop = 8.dp.toPx()
            val padBottom = 4.dp.toPx()
            val plotH = size.height - padTop - padBottom

            drawLine(
                color = gridColor,
                start = Offset(0f, padTop + plotH),
                end = Offset(size.width, padTop + plotH),
                strokeWidth = 1.dp.toPx(),
            )

            val targetY = padTop + plotH * (1f - (safeTarget / maxVal).coerceIn(0f, 1f))
            drawLine(
                color = targetLineColor,
                start = Offset(0f, targetY),
                end = Offset(size.width, targetY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
            )

            if (points.isEmpty()) return@Canvas
            val slotW = size.width / points.size
            val barW = (slotW * 0.62f).coerceAtLeast(4.dp.toPx())

            points.forEachIndexed { idx, pt ->
                val frac = (pt.value / maxVal).coerceIn(0f, 1f)
                val barH = plotH * frac
                val x = idx * slotW + (slotW - barW) / 2f
                val y = padTop + plotH - barH
                drawRoundRect(
                    color = if (pt.goalMet) metColor else if (pt.value > 0f) barColor else gridColor.copy(alpha = 0.45f),
                    topLeft = Offset(x, if (barH > 0f) y else padTop + plotH - 2.dp.toPx()),
                    size = Size(barW, if (barH > 0f) barH else 2.dp.toPx()),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                )
            }
        }
        if (points.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = points.first().label, style = DaybookTheme.typography.microLabel, color = DaybookTheme.colors.inkMuted)
                Text(text = "Target ${targetValue.roundToInt()} ml", style = DaybookTheme.typography.microLabel, color = DaybookTheme.colors.inkSecondary)
                Text(text = points.last().label, style = DaybookTheme.typography.microLabel, color = DaybookTheme.colors.inkMuted)
            }
        }
    }
}

data class GroupedBarItem(
    val label: String,
    val currentPct: Double?,
    val previousPct: Double?,
)

/**
 * Grouped hairline bar chart comparing Current vs Previous across the 4 exact task categories.
 */
@Composable
fun CategoryGroupedBarChart(
    items: List<GroupedBarItem>,
    modifier: Modifier = Modifier,
) {
    val currentColor = DaybookTheme.colors.accentSignal
    val previousColor = DaybookTheme.colors.inkMuted.copy(alpha = 0.45f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendDot(color = currentColor, label = "Current")
            LegendDot(color = previousColor, label = "Previous")
        }

        items.forEach { item ->
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = item.label,
                        style = DaybookTheme.typography.bodyMedium,
                        color = DaybookTheme.colors.inkPrimary,
                    )
                    Text(
                        text = "${item.currentPct?.let { "${it.roundToInt()}%" } ?: "—"} / ${item.previousPct?.let { "${it.roundToInt()}%" } ?: "—"}",
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.inkSecondary,
                    )
                }
                DaybookHairlineProgressBar(
                    progress = ((item.currentPct ?: 0.0) / 100.0).toFloat(),
                    fillColor = currentColor,
                    height = 6.dp,
                )
                DaybookHairlineProgressBar(
                    progress = ((item.previousPct ?: 0.0) / 100.0).toFloat(),
                    fillColor = previousColor,
                    height = 4.dp,
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(color),
        )
        MicroLabel(text = label, color = DaybookTheme.colors.inkSecondary)
    }
}

data class HeatmapCellUi(
    val date: String,
    val completedCount: Int, // 0..3
    val freezeUsed: Boolean,
)

/**
 * 35-day architectural habit consistency grid (7 columns × 5 rows) with tap inspection.
 */
@Composable
fun HabitHeatmapGrid(
    cells: List<HeatmapCellUi>,
    selectedDate: String?,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = cells.chunked(7)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { cell ->
                    val isSelected = cell.date == selectedDate
                    val fill = when {
                        cell.completedCount == 3 -> DaybookTheme.colors.accentSage
                        cell.completedCount == 2 -> DaybookTheme.colors.accentSage.copy(alpha = 0.62f)
                        cell.completedCount == 1 -> DaybookTheme.colors.accentSage.copy(alpha = 0.30f)
                        cell.freezeUsed -> DaybookTheme.colors.accentSlate.copy(alpha = 0.45f)
                        else -> DaybookTheme.colors.bgSurface2
                    }
                    val borderColor = if (isSelected) {
                        DaybookTheme.colors.accentSignal
                    } else {
                        DaybookTheme.colors.borderHairline
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(2.dp))
                            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(2.dp))
                            .background(fill)
                            .clickable { onSelectDate(cell.date) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (cell.freezeUsed && cell.completedCount == 0) {
                            Text(
                                text = "F",
                                style = DaybookTheme.typography.microLabel,
                                color = DaybookTheme.colors.inkPrimary,
                            )
                        }
                    }
                }
                repeat(7 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

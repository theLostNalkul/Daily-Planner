package com.momentum.feature.settings

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val accentPresets = listOf(
    "#E85D38" to "Ember",
    "#BF3B1B" to "Vermilion",
    "#D4A34A" to "Brass",
    "#5DA57D" to "Sage",
    "#6EA3C9" to "Slate",
    "#C86B85" to "Rose",
)

@Composable
fun AccentColorPicker(
    currentHex: String?,
    onApplyHex: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialColor = remember(currentHex) {
        runCatching {
            val cleaned = currentHex?.trim()?.removePrefix("#")
            if (cleaned != null && cleaned.length == 6) AndroidColor.parseColor("#$cleaned")
            else AndroidColor.parseColor("#E85D38")
        }.getOrElse { AndroidColor.parseColor("#E85D38") }
    }
    val initialHsv = remember(initialColor) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialColor, it) }
    }

    var hue by remember(initialHsv) { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember(initialHsv) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialHsv) { mutableFloatStateOf(initialHsv[2]) }

    fun currentColorInt(): Int = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
    fun toHex(colorInt: Int): String = String.format("#%06X", 0xFFFFFF and colorInt)

    var hexInput by remember(currentHex) { mutableStateOf(toHex(initialColor)) }
    val previewColor = Color(currentColorInt())

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Color Wheel
        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val wheelSize = 188.dp
            Canvas(
                modifier = Modifier
                    .size(wheelSize)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = minOf(cx, cy)
                            val dx = offset.x - cx
                            val dy = offset.y - cy
                            val dist = hypot(dx, dy).coerceAtMost(radius)
                            val angle = ((atan2(dy, dx) * 180.0 / PI) + 360.0) % 360.0
                            hue = angle.toFloat()
                            sat = (dist / radius).coerceIn(0f, 1f)
                            hexInput = toHex(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = minOf(cx, cy)
                            val dx = change.position.x - cx
                            val dy = change.position.y - cy
                            val dist = hypot(dx, dy).coerceAtMost(radius)
                            val angle = ((atan2(dy, dx) * 180.0 / PI) + 360.0) % 360.0
                            hue = angle.toFloat()
                            sat = (dist / radius).coerceIn(0f, 1f)
                            hexInput = toHex(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
                        }
                    },
            ) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val hueColors = listOf(
                    Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red,
                )
                drawCircle(brush = Brush.sweepGradient(hueColors, center = center), radius = radius, center = center)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
                if (value < 1f) {
                    drawCircle(color = Color.Black.copy(alpha = 1f - value), radius = radius, center = center)
                }
                drawCircle(
                    color = Color.White.copy(alpha = 0.25f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.dp.toPx()),
                )

                val rad = hue * PI / 180.0
                val selX = center.x + cos(rad).toFloat() * sat * radius
                val selY = center.y + sin(rad).toFloat() * sat * radius
                drawCircle(color = Color.Black, radius = 9.dp.toPx(), center = Offset(selX, selY), style = Stroke(width = 2.5.dp.toPx()))
                drawCircle(color = Color.White, radius = 7.5.dp.toPx(), center = Offset(selX, selY), style = Stroke(width = 2.dp.toPx()))
            }
        }

        // Brightness slider
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            MicroLabel("Brightness")
            Slider(
                value = value,
                onValueChange = {
                    value = it
                    hexInput = toHex(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
                },
                valueRange = 0.25f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = previewColor,
                    activeTrackColor = previewColor,
                    inactiveTrackColor = DaybookTheme.colors.borderHairline,
                ),
            )
        }

        // Hex input + preview swatch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(4.dp))
                    .background(previewColor),
            )
            DaybookTextField(
                value = hexInput,
                onValueChange = { raw ->
                    val cleaned = raw.uppercase().filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }.take(7)
                    hexInput = cleaned
                    val bare = cleaned.removePrefix("#")
                    if (bare.length == 6) {
                        runCatching {
                            val parsed = AndroidColor.parseColor("#$bare")
                            val hsv = FloatArray(3)
                            AndroidColor.colorToHSV(parsed, hsv)
                            hue = hsv[0]
                            sat = hsv[1]
                            value = hsv[2]
                        }
                    }
                },
                placeholder = "#E85D38",
                textStyle = DaybookTheme.typography.monoBody,
                modifier = Modifier.weight(1f),
            )
        }

        // Preset swatches
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            accentPresets.forEach { (hex, label) ->
                val c = Color(AndroidColor.parseColor(hex))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (hexInput.equals(hex, ignoreCase = true)) 2.dp else 1.dp,
                            color = if (hexInput.equals(hex, ignoreCase = true)) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.borderHairline,
                            shape = CircleShape,
                        )
                        .background(c)
                        .clickable {
                            hexInput = hex
                            val hsv = FloatArray(3)
                            AndroidColor.colorToHSV(AndroidColor.parseColor(hex), hsv)
                            hue = hsv[0]
                            sat = hsv[1]
                            value = hsv[2]
                        },
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DaybookSecondaryButton(
                text = "Reset",
                onClick = { onApplyHex(null) },
                modifier = Modifier.weight(1f),
            )
            DaybookPrimaryButton(
                text = "Apply color",
                accentColor = previewColor,
                onClick = {
                    val bare = hexInput.removePrefix("#")
                    if (bare.length == 6) onApplyHex("#$bare")
                },
                modifier = Modifier.weight(1.4f),
            )
        }
    }
}

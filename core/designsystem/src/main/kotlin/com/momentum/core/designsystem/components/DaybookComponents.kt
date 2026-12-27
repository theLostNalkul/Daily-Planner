package com.momentum.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.momentum.core.designsystem.audio.LocalMomentumSounds
import com.momentum.core.designsystem.audio.MomentumSfx
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.designsystem.theme.contrastInkFor

@Composable
fun Modifier.frostedGlass(
    shape: Shape,
    surfaceColor: Color = DaybookTheme.colors.glassSurface,
    borderColor: Color = DaybookTheme.colors.glassBorder,
    highlightColor: Color = DaybookTheme.colors.glassHighlight,
    elevation: Dp = 14.dp,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.25f),
        spotColor = Color.Black.copy(alpha = 0.28f),
    )
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                surfaceColor.copy(alpha = (surfaceColor.alpha + 0.08f).coerceAtMost(0.96f)),
                surfaceColor,
            ),
        ),
    )
    .border(
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    highlightColor,
                    borderColor,
                ),
            ),
        ),
        shape = shape,
    )

@Composable
fun HairlineCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = DaybookTheme.colors.bgSurface1.copy(alpha = if (DaybookTheme.colors.isDark) 0.80f else 0.90f),
    borderColor: Color = DaybookTheme.colors.borderHairline.copy(alpha = if (DaybookTheme.colors.isDark) 0.72f else 0.78f),
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val sounds = LocalMomentumSounds.current
    val topHighlight = if (DaybookTheme.colors.isDark) {
        Color.White.copy(alpha = 0.11f)
    } else {
        borderColor
    }
    val baseModifier = modifier
        .clip(shape)
        .background(backgroundColor)
        .border(
            border = BorderStroke(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(topHighlight, borderColor),
                ),
            ),
            shape = shape,
        )
        .let { m ->
            if (onClick != null) {
                m.clickable(role = Role.Button) {
                    sounds?.play(MomentumSfx.UI_CLICK, volume = 0.55f)
                    onClick()
                }
            } else m
        }
        .padding(contentPadding)

    Column(modifier = baseModifier, content = content)
}

@Composable
fun HairlineDivider(
    modifier: Modifier = Modifier,
    color: Color = DaybookTheme.colors.borderHairline.copy(alpha = 0.65f),
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = color,
    )
}

@Composable
fun MicroLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = DaybookTheme.colors.inkMuted,
) {
    Text(
        text = text,
        style = DaybookTheme.typography.microLabel,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun EditorialSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    microLabel: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (microLabel != null) {
                MicroLabel(text = microLabel)
            }
            Text(
                text = title,
                style = DaybookTheme.typography.sectionTitle,
                color = DaybookTheme.colors.inkPrimary,
            )
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun DaybookPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = DaybookTheme.colors.accentSignal,
    contentColor: Color = DaybookTheme.colors.inkOnAccent,
    playClickSound: Boolean = true,
) {
    val haptic = LocalHapticFeedback.current
    val sounds = LocalMomentumSounds.current
    val shape = RoundedCornerShape(999.dp)
    val bg = if (enabled) accentColor else DaybookTheme.colors.bgSurface2
    val fg = if (enabled) contentColor else DaybookTheme.colors.inkMuted

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(bg)
            .clickable(enabled = enabled, role = Role.Button) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (playClickSound) sounds?.play(MomentumSfx.UI_CLICK, volume = 0.65f)
                onClick()
            }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = DaybookTheme.typography.buttonLabel,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DaybookSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = DaybookTheme.colors.borderHairline,
    contentColor: Color = DaybookTheme.colors.inkPrimary,
    backgroundColor: Color = DaybookTheme.colors.bgSurface1,
    playClickSound: Boolean = true,
) {
    val shape = RoundedCornerShape(999.dp)
    val sounds = LocalMomentumSounds.current
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, role = Role.Button) {
                if (playClickSound) sounds?.play(MomentumSfx.UI_CLICK, volume = 0.58f)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = DaybookTheme.typography.buttonLabel,
            color = if (enabled) contentColor else DaybookTheme.colors.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DaybookChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedAccent: Color = DaybookTheme.colors.accentSignal,
    playClickSound: Boolean = true,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) selectedAccent.copy(alpha = 0.14f) else DaybookTheme.colors.bgSurface1,
        animationSpec = tween(140),
        label = "chipBg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) selectedAccent.copy(alpha = 0.7f) else DaybookTheme.colors.borderHairline,
        animationSpec = tween(140),
        label = "chipBorder",
    )
    val fg = if (selected) selectedAccent else DaybookTheme.colors.inkSecondary
    val shape = RoundedCornerShape(999.dp)
    val sounds = LocalMomentumSounds.current

    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(role = Role.Tab) {
                if (playClickSound) sounds?.play(MomentumSfx.UI_CLICK, volume = 0.58f)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = DaybookTheme.typography.monoSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DaybookStatusBadge(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(accentColor.copy(alpha = 0.13f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(accentColor),
        )
        Text(
            text = text,
            style = DaybookTheme.typography.microLabel,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DaybookCheckBox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    checkedColor: Color = DaybookTheme.colors.accentSage,
) {
    val haptic = LocalHapticFeedback.current
    val sounds = LocalMomentumSounds.current
    val scope = rememberCoroutineScope()
    val bounceScale = remember { Animatable(1f) }
    val ringBurst = remember { Animatable(0f) }

    val bg by animateColorAsState(
        targetValue = if (checked) checkedColor else Color.Transparent,
        animationSpec = tween(140),
        label = "checkBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) checkedColor else DaybookTheme.colors.inkMuted.copy(alpha = 0.7f),
        animationSpec = tween(140),
        label = "checkBorder",
    )
    val checkShape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .size(44.dp)
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Checkbox) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val next = !checked
                if (next) {
                    sounds?.play(MomentumSfx.TASK_COMPLETE)
                    scope.launch {
                        bounceScale.snapTo(0.84f)
                        bounceScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                        )
                    }
                    scope.launch {
                        ringBurst.snapTo(0f)
                        ringBurst.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                        )
                        ringBurst.snapTo(0f)
                    }
                } else {
                    sounds?.play(MomentumSfx.UI_CLICK, volume = 0.45f)
                }
                onCheckedChange(next)
            },
        contentAlignment = Alignment.Center,
    ) {
        // Draw-phase radial ring burst on check (never replays on scroll!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = ringBurst.value
            if (t > 0.01f && t < 0.99f) {
                val radius = (12.dp.toPx()) + (9.dp.toPx()) * t
                drawCircle(
                    color = checkedColor.copy(alpha = (1f - t) * 0.65f),
                    radius = radius,
                    style = Stroke(width = (2.5.dp.toPx()) * (1f - 0.6f * t)),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = bounceScale.value
                    scaleY = bounceScale.value
                }
                .clip(checkShape)
                .border(1.75.dp, borderColor, checkShape)
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = contrastInkFor(checkedColor),
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
fun DaybookHairlineProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    fillColor: Color = DaybookTheme.colors.accentSage,
    trackColor: Color = DaybookTheme.colors.bgSurface2,
    height: Dp = 8.dp,
) {
    val clampedTarget = progress.coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "progressFill",
    )
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFill.coerceIn(0f, 1f))
                .height(height)
                .clip(shape)
                .background(fillColor),
        )
    }
}

@Composable
fun DaybookTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    textStyle: TextStyle = DaybookTheme.typography.body,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(DaybookTheme.colors.bgSurface2.copy(alpha = 0.72f))
            .border(1.dp, DaybookTheme.colors.borderHairline, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (leading != null) leading()
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = textStyle,
                    color = DaybookTheme.colors.inkMuted,
                    maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                minLines = minLines,
                keyboardOptions = keyboardOptions,
                textStyle = textStyle.copy(color = DaybookTheme.colors.inkPrimary),
                cursorBrush = SolidColor(DaybookTheme.colors.accentSignal),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun DaybookLinkText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = DaybookTheme.colors.accentSignal,
) {
    val sounds = LocalMomentumSounds.current
    Text(
        text = text,
        style = DaybookTheme.typography.monoSmall,
        color = color,
        modifier = modifier
            .clickable(role = Role.Button) {
                sounds?.play(MomentumSfx.UI_CLICK, volume = 0.55f)
                onClick()
            }
            .padding(vertical = 4.dp),
    )
}

@Composable
fun DaybookEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DaybookTheme.colors.bgSurface1.copy(alpha = 0.65f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, DaybookTheme.colors.borderHairline.copy(alpha = 0.7f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = message,
                style = DaybookTheme.typography.emptyDisplay,
                color = DaybookTheme.colors.inkSecondary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkMuted,
                )
            }
            if (action != null) {
                Spacer(modifier = Modifier.height(6.dp))
                action()
            }
        }
    }
}

package com.momentum.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.theme.DaybookTheme

@Composable
fun HairlineCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = DaybookTheme.colors.bgSurface1,
    borderColor: Color = DaybookTheme.colors.borderHairline,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .border(BorderStroke(borderWidth, borderColor), shape)
        .background(backgroundColor)
        .let { m -> if (onClick != null) m.clickable(role = Role.Button, onClick = onClick) else m }
        .padding(contentPadding)

    Column(modifier = baseModifier, content = content)
}

@Composable
fun HairlineDivider(
    modifier: Modifier = Modifier,
    color: Color = DaybookTheme.colors.borderHairline,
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
        text = text.uppercase(),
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
        Column(modifier = Modifier.weight(1f)) {
            if (microLabel != null) {
                MicroLabel(text = microLabel)
                Spacer(modifier = Modifier.height(2.dp))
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
    accentColor: Color = DaybookTheme.colors.inkPrimary,
    contentColor: Color = DaybookTheme.colors.bgCanvas,
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(4.dp)
    val bg = if (enabled) accentColor else DaybookTheme.colors.bgSurface2
    val fg = if (enabled) contentColor else DaybookTheme.colors.inkMuted

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(bg)
            .clickable(enabled = enabled, role = Role.Button) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .border(1.dp, borderColor, shape)
            .background(backgroundColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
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
) {
    val bg by animateColorAsState(
        targetValue = if (selected) DaybookTheme.colors.bgSurface2 else DaybookTheme.colors.bgCanvas,
        animationSpec = tween(140),
        label = "chipBg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) selectedAccent else DaybookTheme.colors.borderHairline,
        animationSpec = tween(140),
        label = "chipBorder",
    )
    val fg = if (selected) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.inkSecondary
    val shape = RoundedCornerShape(3.dp)

    Box(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .border(1.dp, border, shape)
            .background(bg)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
    val shape = RoundedCornerShape(2.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .border(1.dp, accentColor.copy(alpha = 0.55f), shape)
            .background(accentColor.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(accentColor),
        )
        Text(
            text = text.uppercase(),
            style = DaybookTheme.typography.microLabel,
            color = accentColor,
            maxLines = 1,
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
    val bg by animateColorAsState(
        targetValue = if (checked) checkedColor else Color.Transparent,
        animationSpec = tween(140),
        label = "checkBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) checkedColor else DaybookTheme.colors.inkMuted,
        animationSpec = tween(140),
        label = "checkBorder",
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Checkbox) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(3.dp))
                .border(1.5.dp, borderColor, RoundedCornerShape(3.dp))
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = DaybookTheme.colors.inkOnAccent,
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
    trackColor: Color = DaybookTheme.colors.borderHairline,
    height: Dp = 4.dp,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(1.dp))
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(height)
                .clip(RoundedCornerShape(1.dp))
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
    val shape = RoundedCornerShape(4.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .border(1.dp, DaybookTheme.colors.borderHairline, shape)
            .background(DaybookTheme.colors.bgSurface2.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
    Text(
        text = text,
        style = DaybookTheme.typography.monoSmall,
        color = color,
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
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
        color = DaybookTheme.colors.bgSurface1.copy(alpha = 0.6f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, DaybookTheme.colors.borderHairline),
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

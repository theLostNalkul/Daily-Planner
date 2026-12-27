package com.momentum.planner

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.components.DaybookLinkText
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.model.FocusModule

private data class ModuleVisual(
    val module: FocusModule,
    val icon: ImageVector,
    val tint: @Composable () -> Color,
)

private val onboardingItems = listOf(
    ModuleVisual(FocusModule.TASKS, Icons.Outlined.CheckCircleOutline) { DaybookTheme.colors.accentSignal },
    ModuleVisual(FocusModule.HABITS, Icons.Outlined.LocalFireDepartment) { DaybookTheme.colors.accentSage },
    ModuleVisual(FocusModule.HYDRATION, Icons.Outlined.WaterDrop) { DaybookTheme.colors.accentSlate },
    ModuleVisual(FocusModule.WORKOUTS, Icons.Outlined.DirectionsRun) { DaybookTheme.colors.accentSage },
    ModuleVisual(FocusModule.ACADEMICS, Icons.Outlined.MenuBook) { DaybookTheme.colors.accentOchre },
    ModuleVisual(FocusModule.CALENDAR, Icons.Outlined.CalendarMonth) { DaybookTheme.colors.accentSignal },
)

@Composable
fun OnboardingScreen(
    initialSelection: Set<FocusModule> = FocusModule.entries.toSet(),
    onContinue: (Set<FocusModule>) -> Unit,
) {
    var selected by remember { mutableStateOf(initialSelection.ifEmpty { setOf(FocusModule.TASKS, FocusModule.HABITS) }) }
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DaybookTheme.colors.bgCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Clean brand header (real launcher mark + wordmark — no generic eyebrow pill)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DaybookTheme.colors.bgSurface1)
                    .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_art),
                    contentDescription = "Momentum icon",
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(DaybookTheme.colors.inkPrimary),
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "Momentum",
                    style = DaybookTheme.typography.cardTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Text(
                    text = "Private · offline",
                    style = DaybookTheme.typography.navLabel,
                    color = DaybookTheme.colors.inkMuted,
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "What do you want to track first?",
            style = DaybookTheme.typography.screenTitle,
            color = DaybookTheme.colors.inkPrimary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Pick the areas that matter to you right now. We’ll tailor your tabs and Today view — and you can change this anytime in Settings.",
            style = DaybookTheme.typography.body,
            color = DaybookTheme.colors.inkSecondary,
        )

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(onboardingItems, key = { it.module.name }) { item ->
                val isSelected = item.module in selected
                val accent = item.tint()
                val bg by animateColorAsState(
                    targetValue = if (isSelected) accent.copy(alpha = 0.12f) else DaybookTheme.colors.bgSurface1,
                    animationSpec = tween(160),
                    label = "onboardBg",
                )
                val border by animateColorAsState(
                    targetValue = if (isSelected) accent else DaybookTheme.colors.borderHairline,
                    animationSpec = tween(160),
                    label = "onboardBorder",
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bg)
                        .border(if (isSelected) 1.5.dp else 1.dp, border, RoundedCornerShape(20.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selected = if (isSelected) {
                                // Always keep at least one module selected
                                if (selected.size > 1) selected - item.module else selected
                            } else {
                                selected + item.module
                            }
                        }
                        .padding(16.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = if (isSelected) 0.22f else 0.12f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) accent else Color.Transparent)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isSelected) accent else DaybookTheme.colors.inkMuted.copy(alpha = 0.5f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "Selected",
                                        tint = DaybookTheme.colors.inkOnAccent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = item.module.label,
                                style = DaybookTheme.typography.cardTitle,
                                color = DaybookTheme.colors.inkPrimary,
                            )
                            Text(
                                text = item.module.subtitle,
                                style = DaybookTheme.typography.bodySmall,
                                color = DaybookTheme.colors.inkSecondary,
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DaybookPrimaryButton(
                text = "Build my workspace (${selected.size})",
                onClick = { onContinue(selected) },
                modifier = Modifier.fillMaxWidth(),
            )
            DaybookLinkText(
                text = "Use everything",
                onClick = { onContinue(FocusModule.entries.toSet()) },
                color = DaybookTheme.colors.inkSecondary,
            )
            Text(
                text = "100% private · stored locally on your device",
                style = DaybookTheme.typography.microLabel,
                color = DaybookTheme.colors.inkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

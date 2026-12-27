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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.components.AmbientHalftoneBackdrop
import com.momentum.core.designsystem.components.DaybookLinkText
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.designsystem.theme.contrastInkFor
import com.momentum.core.model.FocusModule

private data class ModuleVisual(
    val module: FocusModule,
    val icon: ImageVector,
)

private val onboardingItems = listOf(
    ModuleVisual(FocusModule.TASKS, Icons.Outlined.CheckCircleOutline),
    ModuleVisual(FocusModule.HABITS, Icons.Outlined.LocalFireDepartment),
    ModuleVisual(FocusModule.HYDRATION, Icons.Outlined.WaterDrop),
    ModuleVisual(FocusModule.WORKOUTS, Icons.Outlined.DirectionsRun),
    ModuleVisual(FocusModule.ACADEMICS, Icons.Outlined.MenuBook),
    ModuleVisual(FocusModule.CALENDAR, Icons.Outlined.CalendarMonth),
)

@Composable
fun OnboardingScreen(
    initialSelection: Set<FocusModule> = FocusModule.entries.toSet(),
    onContinue: (Set<FocusModule>) -> Unit,
) {
    var selected by remember { mutableStateOf(initialSelection.ifEmpty { setOf(FocusModule.TASKS, FocusModule.HABITS) }) }
    val haptic = LocalHapticFeedback.current
    val accent = DaybookTheme.colors.accentSignal
    val isDark = DaybookTheme.colors.isDark

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric animated halftone wave drifting softly across the lower canvas
        AmbientHalftoneBackdrop(intensity = 1.0f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(22.dp))

            // Crisp centered logo mark + headline
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_art),
                contentDescription = "Momentum icon",
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(DaybookTheme.colors.inkPrimary),
                modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Welcome to Momentum",
                style = DaybookTheme.typography.screenTitle,
                color = DaybookTheme.colors.inkPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Pick what you want to track first. You can change this anytime.",
                style = DaybookTheme.typography.bodySmall,
                color = DaybookTheme.colors.inkSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Translucent frosted glass panel holding focus picks + pill CTA
            val panelShape = RoundedCornerShape(26.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(panelShape)
                    .background(DaybookTheme.colors.bgSurface1.copy(alpha = if (isDark) 0.62f else 0.78f))
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.16f else 0.75f),
                                DaybookTheme.colors.borderHairline.copy(alpha = 0.5f),
                            ),
                        ),
                        shape = panelShape,
                    )
                    .padding(14.dp),
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(onboardingItems, key = { it.module.name }) { item ->
                        val isSelected = item.module in selected
                        val bg by animateColorAsState(
                            targetValue = if (isSelected) {
                                accent.copy(alpha = if (isDark) 0.16f else 0.12f)
                            } else {
                                DaybookTheme.colors.bgSurface2.copy(alpha = if (isDark) 0.42f else 0.55f)
                            },
                            animationSpec = tween(160),
                            label = "onboardBg",
                        )
                        val border by animateColorAsState(
                            targetValue = if (isSelected) accent else Color.White.copy(alpha = if (isDark) 0.08f else 0.0f),
                            animationSpec = tween(160),
                            label = "onboardBorder",
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(bg)
                                .border(if (isSelected) 1.5.dp else 1.dp, border, RoundedCornerShape(18.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selected = if (isSelected) {
                                        if (selected.size > 1) selected - item.module else selected
                                    } else {
                                        selected + item.module
                                    }
                                }
                                .padding(14.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(
                                                if (isSelected) accent.copy(alpha = 0.22f)
                                                else Color.White.copy(alpha = if (isDark) 0.07f else 0.65f),
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = if (isSelected) accent else DaybookTheme.colors.inkSecondary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) accent else Color.Transparent)
                                            .border(
                                                width = 1.5.dp,
                                                color = if (isSelected) accent else DaybookTheme.colors.inkMuted.copy(alpha = 0.45f),
                                                shape = CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Selected",
                                                tint = contrastInkFor(accent),
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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

                Spacer(modifier = Modifier.height(6.dp))

                DaybookPrimaryButton(
                    text = "Build my workspace (${selected.size})",
                    onClick = { onContinue(selected) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            DaybookLinkText(
                text = "Use everything",
                onClick = { onContinue(FocusModule.entries.toSet()) },
                color = DaybookTheme.colors.inkSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "100% private · stored locally on your device",
                style = DaybookTheme.typography.microLabel,
                color = DaybookTheme.colors.inkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

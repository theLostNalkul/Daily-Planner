package com.momentum.planner

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme

private data class WalkthroughStep(
    val badge: String,
    val title: String,
    val body: String,
    val targetHint: String,
    val route: MomentumRoute,
)

private val walkthroughSteps = listOf(
    WalkthroughStep(
        badge = "01 / 06",
        title = "Command Dashboard",
        body = "See your daily productivity score, task completion ring, weekly momentum trend, and upcoming 45-day deadlines at a glance.",
        targetHint = "Bottom bar → Dashboard",
        route = MomentumRoute.Dashboard,
    ),
    WalkthroughStep(
        badge = "02 / 06",
        title = "Tasks & Recurrence",
        body = "Switch between List, Kanban, and Schedule views. Completing one occurrence of a recurring task never mutates future dates.",
        targetHint = "Bottom bar → Tasks",
        route = MomentumRoute.Tasks,
    ),
    WalkthroughStep(
        badge = "03 / 06",
        title = "Separate Academics",
        body = "Track Syllabus, Assessments, and Assignments independently per subject so grades and completion never blur together.",
        targetHint = "Bottom bar → Academics",
        route = MomentumRoute.Academics,
    ),
    WalkthroughStep(
        badge = "04 / 06",
        title = "Habits & Streak Freezes",
        body = "Log Wake-up, Exercise, Night Brushing, water ml, and study/workout minutes. Earn +1 streak freeze every full week above 80% consistency (cap 5).",
        targetHint = "Bottom bar → Health",
        route = MomentumRoute.Health,
    ),
    WalkthroughStep(
        badge = "05 / 06",
        title = "Calendar & Reports",
        body = "Inspect any day's full 6-tile summary in Calendar, and review honest partial-week KPI deltas and formulas in Weekly Reports.",
        targetHint = "Bottom bar → Calendar · Top bar → Chart icon",
        route = MomentumRoute.Calendar,
    ),
    WalkthroughStep(
        badge = "06 / 06",
        title = "Local Control & Themes",
        body = "Everything stays 100% offline with CSV/JSON backup, Dark Night mode, custom accent color wheel, local reminders, and Help & FAQ inside Settings.",
        targetHint = "Top bar → Gear icon (Settings)",
        route = MomentumRoute.Settings,
    ),
)

@Composable
fun WalkthroughOverlay(
    onNavigateTo: (MomentumRoute) -> Unit,
    onFinish: () -> Unit,
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val step = walkthroughSteps[stepIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(1.5.dp, DaybookTheme.colors.accentSignal, RoundedCornerShape(6.dp))
                .background(DaybookTheme.colors.bgSurface1)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DaybookStatusBadge(text = step.badge, accentColor = DaybookTheme.colors.accentSignal)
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
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 6 }) togetherWith
                        (fadeOut() + slideOutHorizontally { -it / 6 })
                },
                label = "walkthroughStep",
            ) { s ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(3.dp))
                            .background(DaybookTheme.colors.bgCanvas)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        MicroLabel(text = "Spotlight: ${s.targetHint}", color = DaybookTheme.colors.accentSignal)
                    }
                }
            }

            // Progress dots
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                walkthroughSteps.indices.forEach { idx ->
                    val active = idx == stepIndex
                    Box(
                        modifier = Modifier
                            .height(3.dp)
                            .width(if (active) 22.dp else 10.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                if (active) DaybookTheme.colors.accentSignal
                                else DaybookTheme.colors.borderHairline,
                            ),
                    )
                }
            }

            HairlineDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (stepIndex > 0) {
                    DaybookSecondaryButton(
                        text = "Back",
                        onClick = {
                            stepIndex--
                            onNavigateTo(walkthroughSteps[stepIndex].route)
                        },
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                DaybookPrimaryButton(
                    text = if (stepIndex == walkthroughSteps.lastIndex) "Get started" else "Next →",
                    accentColor = DaybookTheme.colors.accentSignal,
                    onClick = {
                        if (stepIndex < walkthroughSteps.lastIndex) {
                            stepIndex++
                            onNavigateTo(walkthroughSteps[stepIndex].route)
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

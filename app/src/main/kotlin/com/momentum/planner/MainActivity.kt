package com.momentum.planner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.momentum.core.designsystem.audio.LocalMomentumSounds
import com.momentum.core.designsystem.audio.MomentumSfx
import com.momentum.core.designsystem.audio.rememberMomentumSoundEngine
import com.momentum.core.designsystem.components.AmbientHalftoneBackdrop
import com.momentum.core.designsystem.components.DaybookEmptyState
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.components.frostedGlass
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.designsystem.theme.MomentumTheme
import com.momentum.core.model.FocusModule
import com.momentum.core.model.SearchResultType
import com.momentum.core.model.ThemeMode
import com.momentum.feature.academics.AcademicsScreen
import com.momentum.feature.academics.SubjectEditorSheet
import com.momentum.feature.calendar.CalendarScreen
import com.momentum.feature.calendar.EventEditorSheet
import com.momentum.feature.dashboard.DashboardScreen
import com.momentum.feature.health.HealthHabitsScreen
import com.momentum.feature.reports.WeeklyReportsScreen
import com.momentum.feature.settings.SettingsScreen
import com.momentum.feature.tasks.TaskEditorSheet
import com.momentum.feature.tasks.TasksScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@Serializable sealed interface MomentumRoute {
    @Serializable data object Dashboard : MomentumRoute
    @Serializable data object Tasks : MomentumRoute
    @Serializable data object Academics : MomentumRoute
    @Serializable data object Health : MomentumRoute
    @Serializable data object Calendar : MomentumRoute
    @Serializable data object Reports : MomentumRoute
    @Serializable data object Settings : MomentumRoute
}

private data class NavTab(
    val route: MomentumRoute,
    val routeKey: String,
    val label: String,
    val title: String,
    val icon: ImageVector,
    val isCoreBottomTab: Boolean,
)

private val allTabs = listOf(
    NavTab(MomentumRoute.Dashboard, "Dashboard", "Today", "Today", Icons.Outlined.Home, true),
    NavTab(MomentumRoute.Tasks, "Tasks", "Tasks", "Tasks", Icons.Outlined.CheckBox, true),
    NavTab(MomentumRoute.Academics, "Academics", "Study", "Academics", Icons.Outlined.MenuBook, true),
    NavTab(MomentumRoute.Health, "Health", "Health", "Health & Habits", Icons.Outlined.FavoriteBorder, true),
    NavTab(MomentumRoute.Calendar, "Calendar", "Calendar", "Calendar", Icons.Outlined.CalendarMonth, true),
    NavTab(MomentumRoute.Reports, "Reports", "Reports", "Reports", Icons.Outlined.BarChart, false),
    NavTab(MomentumRoute.Settings, "Settings", "Settings", "Settings", Icons.Outlined.Settings, false),
)

private fun visibleBottomTabs(enabledModules: Set<FocusModule>): List<NavTab> {
    val healthActive = FocusModule.HABITS in enabledModules ||
        FocusModule.HYDRATION in enabledModules ||
        FocusModule.WORKOUTS in enabledModules
    return allTabs.filter { tab ->
        when (tab.route) {
            MomentumRoute.Dashboard -> true
            MomentumRoute.Tasks -> FocusModule.TASKS in enabledModules
            MomentumRoute.Academics -> FocusModule.ACADEMICS in enabledModules
            MomentumRoute.Health -> healthActive
            MomentumRoute.Calendar -> FocusModule.CALENDAR in enabledModules
            else -> false
        }
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val shellViewModel: AppShellViewModel = hiltViewModel()
            val shellState by shellViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkNight = shellState.preferences.themeMode == ThemeMode.DARK_NIGHT
            val useDark = when (shellState.preferences.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK, ThemeMode.DARK_NIGHT -> true
            }

            MomentumTheme(
                darkTheme = useDark,
                isDarkNight = isDarkNight,
                customAccentHex = shellState.preferences.customAccentHex,
            ) {
                val soundEngine = rememberMomentumSoundEngine(
                    enabled = shellState.preferences.soundEffectsEnabled,
                )
                CompositionLocalProvider(LocalMomentumSounds provides soundEngine) {
                    when {
                        !shellState.isLoaded -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(DaybookTheme.colors.bgCanvas),
                            )
                        }
                        !shellState.preferences.hasCompletedOnboarding -> {
                            OnboardingScreen(
                                initialSelection = shellState.preferences.enabledModules,
                                onContinue = { modules ->
                                    soundEngine.play(MomentumSfx.UI_CLICK, volume = 0.7f)
                                    shellViewModel.completeOnboarding(modules)
                                },
                            )
                        }
                        else -> {
                            MomentumAppRoot(
                                state = shellState,
                                isDark = useDark,
                                onToggleTheme = { shellViewModel.toggleTheme(useDark) },
                                onSearch = shellViewModel::search,
                                onClearSearch = shellViewModel::clearSearch,
                                onSaveQuickTask = shellViewModel::saveQuickTask,
                                onSaveQuickSubject = shellViewModel::saveQuickSubject,
                                onSaveQuickEvent = shellViewModel::saveQuickEvent,
                                onCompleteWalkthrough = shellViewModel::completeWalkthrough,
                                onReplayWalkthrough = shellViewModel::replayWalkthrough,
                                onReplayOnboarding = shellViewModel::replayOnboarding,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MomentumAppRoot(
    state: AppShellState,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSaveQuickTask: (com.momentum.core.model.TaskItem) -> Unit,
    onSaveQuickSubject: (com.momentum.core.model.SubjectItem) -> Unit,
    onSaveQuickEvent: (com.momentum.core.model.CalendarEventItem) -> Unit,
    onCompleteWalkthrough: () -> Unit,
    onReplayWalkthrough: () -> Unit,
    onReplayOnboarding: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteStr = backStackEntry?.destination?.route.orEmpty()
    val activeTab = allTabs.firstOrNull { currentRouteStr.endsWith(it.routeKey) } ?: allTabs.first()
    val bottomTabs = remember(state.preferences.enabledModules) {
        visibleBottomTabs(state.preferences.enabledModules)
    }
    val spotlightRegistry = remember { SpotlightRegistry() }

    var showSearch by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showQuickTask by remember { mutableStateOf(false) }
    var showQuickSubject by remember { mutableStateOf(false) }
    var showQuickEvent by remember { mutableStateOf(false) }

    fun navigateTo(route: MomentumRoute) {
        navController.navigate(route) {
            popUpTo(MomentumRoute.Dashboard) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalSpotlightRegistry provides spotlightRegistry) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
        ) {
            AmbientHalftoneBackdrop(
                intensity = 0.52f,
                completionProgress = state.todayCompletionFraction,
            )
            val useRail = maxWidth >= 600.dp
            val railTabs = remember(state.preferences.enabledModules) {
                bottomTabs + allTabs.filter { !it.isCoreBottomTab }
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = DaybookTheme.colors.bgSurface1,
                        contentColor = DaybookTheme.colors.inkPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        railTabs.forEach { tab ->
                            val selected = activeTab.routeKey == tab.routeKey
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, style = DaybookTheme.typography.navLabel, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DaybookTheme.colors.accentSignal,
                                    selectedTextColor = DaybookTheme.colors.inkPrimary,
                                    unselectedIconColor = DaybookTheme.colors.inkMuted,
                                    unselectedTextColor = DaybookTheme.colors.inkMuted,
                                    indicatorColor = DaybookTheme.colors.accentSignal.copy(alpha = 0.14f),
                                ),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(DaybookTheme.colors.borderHairline),
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        MomentumTopBar(
                            dateLabel = state.todayLabel,
                            title = activeTab.title,
                            isDark = isDark,
                            showOverflowItems = !useRail,
                            hasUnread = state.hasActiveIndicator,
                            onOpenSearch = { showSearch = true },
                            onOpenNotifications = { showNotifications = true },
                            onToggleTheme = onToggleTheme,
                            onOpenReports = { navigateTo(MomentumRoute.Reports) },
                            onOpenSettings = { navigateTo(MomentumRoute.Settings) },
                            onCustomizeFocus = onReplayOnboarding,
                        )

                        NavHost(
                            navController = navController,
                            startDestination = MomentumRoute.Dashboard,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            composable<MomentumRoute.Dashboard> {
                                DashboardScreen(
                                    onOpenTasks = { navigateTo(MomentumRoute.Tasks) },
                                    onOpenAcademics = { navigateTo(MomentumRoute.Academics) },
                                    onOpenHealth = { navigateTo(MomentumRoute.Health) },
                                    onOpenCalendar = { navigateTo(MomentumRoute.Calendar) },
                                    onOpenReports = { navigateTo(MomentumRoute.Reports) },
                                    onQuickAddTask = { showQuickTask = true },
                                    onQuickAddSubject = { showQuickSubject = true },
                                    onQuickAddEvent = { showQuickEvent = true },
                                )
                            }
                            composable<MomentumRoute.Tasks> { TasksScreen() }
                            composable<MomentumRoute.Academics> { AcademicsScreen() }
                            composable<MomentumRoute.Health> { HealthHabitsScreen() }
                            composable<MomentumRoute.Calendar> { CalendarScreen() }
                            composable<MomentumRoute.Reports> { WeeklyReportsScreen() }
                            composable<MomentumRoute.Settings> {
                                SettingsScreen(
                                    onReplayWalkthrough = onReplayWalkthrough,
                                    onCustomizeFocus = onReplayOnboarding,
                                )
                            }
                        }
                    }

                    // Floating Frosted Glass Bottom Navigation Bar
                    if (!useRail && bottomTabs.size > 1) {
                        FloatingGlassBottomBar(
                            tabs = bottomTabs,
                            activeRouteKey = activeTab.routeKey,
                            onSelect = { navigateTo(it.route) },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }
            }

            // Full-screen Global Search Overlay
            if (showSearch) {
                GlobalSearchOverlay(
                    results = state.searchResults,
                    onQueryChange = onSearch,
                    onDismiss = {
                        onClearSearch()
                        showSearch = false
                    },
                    onSelectResult = { res ->
                        when (res.type) {
                            SearchResultType.TASK -> navigateTo(MomentumRoute.Tasks)
                            SearchResultType.SUBJECT, SearchResultType.ASSIGNMENT -> navigateTo(MomentumRoute.Academics)
                            SearchResultType.EVENT -> navigateTo(MomentumRoute.Calendar)
                            SearchResultType.DAILY_LOG -> navigateTo(MomentumRoute.Health)
                        }
                        onClearSearch()
                        showSearch = false
                    },
                )
            }

            // Notifications & Reminders Sheet
            if (showNotifications) {
                RemindersSheet(
                    reminders = state.activeReminders,
                    remindersEnabled = state.preferences.remindersEnabled,
                    onOpenSettings = {
                        showNotifications = false
                        navigateTo(MomentumRoute.Settings)
                    },
                    onDismiss = { showNotifications = false },
                )
            }

            // Global Quick-Add Sheets
            if (showQuickTask) {
                TaskEditorSheet(onDismiss = { showQuickTask = false }, onSave = onSaveQuickTask)
            }
            if (showQuickSubject) {
                SubjectEditorSheet(onDismiss = { showQuickSubject = false }, onSave = onSaveQuickSubject)
            }
            if (showQuickEvent) {
                EventEditorSheet(onDismiss = { showQuickEvent = false }, onSave = onSaveQuickEvent)
            }

            // Real cutout + curved-arrow spotlight walkthrough
            if (!state.preferences.hasCompletedWalkthrough) {
                WalkthroughOverlay(
                    enabledModules = state.preferences.enabledModules,
                    onNavigateTo = { navigateTo(it) },
                    onFinish = onCompleteWalkthrough,
                )
            }
        }
    }
}

@Composable
private fun MomentumTopBar(
    dateLabel: String,
    title: String,
    isDark: Boolean,
    showOverflowItems: Boolean,
    hasUnread: Boolean,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSettings: () -> Unit,
    onCustomizeFocus: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = DaybookTheme.typography.screenTitle,
                    color = DaybookTheme.colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = dateLabel,
                    style = DaybookTheme.typography.microLabel,
                    color = DaybookTheme.colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Strictly 3 compact icons so titles NEVER clip on any phone width
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = DaybookTheme.colors.inkPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Box {
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = "Reminders",
                        tint = DaybookTheme.colors.inkPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (hasUnread) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 9.dp, end = 9.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(DaybookTheme.colors.accentSignal),
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(40.dp)
                        .spotlightTarget("top_more"),
                ) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = "More options",
                        tint = DaybookTheme.colors.inkPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = DaybookTheme.colors.bgSurface1,
                ) {
                    if (showOverflowItems) {
                        DropdownMenuItem(
                            text = { Text("Weekly Reports", style = DaybookTheme.typography.body, color = DaybookTheme.colors.inkPrimary) },
                            leadingIcon = { Icon(Icons.Outlined.BarChart, contentDescription = null, tint = DaybookTheme.colors.inkSecondary) },
                            onClick = {
                                menuExpanded = false
                                onOpenReports()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Settings & Themes", style = DaybookTheme.typography.body, color = DaybookTheme.colors.inkPrimary) },
                            leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null, tint = DaybookTheme.colors.inkSecondary) },
                            onClick = {
                                menuExpanded = false
                                onOpenSettings()
                            },
                        )
                        HorizontalDivider(color = DaybookTheme.colors.borderHairline.copy(alpha = 0.6f))
                    }
                    DropdownMenuItem(
                        text = { Text("Customize focus", style = DaybookTheme.typography.body, color = DaybookTheme.colors.inkPrimary) },
                        leadingIcon = { Icon(Icons.Outlined.Tune, contentDescription = null, tint = DaybookTheme.colors.inkSecondary) },
                        onClick = {
                            menuExpanded = false
                            onCustomizeFocus()
                        },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (isDark) "Switch to Light" else "Switch to Dark",
                                style = DaybookTheme.typography.body,
                                color = DaybookTheme.colors.inkPrimary,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = null,
                                tint = DaybookTheme.colors.inkSecondary,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleTheme()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassBottomBar(
    tabs: List<NavTab>,
    activeRouteKey: String,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeIndex = tabs.indexOfFirst { it.routeKey == activeRouteKey }.coerceAtLeast(0)
    val pillShape = RoundedCornerShape(32.dp)
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val sounds = LocalMomentumSounds.current
    val scope = rememberCoroutineScope()

    // Single Animatable read ONLY inside graphicsLayer (zero recomposition/relayout while scrubbing!)
    val pillOffsetPx = remember { Animatable(0f) }
    val pillScale = remember { Animatable(1f) }
    var hasSnappedInitially by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragHoverIndex by remember { mutableIntStateOf(activeIndex) }

    val latestTabs by rememberUpdatedState(tabs)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestActiveIndex by rememberUpdatedState(activeIndex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .frostedGlass(
                shape = pillShape,
                surfaceColor = DaybookTheme.colors.glassSurface.copy(alpha = 0.92f),
                elevation = 18.dp,
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
        val tabCount = tabs.size.coerceAtLeast(1)
        val tabWidth = maxWidth / tabCount
        val tabWidthPx = with(density) { tabWidth.toPx() }.coerceAtLeast(1f)
        val maxOffsetPx = ((tabCount - 1) * tabWidthPx).coerceAtLeast(0f)

        // Smoothly animate pill on tab clicks (or snap cleanly on very first layout)
        LaunchedEffect(activeIndex, tabWidthPx) {
            val targetPx = (activeIndex * tabWidthPx).coerceIn(0f, maxOffsetPx)
            if (!hasSnappedInitially) {
                pillOffsetPx.snapTo(targetPx)
                hasSnappedInitially = true
            } else if (!isDragging) {
                pillOffsetPx.animateTo(
                    targetValue = targetPx,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }

        val highlightedIndex = if (isDragging) dragHoverIndex else activeIndex

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(tabCount, tabWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            val idx = (startOffset.x / tabWidthPx).toInt().coerceIn(0, latestTabs.lastIndex)
                            dragHoverIndex = idx
                            isDragging = true
                            val clamped = (startOffset.x - tabWidthPx / 2f).coerceIn(0f, maxOffsetPx)
                            scope.launch {
                                pillOffsetPx.snapTo(clamped)
                                pillScale.animateTo(
                                    targetValue = 1.05f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val x = change.position.x
                            val clamped = (x - tabWidthPx / 2f).coerceIn(0f, maxOffsetPx)
                            scope.launch { pillOffsetPx.snapTo(clamped) }
                            val hovered = (x / tabWidthPx).toInt().coerceIn(0, latestTabs.lastIndex)
                            if (hovered != dragHoverIndex) {
                                dragHoverIndex = hovered
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                sounds?.play(MomentumSfx.UI_CLICK, volume = 0.48f)
                            }
                        },
                        onDragEnd = {
                            val targetIdx = dragHoverIndex.coerceIn(0, latestTabs.lastIndex)
                            val targetPx = (targetIdx * tabWidthPx).coerceIn(0f, maxOffsetPx)
                            isDragging = false
                            scope.launch {
                                pillScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                            scope.launch {
                                pillOffsetPx.animateTo(
                                    targetValue = targetPx,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                            if (targetIdx != latestActiveIndex) {
                                latestOnSelect(latestTabs[targetIdx])
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            val restorePx = (latestActiveIndex * tabWidthPx).coerceIn(0f, maxOffsetPx)
                            scope.launch {
                                pillScale.animateTo(1f)
                                pillOffsetPx.animateTo(
                                    targetValue = restorePx,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        },
                    )
                },
        ) {
            // Draw-phase-only gliding & draggable liquid frosted capsule pill
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = pillOffsetPx.value
                        scaleX = pillScale.value
                        scaleY = pillScale.value
                    }
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        DaybookTheme.colors.accentSignal.copy(
                            alpha = when {
                                isDragging && DaybookTheme.colors.isDark -> 0.28f
                                DaybookTheme.colors.isDark -> 0.20f
                                isDragging -> 0.20f
                                else -> 0.13f
                            },
                        ),
                    )
                    .border(
                        width = 1.dp,
                        color = DaybookTheme.colors.accentSignal.copy(
                            alpha = when {
                                isDragging -> 0.55f
                                DaybookTheme.colors.isDark -> 0.32f
                                else -> 0.22f
                            },
                        ),
                        shape = RoundedCornerShape(26.dp),
                    ),
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { idx, tab ->
                    val selected = idx == highlightedIndex
                    val iconColor by animateColorAsState(
                        targetValue = if (selected) DaybookTheme.colors.accentSignal else DaybookTheme.colors.inkMuted,
                        animationSpec = tween(140),
                        label = "tabIconColor",
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.inkMuted,
                        animationSpec = tween(140),
                        label = "tabLabelColor",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .spotlightTarget("nav_tab_${tab.routeKey}")
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (!selected) sounds?.play(MomentumSfx.UI_CLICK, volume = 0.6f)
                                    onSelect(tab)
                                },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = iconColor,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = DaybookTheme.typography.navLabel,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalSearchOverlay(
    results: List<com.momentum.core.model.GlobalSearchResult>,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSelectResult: (com.momentum.core.model.GlobalSearchResult) -> Unit,
) {
    var query by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DaybookTheme.colors.bgCanvas)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Search",
                    style = DaybookTheme.typography.screenTitle,
                    color = DaybookTheme.colors.inkPrimary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close search", tint = DaybookTheme.colors.inkPrimary)
                }
            }
            DaybookTextField(
                value = query,
                onValueChange = {
                    query = it
                    onQueryChange(it)
                },
                placeholder = "Search tasks, subjects, events, logs",
                leading = { Icon(Icons.Outlined.Search, contentDescription = null, tint = DaybookTheme.colors.inkMuted) },
            )
            HairlineDivider()
            if (query.isBlank()) {
                DaybookEmptyState(
                    message = "Type to search your planner.",
                    subtitle = "Searches run privately on your device.",
                )
            } else if (results.isEmpty()) {
                DaybookEmptyState(message = "No matching items found.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(results, key = { it.id }) { res ->
                        HairlineCard(onClick = { onSelectResult(res) }, contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(res.title, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                                    Text(res.subtitle, style = DaybookTheme.typography.bodySmall, color = DaybookTheme.colors.inkSecondary)
                                }
                                DaybookStatusBadge(text = res.type.label, accentColor = DaybookTheme.colors.accentSlate)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemindersSheet(
    reminders: List<ActiveReminderItem>,
    remindersEnabled: Boolean,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DaybookTheme.colors.bgSurface1,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Reminders", style = DaybookTheme.typography.editorialHeadline, color = DaybookTheme.colors.inkPrimary)
            if (!remindersEnabled) {
                Text(
                    "Local notifications are paused. Turn them on in Settings whenever you’re ready.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
            }
            if (reminders.isEmpty()) {
                DaybookEmptyState(message = "You’re all caught up.")
            } else {
                reminders.forEach { item ->
                    HairlineCard(
                        backgroundColor = DaybookTheme.colors.bgCanvas,
                        borderColor = if (item.isOverdue) DaybookTheme.colors.accentDanger else DaybookTheme.colors.borderHairline,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Text(item.title, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                        Text(
                            item.subtitle,
                            style = DaybookTheme.typography.bodySmall,
                            color = if (item.isOverdue) DaybookTheme.colors.accentDanger else DaybookTheme.colors.inkSecondary,
                        )
                    }
                }
            }
            Text(
                text = "Notification settings →",
                style = DaybookTheme.typography.buttonLabel,
                color = DaybookTheme.colors.accentSignal,
                modifier = Modifier
                    .clickable(onClick = onOpenSettings)
                    .padding(vertical = 6.dp),
            )
        }
    }
}

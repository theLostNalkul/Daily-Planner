package com.momentum.planner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.momentum.core.designsystem.components.DaybookEmptyState
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.designsystem.theme.MomentumTheme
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
    NavTab(MomentumRoute.Dashboard, "Dashboard", "Dashboard", "Momentum", Icons.Outlined.Dashboard, true),
    NavTab(MomentumRoute.Tasks, "Tasks", "Tasks", "Tasks", Icons.Outlined.CheckBox, true),
    NavTab(MomentumRoute.Academics, "Academics", "Academics", "Academics", Icons.Outlined.MenuBook, true),
    NavTab(MomentumRoute.Health, "Health", "Health", "Health & Habits", Icons.Outlined.FavoriteBorder, true),
    NavTab(MomentumRoute.Calendar, "Calendar", "Calendar", "Calendar", Icons.Outlined.CalendarMonth, true),
    NavTab(MomentumRoute.Reports, "Reports", "Reports", "Weekly Reports", Icons.Outlined.BarChart, false),
    NavTab(MomentumRoute.Settings, "Settings", "Settings", "Settings", Icons.Outlined.Settings, false),
)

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
                )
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
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteStr = backStackEntry?.destination?.route.orEmpty()
    val activeTab = allTabs.firstOrNull { currentRouteStr.endsWith(it.routeKey) } ?: allTabs.first()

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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DaybookTheme.colors.bgCanvas),
    ) {
        val useRail = maxWidth >= 600.dp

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
                    allTabs.forEach { tab ->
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
                                indicatorColor = DaybookTheme.colors.accentSignal.copy(alpha = 0.12f),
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

            Scaffold(
                containerColor = DaybookTheme.colors.bgCanvas,
                topBar = {
                    MomentumTopBar(
                        dateLabel = state.todayLabel,
                        title = activeTab.title,
                        isDark = isDark,
                        showSecondaryNavActions = !useRail,
                        hasUnread = state.hasActiveIndicator,
                        onOpenSearch = { showSearch = true },
                        onOpenNotifications = { showNotifications = true },
                        onToggleTheme = onToggleTheme,
                        onOpenReports = { navigateTo(MomentumRoute.Reports) },
                        onOpenSettings = { navigateTo(MomentumRoute.Settings) },
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        MomentumBottomBar(
                            tabs = allTabs.filter { it.isCoreBottomTab },
                            activeRouteKey = activeTab.routeKey,
                            onSelect = { navigateTo(it.route) },
                        )
                    }
                },
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = MomentumRoute.Dashboard,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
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
                        SettingsScreen(onReplayWalkthrough = onReplayWalkthrough)
                    }
                }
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

    if (!state.preferences.hasCompletedWalkthrough) {
        WalkthroughOverlay(
            onNavigateTo = { navigateTo(it) },
            onFinish = onCompleteWalkthrough,
        )
    }
}

@Composable
private fun MomentumTopBar(
    dateLabel: String,
    title: String,
    isDark: Boolean,
    showSecondaryNavActions: Boolean,
    hasUnread: Boolean,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DaybookTheme.colors.bgCanvas)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MicroLabel(text = dateLabel)
                Text(
                    text = title,
                    style = DaybookTheme.typography.screenTitle,
                    color = DaybookTheme.colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Outlined.Search, contentDescription = "Global search", tint = DaybookTheme.colors.inkPrimary)
            }
            Box {
                IconButton(onClick = onOpenNotifications) {
                    Icon(Icons.Outlined.Notifications, contentDescription = "Reminders", tint = DaybookTheme.colors.inkPrimary)
                }
                if (hasUnread) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 11.dp, end = 11.dp)
                            .size(7.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(DaybookTheme.colors.accentSignal),
                    )
                }
            }
            if (showSecondaryNavActions) {
                IconButton(onClick = onOpenReports) {
                    Icon(Icons.Outlined.BarChart, contentDescription = "Weekly Reports", tint = DaybookTheme.colors.inkPrimary)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = DaybookTheme.colors.inkPrimary)
                }
            }
            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = if (isDark) "Switch to Daybook Light" else "Switch to Graphite Dark",
                    tint = DaybookTheme.colors.inkPrimary,
                )
            }
        }
        HairlineDivider()
    }
}

@Composable
private fun MomentumBottomBar(
    tabs: List<NavTab>,
    activeRouteKey: String,
    onSelect: (NavTab) -> Unit,
) {
    val activeIndex = tabs.indexOfFirst { it.routeKey == activeRouteKey }.coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DaybookTheme.colors.bgSurface1)
            .navigationBarsPadding(),
    ) {
        HairlineDivider()
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
        ) {
            val tabWidth = maxWidth / tabs.size.coerceAtLeast(1)
            val restIndicatorWidth = 22.dp
            val targetStart = tabWidth * activeIndex + (tabWidth - restIndicatorWidth) / 2
            val targetEnd = targetStart + restIndicatorWidth

            // Asymmetric spring stiffness causes the bar to stretch/deform mid-transit and settle cleanly
            val animatedStart by animateDpAsState(
                targetValue = targetStart,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "tabIndicatorStart",
            )
            val animatedEnd by animateDpAsState(
                targetValue = targetEnd,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "tabIndicatorEnd",
            )
            val leftEdge = minOf(animatedStart, animatedEnd)
            val barWidth = (maxOf(animatedStart, animatedEnd) - leftEdge).coerceAtLeast(16.dp)

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = activeRouteKey == tab.routeKey
                    val color = if (selected) DaybookTheme.colors.accentSignal else DaybookTheme.colors.inkMuted
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelect(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = color,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = DaybookTheme.typography.navLabel,
                            color = if (selected) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            // Sliding & deforming active tab underline bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 8.dp)
                    .offset(x = leftEdge)
                    .width(barWidth)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(DaybookTheme.colors.accentSignal),
            )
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
                    text = "Global search",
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
                placeholder = "Search tasks, subjects, assignments, events, logs",
                leading = { Icon(Icons.Outlined.Search, contentDescription = null, tint = DaybookTheme.colors.inkMuted) },
            )
            HairlineDivider()
            if (query.isBlank()) {
                DaybookEmptyState(
                    message = "Type to search your local workspace.",
                    subtitle = "Queries run entirely on-device across Room tables.",
                )
            } else if (results.isEmpty()) {
                DaybookEmptyState(message = "No matching records found.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(results, key = { it.id }) { res ->
                        HairlineCard(onClick = { onSelectResult(res) }, contentPadding = PaddingValues(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(res.title, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                                    Text(res.subtitle, style = DaybookTheme.typography.monoSmall, color = DaybookTheme.colors.inkSecondary)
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
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Reminders & notifications", style = DaybookTheme.typography.editorialHeadline, color = DaybookTheme.colors.inkPrimary)
            if (!remindersEnabled) {
                Text(
                    "Local Android notifications are currently paused. Enable them in Settings for AlarmManager + WorkManager delivery.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
            }
            if (reminders.isEmpty()) {
                DaybookEmptyState(message = "No active reminders or overdue items.")
            } else {
                reminders.forEach { item ->
                    HairlineCard(
                        backgroundColor = DaybookTheme.colors.bgCanvas,
                        borderColor = if (item.isOverdue) DaybookTheme.colors.accentSignal else DaybookTheme.colors.borderHairline,
                        contentPadding = PaddingValues(12.dp),
                    ) {
                        Text(item.title, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                        Text(
                            item.subtitle,
                            style = DaybookTheme.typography.monoSmall,
                            color = if (item.isOverdue) DaybookTheme.colors.accentSignal else DaybookTheme.colors.inkSecondary,
                        )
                    }
                }
            }
            Text(
                text = "Configure notification channels in Settings →",
                style = DaybookTheme.typography.monoSmall,
                color = DaybookTheme.colors.accentSignal,
                modifier = Modifier
                    .clickable(onClick = onOpenSettings)
                    .padding(vertical = 6.dp),
            )
        }
    }
}

package com.momentum.feature.settings

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentum.core.designsystem.components.DaybookChip
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.ThemeMode
import com.momentum.core.notifications.MomentumNotificationChannels
import java.time.LocalTime

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.preferences
    val context = LocalContext.current

    var waterTargetInput by remember(prefs.waterTargetMl) { mutableStateOf(prefs.waterTargetMl.toString()) }
    var hasNotifPerm by remember { mutableStateOf(MomentumNotificationChannels.hasNotificationPermission(context)) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPerm = granted
        if (granted) {
            viewModel.updatePreferences { it.copy(remindersEnabled = true) }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) viewModel.exportTasksCsvToUri(context, uri)
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) viewModel.exportBackupJsonToUri(context, uri)
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.restoreBackupJsonFromUri(context, uri)
    }

    fun pickTime(current: String, onPicked: (String) -> Unit) {
        val parsed = runCatching { LocalTime.parse(current) }.getOrElse { LocalTime.of(7, 0) }
        TimePickerDialog(
            context,
            { _, h, m -> onPicked(String.format("%02d:%02d", h, m)) },
            parsed.hour,
            parsed.minute,
            true,
        ).show()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DaybookTheme.colors.bgCanvas),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Preferences
        item {
            HairlineCard {
                MicroLabel("Preferences")
                Spacer(modifier = Modifier.height(2.dp))
                Text("Daily targets", style = DaybookTheme.typography.sectionTitle, color = DaybookTheme.colors.inkPrimary)
                Spacer(modifier = Modifier.height(14.dp))

                TimePreferenceRow(
                    label = "Wake-up target",
                    timeValue = prefs.wakeTarget,
                    onClick = { pickTime(prefs.wakeTarget) { v -> viewModel.updatePreferences { it.copy(wakeTarget = v) } } },
                )
                HairlineDivider(modifier = Modifier.padding(vertical = 10.dp))
                TimePreferenceRow(
                    label = "Bedtime",
                    timeValue = prefs.bedtimeTarget,
                    onClick = { pickTime(prefs.bedtimeTarget) { v -> viewModel.updatePreferences { it.copy(bedtimeTarget = v) } } },
                )
                HairlineDivider(modifier = Modifier.padding(vertical = 10.dp))

                MicroLabel("Water target (ml)")
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    DaybookTextField(
                        value = waterTargetInput,
                        onValueChange = { v -> waterTargetInput = v.filter { it.isDigit() } },
                        placeholder = "3000",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = DaybookTheme.typography.monoBody,
                        modifier = Modifier.weight(1f),
                    )
                    DaybookPrimaryButton(
                        text = "Apply",
                        enabled = (waterTargetInput.toIntOrNull() ?: 0) >= 250,
                        onClick = {
                            val ml = waterTargetInput.toIntOrNull() ?: return@DaybookPrimaryButton
                            viewModel.updatePreferences { it.copy(waterTargetMl = ml.coerceAtLeast(250)) }
                        },
                    )
                }
            }
        }

        // 2. Appearance
        item {
            HairlineCard {
                MicroLabel("Appearance")
                Spacer(modifier = Modifier.height(2.dp))
                Text("Daybook polarity", style = DaybookTheme.typography.sectionTitle, color = DaybookTheme.colors.inkPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        DaybookChip(
                            label = mode.label.substringAfter(" ").takeIf { mode != ThemeMode.SYSTEM } ?: "System",
                            selected = prefs.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 3. Local Notifications
        item {
            HairlineCard {
                MicroLabel("Android-native reminders")
                Spacer(modifier = Modifier.height(2.dp))
                Text("Local notifications", style = DaybookTheme.typography.sectionTitle, color = DaybookTheme.colors.inkPrimary)
                Spacer(modifier = Modifier.height(10.dp))

                if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    DaybookPrimaryButton(
                        text = "Enable notifications",
                        onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                ToggleRow(
                    label = "Daily reminders",
                    checked = prefs.remindersEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled && !hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.updatePreferences { it.copy(remindersEnabled = enabled) }
                        }
                    },
                )
                HairlineDivider(modifier = Modifier.padding(vertical = 8.dp))
                ToggleRow(
                    label = "Wake-up Target",
                    checked = prefs.channelWakeEnabled,
                    enabled = prefs.remindersEnabled,
                    onCheckedChange = { v -> viewModel.updatePreferences { it.copy(channelWakeEnabled = v) } },
                )
                ToggleRow(
                    label = "Bedtime / Night Brushing",
                    checked = prefs.channelBedtimeEnabled,
                    enabled = prefs.remindersEnabled,
                    onCheckedChange = { v -> viewModel.updatePreferences { it.copy(channelBedtimeEnabled = v) } },
                )
                ToggleRow(
                    label = "Hydration Nudges",
                    checked = prefs.channelHydrationEnabled,
                    enabled = prefs.remindersEnabled,
                    onCheckedChange = { v -> viewModel.updatePreferences { it.copy(channelHydrationEnabled = v) } },
                )
                ToggleRow(
                    label = "Task & Assignment Deadlines",
                    checked = prefs.channelDeadlinesEnabled,
                    enabled = prefs.remindersEnabled,
                    onCheckedChange = { v -> viewModel.updatePreferences { it.copy(channelDeadlinesEnabled = v) } },
                )
                ToggleRow(
                    label = "Personal Events",
                    checked = prefs.channelEventsEnabled,
                    enabled = prefs.remindersEnabled,
                    onCheckedChange = { v -> viewModel.updatePreferences { it.copy(channelEventsEnabled = v) } },
                )
            }
        }

        // 4. Data & Local Backup (Zero Cloud / Zero Sign-In)
        item {
            HairlineCard {
                MicroLabel("Data portability")
                Spacer(modifier = Modifier.height(2.dp))
                Text("Data & local backup", style = DaybookTheme.typography.sectionTitle, color = DaybookTheme.colors.inkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Export or restore everything via Android Storage Access Framework. No accounts or internet required.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
                Spacer(modifier = Modifier.height(14.dp))
                DaybookSecondaryButton(
                    text = "Export all tasks CSV",
                    onClick = { exportCsvLauncher.launch("momentum_tasks_${DateUtils.todayIso()}.csv") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                DaybookSecondaryButton(
                    text = "Export full local backup (JSON)",
                    onClick = { exportJsonLauncher.launch("momentum_backup_${DateUtils.todayIso()}.json") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                DaybookPrimaryButton(
                    text = "Restore backup (JSON)",
                    onClick = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                )
                state.statusMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = msg,
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.accentSage,
                    )
                }
            }
        }

        // 5. Local Workspace Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MicroLabel("Local workspace · All data stored privately on this device")
                Text(
                    text = "No cloud sync · No sign-in · Zero INTERNET permission",
                    style = DaybookTheme.typography.monoSmall,
                    color = DaybookTheme.colors.inkMuted,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun TimePreferenceRow(
    label: String,
    timeValue: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
        Text(
            text = timeValue,
            style = DaybookTheme.typography.kpiValue,
            color = DaybookTheme.colors.accentSignal,
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = DaybookTheme.typography.bodySmall,
            color = if (enabled) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.inkMuted,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DaybookTheme.colors.inkOnAccent,
                checkedTrackColor = DaybookTheme.colors.accentSage,
                uncheckedThumbColor = DaybookTheme.colors.inkMuted,
                uncheckedTrackColor = DaybookTheme.colors.bgSurface2,
                uncheckedBorderColor = DaybookTheme.colors.borderHairline,
            ),
        )
    }
}

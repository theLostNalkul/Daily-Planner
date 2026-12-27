package com.momentum.feature.settings

import android.Manifest
import android.app.TimePickerDialog
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentum.core.designsystem.audio.LocalMomentumSounds
import com.momentum.core.designsystem.audio.MomentumSfx
import com.momentum.core.designsystem.components.DaybookChip
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.designsystem.theme.contrastInkFor
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.FocusModule
import com.momentum.core.model.ThemeMode
import com.momentum.core.notifications.MomentumNotificationChannels
import java.time.LocalTime

private data class FaqItem(val question: String, val answer: String)

private val faqItems = listOf(
    FaqItem(
        "How do I earn more streak freezes?",
        "You start with 2 freezes. Every completed full ISO week (Mon–Sun) where your habit consistency is 80% or higher automatically grants +1 freeze (up to 5 stored freezes). Freezes also auto-apply at EOD if you miss checking in on a day while holding an active streak, and you can toggle auto-apply off in Settings."
    ),
    FaqItem(
        "Do streak freezes inflate my habit consistency %?",
        "No. Freezes bridge a missed day so your streak count does not reset to zero, without adding fake check-offs to your consistency percentage."
    ),
    FaqItem(
        "Does completing a recurring task change future dates?",
        "No. Each recurring task stores a base template plus separate per-date occurrence rows. Completing, skipping, or rescheduling today never modifies tomorrow or future instances."
    ),
    FaqItem(
        "Why are Syllabus, Assessments, and Assignments separate?",
        "Momentum deliberately never blends them into one ambiguous average. Each metric has its own denominator so you can clearly distinguish syllabus coverage from graded exam performance and assignment completion."
    ),
    FaqItem(
        "How is my Daily Productivity % calculated?",
        "Daily Productivity % is 50% Task completion % + 50% capped Water progress %. If 0 tasks are scheduled today, it equals your capped Water progress %. Full formulas are in Weekly Reports → Calculation formulas and denominators."
    ),
    FaqItem(
        "How do backups work without a cloud account?",
        "Everything lives locally in Room + DataStore on your device with zero INTERNET permission. Use Export all tasks CSV or Export full local backup (JSON) below to save files via Android's file picker, and Restore backup (JSON) to import them."
    ),
    FaqItem(
        "Can I replace the home-screen app icon at runtime?",
        "Android locks an installed app's home-screen launcher bitmap inside the APK. You can preview and validate any custom image here against launcher requirements (432×432 PNG, 1:1 square), or replace the files under app/src/main/res/ and rebuild the APK."
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onReplayWalkthrough: () -> Unit = {},
    onCustomizeFocus: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.preferences
    val context = LocalContext.current
    val sounds = LocalMomentumSounds.current

    var waterTargetInput by remember(prefs.waterTargetMl) { mutableStateOf(prefs.waterTargetMl.toString()) }
    var hasNotifPerm by remember { mutableStateOf(MomentumNotificationChannels.hasNotificationPermission(context)) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showIconDetails by remember { mutableStateOf(false) }
    var showHelpFaq by remember { mutableStateOf(false) }

    var previewIconBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var iconValidationText by remember { mutableStateOf<String?>(null) }

    val iconPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) {
                        previewIconBitmap = bmp.asImageBitmap()
                        val square = bmp.width == bmp.height
                        val sizeOk = bmp.width >= 432 && bmp.height >= 432
                        iconValidationText = buildString {
                            append("${bmp.width}×${bmp.height} px · ")
                            append(if (square && sizeOk) "Meets launcher requirements! " else "Recommended: 432×432+ square PNG. ")
                            append("Preview shown above; rebuild APK to update home-screen icon.")
                        }
                    } else {
                        iconValidationText = "Could not decode image file."
                    }
                }
            }.onFailure {
                iconValidationText = "Failed to load image: ${it.message}"
            }
        }
    }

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
            .background(androidx.compose.ui.graphics.Color.Transparent),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 0. Your Workspace (enabled modules)
        item {
            HairlineCard {
                MicroLabel("Personalization")
                Spacer(modifier = Modifier.height(4.dp))
                Text("Your workspace", style = DaybookTheme.typography.sectionTitle, color = DaybookTheme.colors.inkPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose which areas appear in your tabs and Today view. Hidden data stays safely saved.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FocusModule.entries.forEach { mod ->
                        DaybookChip(
                            label = mod.label,
                            selected = mod in prefs.enabledModules,
                            onClick = { viewModel.toggleModule(mod) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                DaybookSecondaryButton(
                    text = "Open first-run goal picker",
                    onClick = onCustomizeFocus,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // 1. Preferences
        item {
            HairlineCard {
                MicroLabel("Preferences")
                Spacer(modifier = Modifier.height(6.dp))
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

                HairlineDivider(modifier = Modifier.padding(vertical = 12.dp))
                ToggleRow(
                    label = "Auto-apply streak freeze on missed days",
                    checked = prefs.autoApplyStreakFreeze,
                    onCheckedChange = viewModel::setAutoApplyStreakFreeze,
                )
                Text(
                    text = "Earn +1 freeze every completed full week with ≥80% habit consistency (cap 5).",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkMuted,
                )
            }
        }

        // 2. Appearance (Theme + Secondary Accent Color + Custom Icon)
        item {
            HairlineCard {
                MicroLabel("Appearance")
                Spacer(modifier = Modifier.height(6.dp))
                Text("Theme", style = DaybookTheme.typography.sectionTitle, color = DaybookTheme.colors.inkPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        ThemeMode.SYSTEM to "System",
                        ThemeMode.LIGHT to "Light",
                        ThemeMode.DARK to "Dark",
                        ThemeMode.DARK_NIGHT to "OLED Black",
                    ).forEach { (mode, label) ->
                        DaybookChip(
                            label = label,
                            selected = prefs.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                        )
                    }
                }

                HairlineDivider(modifier = Modifier.padding(vertical = 14.dp))

                // Secondary accent color picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showColorPicker = !showColorPicker },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(1.dp, DaybookTheme.colors.borderHairline, CircleShape)
                                .background(DaybookTheme.colors.accentSignal),
                        )
                        Column {
                            Text("Secondary accent color", style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                            Text(
                                text = prefs.customAccentHex ?: "Default",
                                style = DaybookTheme.typography.monoSmall,
                                color = DaybookTheme.colors.inkSecondary,
                            )
                        }
                    }
                    Icon(
                        imageVector = if (showColorPicker) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = DaybookTheme.colors.inkPrimary,
                    )
                }
                AnimatedVisibility(visible = showColorPicker) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        AccentColorPicker(
                            currentHex = prefs.customAccentHex,
                            onApplyHex = { hex ->
                                viewModel.setCustomAccentHex(hex)
                                showColorPicker = false
                            },
                        )
                    }
                }

                HairlineDivider(modifier = Modifier.padding(vertical = 14.dp))

                // Custom App Icon section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showIconDetails = !showIconDetails },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Custom app icon", style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                        Text("Requirements & image validator", style = DaybookTheme.typography.monoSmall, color = DaybookTheme.colors.inkSecondary)
                    }
                    Icon(
                        imageVector = if (showIconDetails) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = DaybookTheme.colors.inkPrimary,
                    )
                }
                AnimatedVisibility(visible = showIconDetails) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "• Adaptive foreground: 432×432 px PNG (1:1 square, centered inside inner safe zone)\n" +
                                "• Legacy fallbacks: 48, 72, 96, 144, 192 px PNG\n" +
                                "• Format: PNG or WebP (transparent or full-bleed background)\n" +
                                "• Android locks installed launcher icons inside the APK; pick an image below to preview and validate it.",
                            style = DaybookTheme.typography.bodySmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                        if (previewIconBitmap != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    bitmap = previewIconBitmap!!,
                                    contentDescription = "Rounded square icon preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(14.dp)),
                                )
                                Image(
                                    bitmap = previewIconBitmap!!,
                                    contentDescription = "Circle icon preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, DaybookTheme.colors.borderHairline, CircleShape),
                                )
                            }
                        }
                        iconValidationText?.let {
                            Text(it, style = DaybookTheme.typography.monoSmall, color = DaybookTheme.colors.accentSignal)
                        }
                        DaybookSecondaryButton(
                            text = "Select custom icon image",
                            onClick = { iconPickerLauncher.launch(arrayOf("image/png", "image/jpeg", "image/webp")) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // 3. Help & FAQ + Replay Walkthrough
        item {
            HairlineCard(contentPadding = PaddingValues(0.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHelpFaq = !showHelpFaq }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        MicroLabel("Help & FAQ")
                        Text("How Momentum works", style = DaybookTheme.typography.sectionTitle, color = DaybookTheme.colors.inkPrimary)
                    }
                    Icon(
                        imageVector = if (showHelpFaq) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = DaybookTheme.colors.inkPrimary,
                    )
                }
                AnimatedVisibility(visible = showHelpFaq) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HairlineDivider()
                        faqItems.forEach { faq ->
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(faq.question, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                                Text(faq.answer, style = DaybookTheme.typography.bodySmall, color = DaybookTheme.colors.inkSecondary)
                            }
                        }
                        HairlineDivider()
                        DaybookSecondaryButton(
                            text = "Replay UI walkthrough",
                            onClick = onReplayWalkthrough,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // 3.5 Sound Effects & Preview
        item {
            HairlineCard {
                MicroLabel("Feedback")
                Spacer(modifier = Modifier.height(4.dp))
                Text("Sound effects", style = DaybookTheme.typography.sectionTitle, color = DaybookTheme.colors.inkPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                ToggleRow(
                    label = "Play subtle UI sounds",
                    checked = prefs.soundEffectsEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.setSoundEffectsEnabled(enabled)
                        if (enabled) sounds?.play(MomentumSfx.UI_CLICK, ignoreEnabled = true)
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap any pill below to preview:",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MomentumSfx.entries.forEach { sfx ->
                        DaybookChip(
                            label = sfx.label,
                            selected = false,
                            onClick = { sounds?.play(sfx, ignoreEnabled = true) },
                        )
                    }
                }
            }
        }

        // 4. Local Notifications
        item {
            HairlineCard {
                MicroLabel("Android-native reminders")
                Spacer(modifier = Modifier.height(6.dp))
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

        // 5. Data & Local Backup
        item {
            HairlineCard {
                MicroLabel("Data portability")
                Spacer(modifier = Modifier.height(6.dp))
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

        // 6. Local Workspace Footer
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
        val accent = DaybookTheme.colors.accentSignal
        val sounds = LocalMomentumSounds.current
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = { next ->
                sounds?.play(MomentumSfx.UI_CLICK, volume = 0.55f)
                onCheckedChange(next)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = contrastInkFor(accent),
                checkedTrackColor = accent,
                checkedBorderColor = accent,
                uncheckedThumbColor = DaybookTheme.colors.inkMuted,
                uncheckedTrackColor = DaybookTheme.colors.bgSurface2,
                uncheckedBorderColor = DaybookTheme.colors.borderHairline,
                disabledCheckedThumbColor = contrastInkFor(accent).copy(alpha = 0.65f),
                disabledCheckedTrackColor = accent.copy(alpha = 0.30f),
                disabledCheckedBorderColor = accent.copy(alpha = 0.25f),
                disabledUncheckedThumbColor = DaybookTheme.colors.inkMuted.copy(alpha = 0.45f),
                disabledUncheckedTrackColor = DaybookTheme.colors.bgSurface1,
                disabledUncheckedBorderColor = DaybookTheme.colors.borderHairline.copy(alpha = 0.55f),
            ),
        )
    }
}

package com.momentum.core.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.momentum.core.model.FocusModule
import com.momentum.core.model.MomentumPreferences
import com.momentum.core.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.momentumDataStore by preferencesDataStore(name = "momentum_preferences")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val WAKE_TARGET = stringPreferencesKey("wake_target")
        val BEDTIME_TARGET = stringPreferencesKey("bedtime_target")
        val WATER_TARGET_ML = intPreferencesKey("water_target_ml")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CUSTOM_ACCENT_HEX = stringPreferencesKey("custom_accent_hex")
        val AUTO_APPLY_FREEZE = booleanPreferencesKey("auto_apply_streak_freeze")
        val HAS_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val ENABLED_MODULES = stringPreferencesKey("enabled_modules")
        val HAS_WALKTHROUGH = booleanPreferencesKey("has_completed_walkthrough")
        val SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")
        val CUSTOM_ICON_URI = stringPreferencesKey("custom_icon_preview_uri")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val CH_WAKE = booleanPreferencesKey("ch_wake")
        val CH_BEDTIME = booleanPreferencesKey("ch_bedtime")
        val CH_HYDRATION = booleanPreferencesKey("ch_hydration")
        val CH_DEADLINES = booleanPreferencesKey("ch_deadlines")
        val CH_EVENTS = booleanPreferencesKey("ch_events")
        val HYDRATION_INTERVAL = intPreferencesKey("hydration_interval_min")
        val LAST_SNAPSHOT_WEEK = stringPreferencesKey("last_snapshot_week")
    }

    val preferences: Flow<MomentumPreferences> = context.momentumDataStore.data.map { p ->
        MomentumPreferences(
            wakeTarget = p[Keys.WAKE_TARGET] ?: "07:00",
            bedtimeTarget = p[Keys.BEDTIME_TARGET] ?: "22:30",
            waterTargetMl = (p[Keys.WATER_TARGET_ML] ?: 3000).coerceAtLeast(250),
            themeMode = p[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            customAccentHex = p[Keys.CUSTOM_ACCENT_HEX],
            autoApplyStreakFreeze = p[Keys.AUTO_APPLY_FREEZE] ?: true,
            hasCompletedOnboarding = p[Keys.HAS_ONBOARDING] ?: false,
            enabledModules = decodeModules(p[Keys.ENABLED_MODULES]),
            hasCompletedWalkthrough = p[Keys.HAS_WALKTHROUGH] ?: false,
            soundEffectsEnabled = p[Keys.SOUND_EFFECTS_ENABLED] ?: true,
            customIconPreviewUri = p[Keys.CUSTOM_ICON_URI],
            remindersEnabled = p[Keys.REMINDERS_ENABLED] ?: false,
            channelWakeEnabled = p[Keys.CH_WAKE] ?: true,
            channelBedtimeEnabled = p[Keys.CH_BEDTIME] ?: true,
            channelHydrationEnabled = p[Keys.CH_HYDRATION] ?: true,
            channelDeadlinesEnabled = p[Keys.CH_DEADLINES] ?: true,
            channelEventsEnabled = p[Keys.CH_EVENTS] ?: true,
            hydrationIntervalMinutes = (p[Keys.HYDRATION_INTERVAL] ?: 120).coerceIn(30, 360),
            lastSnapshotWeek = p[Keys.LAST_SNAPSHOT_WEEK],
        )
    }

    suspend fun getSnapshot(): MomentumPreferences = preferences.first()

    suspend fun update(transform: (MomentumPreferences) -> MomentumPreferences) {
        context.momentumDataStore.edit { p ->
            val current = MomentumPreferences(
                wakeTarget = p[Keys.WAKE_TARGET] ?: "07:00",
                bedtimeTarget = p[Keys.BEDTIME_TARGET] ?: "22:30",
                waterTargetMl = (p[Keys.WATER_TARGET_ML] ?: 3000).coerceAtLeast(250),
                themeMode = p[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,
                customAccentHex = p[Keys.CUSTOM_ACCENT_HEX],
                autoApplyStreakFreeze = p[Keys.AUTO_APPLY_FREEZE] ?: true,
                hasCompletedOnboarding = p[Keys.HAS_ONBOARDING] ?: false,
                enabledModules = decodeModules(p[Keys.ENABLED_MODULES]),
                hasCompletedWalkthrough = p[Keys.HAS_WALKTHROUGH] ?: false,
                soundEffectsEnabled = p[Keys.SOUND_EFFECTS_ENABLED] ?: true,
                customIconPreviewUri = p[Keys.CUSTOM_ICON_URI],
                remindersEnabled = p[Keys.REMINDERS_ENABLED] ?: false,
                channelWakeEnabled = p[Keys.CH_WAKE] ?: true,
                channelBedtimeEnabled = p[Keys.CH_BEDTIME] ?: true,
                channelHydrationEnabled = p[Keys.CH_HYDRATION] ?: true,
                channelDeadlinesEnabled = p[Keys.CH_DEADLINES] ?: true,
                channelEventsEnabled = p[Keys.CH_EVENTS] ?: true,
                hydrationIntervalMinutes = (p[Keys.HYDRATION_INTERVAL] ?: 120).coerceIn(30, 360),
                lastSnapshotWeek = p[Keys.LAST_SNAPSHOT_WEEK],
            )
            val next = transform(current)
            p[Keys.WAKE_TARGET] = next.wakeTarget
            p[Keys.BEDTIME_TARGET] = next.bedtimeTarget
            p[Keys.WATER_TARGET_ML] = next.waterTargetMl.coerceAtLeast(250)
            p[Keys.THEME_MODE] = next.themeMode.name
            if (next.customAccentHex != null) {
                p[Keys.CUSTOM_ACCENT_HEX] = next.customAccentHex!!
            } else {
                p.remove(Keys.CUSTOM_ACCENT_HEX)
            }
            p[Keys.AUTO_APPLY_FREEZE] = next.autoApplyStreakFreeze
            p[Keys.HAS_ONBOARDING] = next.hasCompletedOnboarding
            p[Keys.ENABLED_MODULES] = encodeModules(next.enabledModules)
            p[Keys.HAS_WALKTHROUGH] = next.hasCompletedWalkthrough
            p[Keys.SOUND_EFFECTS_ENABLED] = next.soundEffectsEnabled
            if (next.customIconPreviewUri != null) {
                p[Keys.CUSTOM_ICON_URI] = next.customIconPreviewUri!!
            } else {
                p.remove(Keys.CUSTOM_ICON_URI)
            }
            p[Keys.REMINDERS_ENABLED] = next.remindersEnabled
            p[Keys.CH_WAKE] = next.channelWakeEnabled
            p[Keys.CH_BEDTIME] = next.channelBedtimeEnabled
            p[Keys.CH_HYDRATION] = next.channelHydrationEnabled
            p[Keys.CH_DEADLINES] = next.channelDeadlinesEnabled
            p[Keys.CH_EVENTS] = next.channelEventsEnabled
            p[Keys.HYDRATION_INTERVAL] = next.hydrationIntervalMinutes.coerceIn(30, 360)
            if (next.lastSnapshotWeek != null) {
                p[Keys.LAST_SNAPSHOT_WEEK] = next.lastSnapshotWeek!!
            } else {
                p.remove(Keys.LAST_SNAPSHOT_WEEK)
            }
        }
    }

    suspend fun replaceAll(prefs: MomentumPreferences) {
        update { prefs }
    }

    private fun decodeModules(raw: String?): Set<FocusModule> {
        if (raw.isNullOrBlank()) return FocusModule.entries.toSet()
        val parsed = raw.split(",")
            .mapNotNull { token -> runCatching { FocusModule.valueOf(token.trim()) }.getOrNull() }
            .toSet()
        return parsed.ifEmpty { FocusModule.entries.toSet() }
    }

    private fun encodeModules(modules: Set<FocusModule>): String {
        val safe = modules.ifEmpty { FocusModule.entries.toSet() }
        return safe.joinToString(",") { it.name }
    }
}

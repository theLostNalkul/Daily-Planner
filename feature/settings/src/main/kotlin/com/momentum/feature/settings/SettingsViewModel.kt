package com.momentum.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.model.FocusModule
import com.momentum.core.model.MomentumPreferences
import com.momentum.core.model.ThemeMode
import com.momentum.core.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class SettingsUiState(
    val preferences: MomentumPreferences = MomentumPreferences(),
    val statusMessage: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: MomentumRepository,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.preferences,
        statusMessage,
    ) { prefs, msg ->
        SettingsUiState(preferences = prefs, statusMessage = msg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun updatePreferences(transform: (MomentumPreferences) -> MomentumPreferences) {
        viewModelScope.launch {
            repository.updatePreferences(transform)
            reschedule()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(themeMode = mode) }
        }
    }

    fun setCustomAccentHex(hex: String?) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(customAccentHex = hex) }
        }
    }

    fun setAutoApplyStreakFreeze(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(autoApplyStreakFreeze = enabled) }
        }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(soundEffectsEnabled = enabled) }
        }
    }

    fun toggleModule(module: FocusModule) {
        viewModelScope.launch {
            repository.updatePreferences { prefs ->
                val current = prefs.enabledModules
                val next = if (module in current) {
                    if (current.size > 1) current - module else current
                } else {
                    current + module
                }
                prefs.copy(enabledModules = next)
            }
        }
    }

    private suspend fun reschedule() {
        scheduler.rescheduleAll(
            preferences = repository.preferences.first(),
            tasks = repository.tasks.first(),
            assignments = repository.assignments.first(),
            events = repository.calendarEvents.first(),
        )
    }

    fun exportTasksCsvToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val csv = repository.exportTasksCsv()
                    context.contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Could not open selected output stream.")
                }
            }
            statusMessage.value = result.fold(
                onSuccess = { "Tasks CSV exported successfully." },
                onFailure = { "Export failed: ${it.message}" },
            )
        }
    }

    fun exportBackupJsonToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repository.exportFullBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Could not open selected output stream.")
                }
            }
            statusMessage.value = result.fold(
                onSuccess = { "Full local JSON backup saved." },
                onFailure = { "Backup failed: ${it.message}" },
            )
        }
    }

    fun restoreBackupJsonFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Could not read selected backup file.")
                    repository.restoreFullBackupJson(raw).getOrThrow()
                }
            }
            result.fold(
                onSuccess = { count ->
                    reschedule()
                    statusMessage.value = "Restored backup successfully ($count primary records)."
                },
                onFailure = {
                    statusMessage.value = "Restore failed: ${it.message}"
                },
            )
        }
    }
}

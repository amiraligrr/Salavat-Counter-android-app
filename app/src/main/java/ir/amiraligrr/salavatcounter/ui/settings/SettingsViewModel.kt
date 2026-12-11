package ir.amiraligrr.salavatcounter.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.BuildConfig
import ir.amiraligrr.salavatcounter.core.AppSettings
import ir.amiraligrr.salavatcounter.core.CounterStyle
import ir.amiraligrr.salavatcounter.core.LanguageOption
import ir.amiraligrr.salavatcounter.core.ThemeMode
import ir.amiraligrr.salavatcounter.core.ThemeStyle
import ir.amiraligrr.salavatcounter.core.todayEpochDay
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val versionName: String = BuildConfig.VERSION_NAME,
)

enum class SettingsEvent {
    BACKUP_SAVED,
    EXPORT_SAVED,
    RESTORE_SUCCESS,
    RESTORE_FAILED,
    CLEARED,
    ERROR,
}

class SettingsViewModel(private val container: AppContainer) : ViewModel() {
    private val context = container.appContextProvider
    private val _events = MutableSharedFlow<SettingsEvent>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<SettingsUiState> = container.preferences.settings
        .map { SettingsUiState(isLoading = false, settings = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setTheme(mode: ThemeMode) = viewModelScope.launch {
        container.preferences.setTheme(mode)
    }

    fun setThemeStyle(style: ThemeStyle) = viewModelScope.launch {
        container.preferences.setThemeStyle(style)
    }

    fun setLanguage(language: LanguageOption) = viewModelScope.launch {
        container.preferences.setLanguage(language)
    }

    fun setHaptics(enabled: Boolean) = viewModelScope.launch {
        container.preferences.setHaptics(enabled)
    }

    fun setSound(enabled: Boolean) = viewModelScope.launch {
        container.preferences.setSound(enabled)
    }

    fun setAnimations(enabled: Boolean) = viewModelScope.launch {
        container.preferences.setAnimations(enabled)
    }

    fun setCounterStyle(style: CounterStyle) = viewModelScope.launch {
        container.preferences.setCounterStyle(style)
    }

    fun setDefaultTarget(target: Int) = viewModelScope.launch {
        container.preferences.setDefaultTarget(target)
    }

    fun setCounterNotification(enabled: Boolean) {
        viewModelScope.launch {
            container.preferences.setCounterNotification(enabled)
            if (!enabled) container.notificationHelper.cancelCounterNotification()
        }
    }

    fun setReminderEnabled(enabled: Boolean) = viewModelScope.launch {
        container.preferences.setReminder(enabled)
    }

    fun createBackup(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = container.backupRepository.createBackupJson()
                    context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                        stream.write(json.toByteArray())
                    } ?: throw IOException("No output stream")
                }
            }
            _events.tryEmit(if (result.isSuccess) SettingsEvent.BACKUP_SAVED else SettingsEvent.ERROR)
        }
    }

    fun exportHistory(uri: Uri) {
        viewModelScope.launch {
            val persian = container.appContextProvider.resources.configuration.locales[0].language == "fa"
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val csv = container.backupRepository.exportSessionsCsv(persian)
                    context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                        stream.write(("\uFEFF" + csv).toByteArray())
                    } ?: throw IOException("No output stream")
                }
            }
            _events.tryEmit(if (result.isSuccess) SettingsEvent.EXPORT_SAVED else SettingsEvent.ERROR)
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()
                        ?.use { it.readText() } ?: throw IOException("No input stream")
                    container.backupRepository.restoreBackup(text).getOrThrow()
                }
            }
            if (result.isSuccess) {
                _events.tryEmit(SettingsEvent.RESTORE_SUCCESS)
            } else {
                _events.tryEmit(SettingsEvent.RESTORE_FAILED)
            }
        }
    }

    fun clearCountingData() {
        viewModelScope.launch {
            runCatching {
                container.counterRepository.clearAllCountingData(System.currentTimeMillis())
                container.notificationHelper.cancelCounterNotification()
            }.onSuccess {
                _events.tryEmit(SettingsEvent.CLEARED)
            }.onFailure {
                _events.tryEmit(SettingsEvent.ERROR)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { SettingsViewModel(container) }
        }
    }
}

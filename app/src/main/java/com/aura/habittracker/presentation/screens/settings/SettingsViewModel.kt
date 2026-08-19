package com.aura.habittracker.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aura.habittracker.domain.model.ThemeMode
import com.aura.habittracker.domain.model.UserSettings
import com.aura.habittracker.domain.repository.SettingsRepository
import com.aura.habittracker.domain.usecase.ClearAllDataUseCase
import com.aura.habittracker.domain.usecase.ExportDataUseCase
import com.aura.habittracker.domain.usecase.ImportDataUseCase
import com.aura.habittracker.domain.usecase.PopulateSampleDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val exportedJson: String? = null,
    val statusMessage: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val exportDataUseCase: ExportDataUseCase,
    private val importDataUseCase: ImportDataUseCase,
    private val populateSampleDataUseCase: PopulateSampleDataUseCase,
    private val clearAllDataUseCase: ClearAllDataUseCase
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = settingsRepository.getUserSettings().map { settings ->
        SettingsUiState(settings = settings, isLoading = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState(isLoading = true)
    )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage

    fun updateThemeMode(mode: ThemeMode) {
        val current = uiState.value.settings
        viewModelScope.launch {
            settingsRepository.updateSettings(current.copy(themeMode = mode))
        }
    }

    fun updateDynamicColor(enabled: Boolean) {
        val current = uiState.value.settings
        viewModelScope.launch {
            settingsRepository.updateSettings(current.copy(dynamicColor = enabled))
        }
    }

    fun updateNotifications(enabled: Boolean) {
        val current = uiState.value.settings
        viewModelScope.launch {
            settingsRepository.updateSettings(current.copy(notificationsEnabled = enabled))
        }
    }

    fun updateHaptics(enabled: Boolean) {
        val current = uiState.value.settings
        viewModelScope.launch {
            settingsRepository.updateSettings(current.copy(hapticFeedbackEnabled = enabled))
        }
    }

    fun exportData(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val json = exportDataUseCase()
            onResult(json)
            _statusMessage.value = "Data successfully exported!"
        }
    }

    fun importData(jsonString: String) {
        viewModelScope.launch {
            val result = importDataUseCase(jsonString)
            if (result.isSuccess) {
                _statusMessage.value = "Data imported successfully!"
            } else {
                _statusMessage.value = "Failed to import data: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            populateSampleDataUseCase()
            _statusMessage.value = "Sample habits, streaks and reflections seeded!"
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            clearAllDataUseCase()
            _statusMessage.value = "All habit data cleared."
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}

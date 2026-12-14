package com.example.abwatertrackingapp.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.abwatertrackingapp.WaterTrackingApp
import com.example.abwatertrackingapp.data.local.model.ThemeMode
import com.example.abwatertrackingapp.data.repository.WaterRepository
import com.example.abwatertrackingapp.domain.usecase.GoalCalculatorUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.OCEAN_PASTEL,
    val dailyGoalMl: Int = 2000,
    val remindersEnabled: Boolean = true,
    val reminderIntervalMins: Int = 60,
    val reminderStartTime: String = "08:00",
    val reminderEndTime: String = "22:00",
    val floatingBubbleEnabled: Boolean = false,
    val weightKg: Int = 70,
    val activityMins: Int = 30,
    val backupRestoreMessage: String? = null
)

class SettingsViewModel(private val repository: WaterRepository) : ViewModel() {

    private val goalCalculator = GoalCalculatorUseCase()

    private val _backupRestoreMessage = MutableStateFlow<String?>(null)
    val backupRestoreMessage = _backupRestoreMessage.asStateFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.themeModeFlow,
        repository.dailyGoalMlFlow,
        repository.userPreferencesRepository.remindersEnabledFlow,
        repository.userPreferencesRepository.reminderIntervalMinsFlow,
        repository.userPreferencesRepository.reminderStartTimeFlow,
        repository.userPreferencesRepository.reminderEndTimeFlow,
        repository.userPreferencesRepository.floatingBubbleEnabledFlow,
        repository.userPreferencesRepository.weightKgFlow,
        repository.userPreferencesRepository.activityMinsFlow
    ) { args ->
        val theme = args[0] as ThemeMode
        val goal = args[1] as Int
        val reminders = args[2] as Boolean
        val interval = args[3] as Int
        val start = args[4] as String
        val end = args[5] as String
        val bubble = args[6] as Boolean
        val weight = args[7] as Int
        val activity = args[8] as Int

        SettingsUiState(
            themeMode = theme,
            dailyGoalMl = goal,
            remindersEnabled = reminders,
            reminderIntervalMins = interval,
            reminderStartTime = start,
            reminderEndTime = end,
            floatingBubbleEnabled = bubble,
            weightKg = weight,
            activityMins = activity,
            backupRestoreMessage = _backupRestoreMessage.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.userPreferencesRepository.setThemeMode(mode)
        }
    }

    fun setDailyGoal(goalMl: Int) {
        viewModelScope.launch {
            repository.userPreferencesRepository.setDailyGoal(goalMl)
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.userPreferencesRepository.setRemindersEnabled(enabled)
        }
    }

    fun setReminderSchedule(intervalMins: Int, start: String, end: String) {
        viewModelScope.launch {
            repository.userPreferencesRepository.setReminderSchedule(intervalMins, start, end)
        }
    }

    fun setFloatingBubbleEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.userPreferencesRepository.setFloatingBubbleEnabled(enabled)
        }
    }

    fun calculateAndSaveSmartGoal(weightKg: Int, activityMins: Int) {
        viewModelScope.launch {
            val calculated = goalCalculator.calculateDailyGoalMl(weightKg, activityMins)
            repository.userPreferencesRepository.updateWeightAndActivity(weightKg, activityMins, calculated)
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val result = repository.exportBackup(uri)
            _backupRestoreMessage.value = if (result.isSuccess) {
                "Backup exported successfully!"
            } else {
                "Backup export failed: ${result.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val result = repository.importBackup(uri)
            _backupRestoreMessage.value = if (result.isSuccess) {
                "Imported ${result.getOrNull()} logs successfully!"
            } else {
                "Import failed: ${result.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun clearBackupRestoreMessage() {
        _backupRestoreMessage.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(WaterTrackingApp.instance.repository) as T
            }
        }
    }
}

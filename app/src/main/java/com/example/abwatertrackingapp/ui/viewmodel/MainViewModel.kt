package com.example.abwatertrackingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.abwatertrackingapp.WaterTrackingApp
import com.example.abwatertrackingapp.data.local.entity.WaterLogEntity
import com.example.abwatertrackingapp.data.local.model.CycleConfig
import com.example.abwatertrackingapp.data.local.model.MascotMood
import com.example.abwatertrackingapp.data.local.model.ThemeMode
import com.example.abwatertrackingapp.data.repository.WaterRepository
import com.example.abwatertrackingapp.domain.usecase.CycleCalculatorUseCase
import com.example.abwatertrackingapp.domain.usecase.CycleStatus
import com.example.abwatertrackingapp.domain.usecase.StreakInfo
import com.example.abwatertrackingapp.utils.SoundHelper
import com.example.abwatertrackingapp.worker.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val consumedMl: Int = 0,
    val targetMl: Int = 2000,
    val remainingMl: Int = 2000,
    val percentage: Int = 0,
    val mascotMood: MascotMood = MascotMood.NEUTRAL,
    val themeMode: ThemeMode = ThemeMode.OCEAN_PASTEL,
    val cycleConfig: CycleConfig = CycleConfig(),
    val cycleStatus: CycleStatus = CycleStatus(0, 8, 8, 0, 2000),
    val streakInfo: StreakInfo = StreakInfo(0, 0),
    val todayLogs: List<WaterLogEntity> = emptyList(),
    val lastLoggedId: Long? = null,
    val showUndoSnackbar: Boolean = false,
    val showCelebration: Boolean = false,
    val showLimitReachedDialog: Boolean = false
)

class MainViewModel(private val repository: WaterRepository) : ViewModel() {

    private val cycleCalculator = CycleCalculatorUseCase()

    private val _lastLoggedId = MutableStateFlow<Long?>(null)
    val lastLoggedId = _lastLoggedId.asStateFlow()

    private val _showUndoSnackbar = MutableStateFlow(false)
    val showUndoSnackbar = _showUndoSnackbar.asStateFlow()

    private val _showCelebration = MutableStateFlow(false)
    val showCelebration = _showCelebration.asStateFlow()

    private val _showLimitReachedDialog = MutableStateFlow(false)
    val showLimitReachedDialog = _showLimitReachedDialog.asStateFlow()

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<HomeUiState> = combine(
        repository.todayConsumedMlFlow,
        repository.dailyGoalMlFlow,
        repository.themeModeFlow,
        repository.cycleConfigFlow,
        repository.streakInfoFlow,
        repository.todayLogsFlow,
        _lastLoggedId,
        _showUndoSnackbar,
        _showCelebration,
        _showLimitReachedDialog
    ) { args: Array<Any?> ->
        val rawConsumed = args[0] as Int
        val target = args[1] as Int
        val theme = args[2] as ThemeMode
        val cycle = args[3] as CycleConfig
        val streak = args[4] as StreakInfo
        val logs = args[5] as List<WaterLogEntity>
        val lastId = args[6] as Long?
        val showUndo = args[7] as Boolean
        val showCeleb = args[8] as Boolean
        val showLimitDialog = args[9] as Boolean

        // Clamp consumed display to daily target
        val consumed = rawConsumed.coerceAtMost(target)
        val remaining = (target - consumed).coerceAtLeast(0)
        val percentage = if (target > 0) ((consumed.toFloat() / target.toFloat()) * 100).toInt().coerceAtMost(100) else 0

        val mood = when {
            percentage >= 100 -> MascotMood.CELEBRATING
            percentage >= 60 -> MascotMood.HAPPY
            percentage >= 30 -> MascotMood.NEUTRAL
            else -> MascotMood.THIRSTY
        }

        val cycleStat = cycleCalculator.calculateCycleStatus(consumed, cycle)

        HomeUiState(
            consumedMl = consumed,
            targetMl = target,
            remainingMl = remaining,
            percentage = percentage,
            mascotMood = mood,
            themeMode = theme,
            cycleConfig = cycle,
            cycleStatus = cycleStat,
            streakInfo = streak,
            todayLogs = logs,
            lastLoggedId = lastId,
            showUndoSnackbar = showUndo,
            showCelebration = showCeleb,
            showLimitReachedDialog = showLimitDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun logWater(amountMl: Int, drinkType: String = "Water", note: String? = null) {
        viewModelScope.launch {
            val prevConsumed = uiState.value.consumedMl
            val target = uiState.value.targetMl

            // Strict daily goal limit check
            if (prevConsumed >= target) {
                _showLimitReachedDialog.value = true
                return@launch
            }

            val allowedAmount = amountMl.coerceAtMost(target - prevConsumed)
            if (allowedAmount <= 0) {
                _showLimitReachedDialog.value = true
                return@launch
            }

            val logId = repository.logWater(allowedAmount, drinkType, note)
            _lastLoggedId.value = logId
            _showUndoSnackbar.value = true

            val newConsumed = prevConsumed + allowedAmount

            // Trigger celebration & audio & notification when hitting 100% goal limit
            if (newConsumed >= target) {
                _showCelebration.value = true
                SoundHelper.playGoalReachedApplauseSound()
                NotificationHelper.showGoalReachedNotification(WaterTrackingApp.instance, target)
            } else if (newConsumed >= (target * 0.8) && prevConsumed < (target * 0.8)) {
                // Almost Finished Notification (80%+ goal)
                NotificationHelper.showAlmostGoalNotification(WaterTrackingApp.instance, newConsumed, target)
            }
        }
    }

    fun undoLastLog() {
        viewModelScope.launch {
            val logId = _lastLoggedId.value
            if (logId != null) {
                repository.undoLog(logId)
                _lastLoggedId.value = null
                _showUndoSnackbar.value = false
            }
        }
    }

    fun dismissUndoSnackbar() {
        _showUndoSnackbar.value = false
    }

    fun dismissCelebration() {
        _showCelebration.value = false
    }

    fun dismissLimitReachedDialog() {
        _showLimitReachedDialog.value = false
    }

    fun deleteLog(log: WaterLogEntity) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    fun updateLog(log: WaterLogEntity) {
        viewModelScope.launch {
            repository.updateLog(log)
        }
    }

    fun updateCycleConfig(isEnabled: Boolean, containerMl: Int, totalCycles: Int) {
        viewModelScope.launch {
            repository.userPreferencesRepository.updateCycleConfig(isEnabled, containerMl, totalCycles)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(WaterTrackingApp.instance.repository) as T
            }
        }
    }
}

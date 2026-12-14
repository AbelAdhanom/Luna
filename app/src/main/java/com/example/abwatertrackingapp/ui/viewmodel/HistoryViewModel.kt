package com.example.abwatertrackingapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.abwatertrackingapp.WaterTrackingApp
import com.example.abwatertrackingapp.data.local.entity.WaterLogEntity
import com.example.abwatertrackingapp.data.local.model.DailyHydrationSummary
import com.example.abwatertrackingapp.data.repository.WaterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HistoryUiState(
    val currentYear: Int = LocalDate.now().year,
    val currentMonth: Int = LocalDate.now().monthValue,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedDateLogs: List<WaterLogEntity> = emptyList(),
    val monthlySummaries: Map<String, DailyHydrationSummary> = emptyMap(),
    val isLoading: Boolean = false
)

class HistoryViewModel(private val repository: WaterRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadMonthData(LocalDate.now().year, LocalDate.now().monthValue)
        selectDate(LocalDate.now())
    }

    fun loadMonthData(year: Int, month: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, currentYear = year, currentMonth = month)
            val summaries = repository.getMonthlySummaries(year, month)
            _uiState.value = _uiState.value.copy(
                monthlySummaries = summaries,
                isLoading = false
            )
        }
    }

    fun selectDate(date: LocalDate) {
        viewModelScope.launch {
            val logs = repository.getLogsForDate(date.toString())
            _uiState.value = _uiState.value.copy(
                selectedDate = date,
                selectedDateLogs = logs
            )
        }
    }

    fun deleteLog(log: WaterLogEntity) {
        viewModelScope.launch {
            repository.deleteLog(log)
            selectDate(_uiState.value.selectedDate)
            loadMonthData(_uiState.value.currentYear, _uiState.value.currentMonth)
        }
    }

    fun previousMonth() {
        val date = LocalDate.of(_uiState.value.currentYear, _uiState.value.currentMonth, 1).minusMonths(1)
        loadMonthData(date.year, date.monthValue)
    }

    fun nextMonth() {
        val date = LocalDate.of(_uiState.value.currentYear, _uiState.value.currentMonth, 1).plusMonths(1)
        loadMonthData(date.year, date.monthValue)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HistoryViewModel(WaterTrackingApp.instance.repository) as T
            }
        }
    }
}

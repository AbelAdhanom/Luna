package com.example.abwatertrackingapp.data.repository

import android.content.Context
import android.net.Uri
import com.example.abwatertrackingapp.data.local.dao.DailyGoalDao
import com.example.abwatertrackingapp.data.local.dao.WaterLogDao
import com.example.abwatertrackingapp.data.local.entity.WaterLogEntity
import com.example.abwatertrackingapp.data.local.model.CycleConfig
import com.example.abwatertrackingapp.data.local.model.DailyHydrationSummary
import com.example.abwatertrackingapp.data.local.model.ThemeMode
import com.example.abwatertrackingapp.data.local.preferences.BackupRestoreManager
import com.example.abwatertrackingapp.data.local.preferences.UserPreferencesRepository
import com.example.abwatertrackingapp.domain.usecase.StreakCalculatorUseCase
import com.example.abwatertrackingapp.domain.usecase.StreakInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.time.LocalDate

class WaterRepository(
    private val context: Context,
    private val waterLogDao: WaterLogDao,
    private val dailyGoalDao: DailyGoalDao,
    val userPreferencesRepository: UserPreferencesRepository
) {

    private val backupRestoreManager = BackupRestoreManager(context, waterLogDao, userPreferencesRepository)
    private val streakCalculatorUseCase = StreakCalculatorUseCase()

    fun getTodayDateString(): String = LocalDate.now().toString()

    // Dynamic Flow emitting today's date and updating automatically on midnight day rollover
    val todayDateFlow: Flow<String> = flow {
        while (true) {
            emit(getTodayDateString())
            delay(30000L) // Re-check date every 30 seconds
        }
    }.distinctUntilChanged()

    val todayLogsFlow: Flow<List<WaterLogEntity>> = todayDateFlow.flatMapLatest { date ->
        waterLogDao.getLogsForDateFlow(date)
    }

    val todayConsumedMlFlow: Flow<Int> = todayDateFlow.flatMapLatest { date ->
        waterLogDao.getTodayTotalMlFlow(date)
    }

    val dailyGoalMlFlow: Flow<Int> = userPreferencesRepository.dailyGoalMlFlow

    val themeModeFlow: Flow<ThemeMode> = userPreferencesRepository.themeModeFlow

    val cycleConfigFlow: Flow<CycleConfig> = userPreferencesRepository.cycleConfigFlow

    val streakInfoFlow: Flow<StreakInfo> = combine(
        waterLogDao.getAllLogsFlow(),
        dailyGoalMlFlow
    ) { logs, goal ->
        streakCalculatorUseCase.calculateStreak(logs, goal)
    }

    suspend fun logWater(
        amountMl: Int,
        drinkType: String = "Water",
        note: String? = null,
        customDateString: String? = null
    ): Long = withContext(Dispatchers.IO) {
        val dateStr = customDateString ?: getTodayDateString()
        val log = WaterLogEntity(
            amountMl = amountMl,
            timestamp = System.currentTimeMillis(),
            dateString = dateStr,
            drinkType = drinkType,
            note = note
        )
        val id = waterLogDao.insertLog(log)
        updateStreakState()
        id
    }

    suspend fun undoLog(logId: Long) = withContext(Dispatchers.IO) {
        waterLogDao.deleteLogById(logId)
        updateStreakState()
    }

    suspend fun deleteLog(log: WaterLogEntity) = withContext(Dispatchers.IO) {
        waterLogDao.deleteLog(log)
        updateStreakState()
    }

    suspend fun updateLog(log: WaterLogEntity) = withContext(Dispatchers.IO) {
        waterLogDao.updateLog(log)
        updateStreakState()
    }

    fun getLogsForDateFlow(dateString: String): Flow<List<WaterLogEntity>> {
        return waterLogDao.getLogsForDateFlow(dateString)
    }

    suspend fun getLogsForDate(dateString: String): List<WaterLogEntity> = withContext(Dispatchers.IO) {
        waterLogDao.getLogsForDate(dateString)
    }

    suspend fun getMonthlySummaries(year: Int, month: Int): Map<String, DailyHydrationSummary> = withContext(Dispatchers.IO) {
        val allLogs = waterLogDao.getAllLogs()
        val dailyGoal = userPreferencesRepository.dailyGoalMlFlow.first()
        val groupedLogs = allLogs.groupBy { it.dateString }

        val startOfMonth = LocalDate.of(year, month, 1)
        val daysInMonth = startOfMonth.lengthOfMonth()
        val map = mutableMapOf<String, DailyHydrationSummary>()

        for (day in 1..daysInMonth) {
            val date = LocalDate.of(year, month, day)
            val dateStr = date.toString()
            val dayLogs = groupedLogs[dateStr] ?: emptyList()
            val consumed = dayLogs.sumOf { it.amountMl }
            val isMet = consumed >= dailyGoal
            val pct = if (dailyGoal > 0) ((consumed.toFloat() / dailyGoal.toFloat()) * 100).toInt().coerceAtMost(100) else 0

            map[dateStr] = DailyHydrationSummary(
                dateString = dateStr,
                date = date,
                consumedMl = consumed,
                targetMl = dailyGoal,
                isGoalMet = isMet,
                percentage = pct
            )
        }
        map
    }

    private suspend fun updateStreakState() {
        val logs = waterLogDao.getAllLogs()
        val goal = userPreferencesRepository.dailyGoalMlFlow.first()
        val streak = streakCalculatorUseCase.calculateStreak(logs, goal)
        userPreferencesRepository.updateStreaks(streak.currentStreak, streak.highestStreak, getTodayDateString())
    }

    suspend fun exportBackup(uri: Uri): Result<Boolean> {
        val goal = userPreferencesRepository.dailyGoalMlFlow.first()
        return backupRestoreManager.exportDataToExcelUri(uri, goal)
    }

    suspend fun importBackup(uri: Uri): Result<Int> {
        return backupRestoreManager.importDataFromExcelUri(uri)
    }
}

package com.example.abwatertrackingapp.worker.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.abwatertrackingapp.WaterTrackingApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class HydrationReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val repository = WaterTrackingApp.instance.repository
        return runBlocking {
            val isEnabled = repository.userPreferencesRepository.remindersEnabledFlow.first()
            if (!isEnabled) return@runBlocking Result.success()

            val consumed = repository.todayConsumedMlFlow.first()
            val target = repository.dailyGoalMlFlow.first()

            // Skip if goal is already met today
            if (consumed >= target) return@runBlocking Result.success()

            // Check quiet hours (e.g. 08:00 to 22:00)
            val startTimeStr = repository.userPreferencesRepository.reminderStartTimeFlow.first()
            val endTimeStr = repository.userPreferencesRepository.reminderEndTimeFlow.first()

            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            val now = LocalTime.now()
            val startTime = try { LocalTime.parse(startTimeStr, formatter) } catch (e: Exception) { LocalTime.of(8, 0) }
            val endTime = try { LocalTime.parse(endTimeStr, formatter) } catch (e: Exception) { LocalTime.of(22, 0) }

            if (now.isAfter(startTime) && now.isBefore(endTime)) {
                NotificationHelper.showHydrationReminder(context, consumed, target)
            }

            Result.success()
        }
    }

    companion object {
        private const val WORK_NAME = "aquabuddy_hydration_reminder_work"

        fun scheduleReminders(context: Context, intervalMinutes: Int) {
            val repeatInterval = intervalMinutes.coerceAtLeast(15).toLong()
            val workRequest = PeriodicWorkRequestBuilder<HydrationReminderWorker>(
                repeatInterval, TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }

        fun cancelReminders(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}

package com.example.abwatertrackingapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.abwatertrackingapp.data.local.database.AppDatabase
import com.example.abwatertrackingapp.data.local.preferences.UserPreferencesRepository
import com.example.abwatertrackingapp.data.repository.WaterRepository
import com.example.abwatertrackingapp.worker.notifications.HydrationReminderWorker

class WaterTrackingApp : Application() {

    lateinit var database: AppDatabase
        private set
    lateinit var preferencesRepository: UserPreferencesRepository
        private set
    lateinit var repository: WaterRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.getDatabase(this)
        preferencesRepository = UserPreferencesRepository(this)
        repository = WaterRepository(
            context = this,
            waterLogDao = database.waterLogDao(),
            dailyGoalDao = database.dailyGoalDao(),
            userPreferencesRepository = preferencesRepository
        )

        createNotificationChannels()

        // Automatically schedule 3-hour offline reminders by default on app startup
        HydrationReminderWorker.scheduleReminders(this, 180)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle local offline reminders to log your water intake"
                enableVibration(true)
            }

            val overlayChannel = NotificationChannel(
                OVERLAY_CHANNEL_ID,
                "Floating Overlay Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Foreground service notification for floating water bubble overlay"
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            notificationManager.createNotificationChannel(overlayChannel)
        }
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "aquabuddy_hydration_reminders"
        const val OVERLAY_CHANNEL_ID = "aquabuddy_overlay_service"

        lateinit var instance: WaterTrackingApp
            private set
    }
}

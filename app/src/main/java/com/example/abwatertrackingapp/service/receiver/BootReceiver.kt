package com.example.abwatertrackingapp.service.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.abwatertrackingapp.WaterTrackingApp
import com.example.abwatertrackingapp.worker.notifications.HydrationReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED || action == "android.intent.action.QUICKBOOT_POWERON") {
            val repository = WaterTrackingApp.instance.repository
            CoroutineScope(Dispatchers.IO).launch {
                val isRemindersEnabled = repository.userPreferencesRepository.remindersEnabledFlow.first()
                if (isRemindersEnabled) {
                    val interval = repository.userPreferencesRepository.reminderIntervalMinsFlow.first()
                    HydrationReminderWorker.scheduleReminders(context, interval)
                }
            }
        }
    }
}

package com.example.abwatertrackingapp.service.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.abwatertrackingapp.WaterTrackingApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val amount = intent.getIntExtra(EXTRA_AMOUNT_ML, 250)
        val repository = WaterTrackingApp.instance.repository
        
        CoroutineScope(Dispatchers.IO).launch {
            repository.logWater(amount, "Notification Quick Log")
        }
    }

    companion object {
        const val ACTION_LOG_WATER = "com.example.abwatertrackingapp.ACTION_LOG_WATER"
        const val EXTRA_AMOUNT_ML = "extra_amount_ml"
    }
}

package com.example.abwatertrackingapp.worker.notifications

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.abwatertrackingapp.R
import com.example.abwatertrackingapp.WaterTrackingApp
import com.example.abwatertrackingapp.service.receiver.NotificationActionReceiver
import com.example.abwatertrackingapp.ui.MainActivity

object NotificationHelper {

    private const val REMINDER_NOTIFICATION_ID = 1001
    private const val ALMOST_GOAL_NOTIFICATION_ID = 1002
    private const val GOAL_REACHED_NOTIFICATION_ID = 1003

    @SuppressLint("MissingPermission")
    fun showHydrationReminder(context: Context, currentMl: Int, targetMl: Int) {
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context, 0, mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action +250ml
        val log250Intent = Intent(context, NotificationActionReceiver::class.java).apply {
            putExtra(NotificationActionReceiver.EXTRA_AMOUNT_ML, 250)
        }
        val pending250 = PendingIntent.getBroadcast(
            context, 250, log250Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action +400ml
        val log400Intent = Intent(context, NotificationActionReceiver::class.java).apply {
            putExtra(NotificationActionReceiver.EXTRA_AMOUNT_ML, 400)
        }
        val pending400 = PendingIntent.getBroadcast(
            context, 400, log400Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pct = if (targetMl > 0) ((currentMl.toFloat() / targetMl.toFloat()) * 100).toInt().coerceAtMost(100) else 0

        val notification = NotificationCompat.Builder(context, WaterTrackingApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("Time to sip some water! 💧")
            .setContentText("Stay hydrated with Luna! You've logged $currentMl / $targetMl ml ($pct%) today.")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(mainPendingIntent)
            .addAction(android.R.drawable.ic_input_add, "+250 ml", pending250)
            .addAction(android.R.drawable.ic_input_add, "+400 ml", pending400)
            .build()

        NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
    }

    @SuppressLint("MissingPermission")
    fun showAlmostGoalNotification(context: Context, currentMl: Int, targetMl: Int) {
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context, 0, mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pct = if (targetMl > 0) ((currentMl.toFloat() / targetMl.toFloat()) * 100).toInt().coerceAtMost(100) else 0

        val notification = NotificationCompat.Builder(context, WaterTrackingApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("Almost at your daily goal! 🌟")
            .setContentText("Great progress! You are at $pct% ($currentMl / $targetMl ml). Just a few more sips to complete your daily target.")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(mainPendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(ALMOST_GOAL_NOTIFICATION_ID, notification)
    }

    @SuppressLint("MissingPermission")
    fun showGoalReachedNotification(context: Context, targetMl: Int) {
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context, 0, mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, WaterTrackingApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("Daily Goal Reached! 🎉")
            .setContentText("Outstanding effort! You completed 100% of your daily hydration target ($targetMl ml). Great job staying healthy!")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(mainPendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(GOAL_REACHED_NOTIFICATION_ID, notification)
    }
}

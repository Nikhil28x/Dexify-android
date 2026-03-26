package com.example.dexify.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.dexify.R
import java.util.Calendar

object NotificationHelper {
    private const val CHANNEL_ID = "dexify_reminders"
    private const val CHANNEL_NAME = "Dexify Reminders"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders from Dexify"
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    fun sendInstantNotification(context: Context, title: String, body: String, id: Int = System.currentTimeMillis().toInt()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) return
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    fun scheduleDailyReminder(context: Context, requestCode: Int, hour: Int, minute: Int, title: String, body: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("body", body)
            putExtra("notifId", requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelReminder(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    // Pre-built reminder codes
    const val TASK_REMINDER = 1001
    const val WATER_REMINDER_0 = 1010
    const val WATER_REMINDER_1 = 1011
    const val WATER_REMINDER_2 = 1012
    const val WATER_REMINDER_3 = 1013
    const val NUTRITION_REMINDER = 1020
    const val CONSISTENCY_REMINDER = 1030

    fun scheduleTaskReminder(context: Context, enabled: Boolean, hour: Int = 9, minute: Int = 0) {
        if (enabled) {
            scheduleDailyReminder(context, TASK_REMINDER, hour, minute, "Daily Tasks", "Don't forget to check off your tasks today!")
        } else {
            cancelReminder(context, TASK_REMINDER)
        }
    }

    fun scheduleWaterReminder(context: Context, enabled: Boolean) {
        if (enabled) {
            for (i in 0..3) {
                scheduleDailyReminder(context, WATER_REMINDER_0 + i, 9 + (i * 3), 0, "Hydration Check", "Time to drink some water! Stay hydrated")
            }
        } else {
            for (i in 0..3) cancelReminder(context, WATER_REMINDER_0 + i)
        }
    }

    fun scheduleNutritionReminder(context: Context, enabled: Boolean) {
        if (enabled) {
            scheduleDailyReminder(context, NUTRITION_REMINDER, 13, 0, "Log Your Nutrition", "Have you tracked your meals today?")
        } else {
            cancelReminder(context, NUTRITION_REMINDER)
        }
    }

    fun scheduleConsistencyReminder(context: Context, enabled: Boolean, hour: Int = 20) {
        if (enabled) {
            scheduleDailyReminder(context, CONSISTENCY_REMINDER, hour, 0, "Consistency Check", "Keep your streak alive! Log your progress for today.")
        } else {
            cancelReminder(context, CONSISTENCY_REMINDER)
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Dexify"
        val body = intent.getStringExtra("body") ?: "Check your progress!"
        val notifId = intent.getIntExtra("notifId", 0)
        NotificationHelper.sendInstantNotification(context, title, body, notifId)
    }
}

package com.example.alarmclockapp

import android.Manifest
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

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val alarmId = intent.getIntExtra("alarm_id", 1)
        val alarmName = intent.getStringExtra("alarm_name") ?: "Alarm"
        val alarmHour = intent.getIntExtra("alarm_hour", 7)
        val alarmMinute = intent.getIntExtra("alarm_minute", 0)

        val alarmTime = String.format(
            "%02d:%02d",
            alarmHour,
            alarmMinute
        )

        // Start alarm sound service
        val serviceIntent = Intent(context, AlarmSoundService::class.java).apply {
            putExtra("alarm_id", alarmId)
        }

        ContextCompat.startForegroundService(context, serviceIntent)

        // Create notification channel
        val channelId = "alarm_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Alarm Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alarm ringing notification"
                lockscreenVisibility =
                    NotificationCompat.VISIBILITY_PUBLIC
            }

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            notificationManager.createNotificationChannel(channel)
        }

        // Open AlarmRingingActivity
        val activityIntent = Intent(
            context,
            AlarmRingingActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP

            putExtra("alarm_id", alarmId)
            putExtra("alarm_name", alarmName)
            putExtra("alarm_time", alarmTime)
            putExtra("alarm_day", "Alarm")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            alarmId,
            activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val notification = NotificationCompat.Builder(
            context,
            channelId
        )
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(alarmName)
            .setContentText("Your alarm is ringing")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(false)
            .setFullScreenIntent(pendingIntent, true)
            .setContentIntent(pendingIntent)
            .build()

        // Check notification permission
        if (
            Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context)
                .notify(alarmId, notification)
        }
    }
}
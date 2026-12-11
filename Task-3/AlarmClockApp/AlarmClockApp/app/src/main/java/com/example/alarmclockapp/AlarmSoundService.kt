package com.example.alarmclockapp

import android.app.Service
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class AlarmSoundService : Service() {

    private var alarmRingtone: Ringtone? = null

    companion object {
        const val ACTION_STOP = "STOP_ALARM_SOUND"
        const val EXTRA_ALARM_ID = "alarm_id"

        private const val CHANNEL_ID = "alarm_sound_service"
        private const val NOTIFICATION_ID = 5001
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (intent?.action == ACTION_STOP) {
            stopAlarm()
            return START_NOT_STICKY
        }

        val alarmId = intent?.getIntExtra(
            EXTRA_ALARM_ID, 1
        ) ?: 1

        createNotificationChannel()

        val notification: Notification =
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Alarm is ringing")
                .setContentText("Your alarm is active")
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setOngoing(true)
                .build()

        startForeground(NOTIFICATION_ID, notification)

        if (alarmRingtone == null) {
            playAlarmSound(alarmId)
        }

        return START_NOT_STICKY
    }

    private fun playAlarmSound(alarmId: Int) {

        val prefs = getSharedPreferences(
            "alarm_data",
            MODE_PRIVATE
        )

        val settingsPrefs = getSharedPreferences(
            "alarm_settings",
            MODE_PRIVATE
        )

        val savedAlarmUri = prefs.getString(
            "alarm_${alarmId}_ringtone",
            null
        )

        val settingsUri = settingsPrefs.getString(
            "alarm_sound_uri",
            null
        )

        val ringtoneUri = savedAlarmUri?.let {
            Uri.parse(it)
        } ?: settingsUri?.let {
            Uri.parse(it)
        } ?: RingtoneManager.getDefaultUri(
            RingtoneManager.TYPE_ALARM
        )

        alarmRingtone = RingtoneManager.getRingtone(
            this,
            ringtoneUri
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            alarmRingtone?.isLooping = true
        }

        alarmRingtone?.play()
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Sound",
                NotificationManager.IMPORTANCE_HIGH
            )

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    private fun stopAlarm() {

        alarmRingtone?.stop()
        alarmRingtone = null

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {

        alarmRingtone?.stop()
        alarmRingtone = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
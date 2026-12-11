package com.example.alarmclockapp

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat

class AlarmRingingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm_ringing)

        val tvAlarmTime =
            findViewById<TextView>(R.id.tvAlarmTime)

        val tvAlarmName =
            findViewById<TextView>(R.id.tvAlarmName)

        val tvAlarmDate =
            findViewById<TextView>(R.id.tvAlarmDate)

        val btnSnooze =
            findViewById<Button>(R.id.btnSnooze)

        val btnDismiss =
            findViewById<Button>(R.id.btnDismiss)

        val alarmId =
            intent.getIntExtra("alarm_id", 1)

        val alarmName =
            intent.getStringExtra("alarm_name")
                ?: "Morning Alarm"

        tvAlarmTime.text =
            intent.getStringExtra("alarm_time") ?: "07:00"

        tvAlarmName.text = alarmName

        tvAlarmDate.text =
            intent.getStringExtra("alarm_day") ?: "Alarm"

        // Snooze Button
        btnSnooze.setOnClickListener {

            stopAlarm()

            AlarmScheduler.scheduleAfterMinutes(
                this,
                alarmId,
                5,
                alarmName
            )

            finish()
        }

        // Dismiss Button
        btnDismiss.setOnClickListener {

            stopAlarm()

            finish()
        }
    }

    private fun stopAlarm() {

        val serviceIntent = Intent(
            this,
            AlarmSoundService::class.java
        )

        stopService(serviceIntent)

        NotificationManagerCompat
            .from(this)
            .cancelAll()
    }
}
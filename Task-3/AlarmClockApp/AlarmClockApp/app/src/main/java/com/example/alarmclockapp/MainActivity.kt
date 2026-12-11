
package com.example.alarmclockapp

import android.annotation.SuppressLint
import android.media.RingtoneManager
import android.net.Uri
import androidx.appcompat.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.materialswitch.MaterialSwitch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.content.edit
import android.os.Handler
import android.os.Looper
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.Manifest
import android.widget.Toast

class MainActivity : AppCompatActivity() {

     private  val handler = android.os.Handler(android.os.Looper.getMainLooper())
      private val updateClock = object : Runnable {
        override fun run() {
            val currentTime = java.text.SimpleDateFormat(
                "hh:mm:ss a",
                java.util.Locale.getDefault()
            ).format(java.util.Date())

            findViewById<TextView>(R.id.tvCurrentTime).text = currentTime

            handler.postDelayed(this, 1000)

        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
        setContentView(R.layout.activity_main)
        handler.post(updateClock)
        showSavedAlarms()
        setupAlarmDelete()





        // Window Insets
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Add Alarm Button
        val btnAddAlarm = findViewById<Button>(
            R.id.btnAddAlarm
        )

        btnAddAlarm.setOnClickListener {
            val intent = Intent(
                this,
                AddAlarmActivity::class.java
            )
            startActivity(intent)
        }

        // Settings
        val tvSettings = findViewById<TextView>(
            R.id.tvSettings
        )

        tvSettings.setOnClickListener {
            val intent = Intent(
                this,
                SettingActivity::class.java
            )
            startActivity(intent)
        }

        // Current Time
        val tvCurrentTime = findViewById<TextView>(
            R.id.tvCurrentTime
        )

        val currentTime = SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        ).format(Date())

        tvCurrentTime.text = currentTime

        showSavedAlarms()
    }
    override fun onDestroy() {
        handler.removeCallbacks(updateClock)
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        showSavedAlarms()
    }
    private fun setupAlarmDelete() {

        findViewById<View>(R.id.alarmCard1)
            .setOnLongClickListener {
                showDeleteDialog(1)
                true
            }

        findViewById<View>(R.id.alarmCard2)
            .setOnLongClickListener {
                showDeleteDialog(2)
                true
            }
    }

    private fun showDeleteDialog(slot: Int) {

        AlertDialog.Builder(this)
            .setTitle("Delete Alarm")
            .setMessage("Are you sure you want to delete Alarm $slot?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->

                // Cancel scheduled alarm
                AlarmScheduler.cancel(this, slot)

                // Delete saved alarm data
                val prefs = getSharedPreferences(
                    "alarm_data",
                    MODE_PRIVATE
                )

                prefs.edit {
                    remove("alarm_${slot}_saved")
                    remove("alarm_${slot}_enabled")
                    remove("alarm_${slot}_name")
                    remove("alarm_${slot}_hour")
                    remove("alarm_${slot}_minute")
                    remove("alarm_${slot}_days")
                    remove("alarm_${slot}_ringtone")
                }

                // Refresh Home Screen
                showSavedAlarms()

                Toast.makeText(
                    this,
                    "Alarm $slot Deleted Successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    @SuppressLint("SetTextI18n", "UseKtx")
    private fun showSavedAlarms() {

        val prefs = getSharedPreferences(
            "alarm_data",
            MODE_PRIVATE
        )

        // First Alarm Card
        val card1 = findViewById<View>(
            R.id.alarmCard1
        )

        val tvAlarm1 = findViewById<TextView>(
            R.id.tvAlarmTime1
        )

        val tvDay1 = findViewById<TextView>(
            R.id.tvAlarmDay1
        )

        val tvRingtone1 = findViewById<TextView>(
            R.id.tvRingtone1
        )

        val switch1 = findViewById<MaterialSwitch>(
            R.id.switchAlarm1
        )

        val alarm1Saved = prefs.getBoolean(
            "alarm_1_saved",
            false
        )

        card1.visibility = if (alarm1Saved) {
            View.VISIBLE
        } else {
            View.GONE
        }

        if (alarm1Saved) {

            val hour = prefs.getInt("alarm_1_hour", 7)
            val minute = prefs.getInt("alarm_1_minute", 0)

            val name = prefs.getString(
                "alarm_1_name",
                "Alarm"
            ) ?: "Alarm"

            val time = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                hour,
                minute
            )

            tvAlarm1.text = "$time  $name"

            tvDay1.text = prefs.getString(
                "alarm_1_days",
                "No repeat"
            )

            val savedRingtone1 = prefs.getString("alarm_1_ringtone", null)

            val ringtoneUri1 = savedRingtone1?.let {
                Uri.parse(it)
            } ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

            val ringtone1 = RingtoneManager.getRingtone(this, ringtoneUri1)

            tvRingtone1.text = ringtone1?.getTitle(this) ?: "Default Alarm"

            switch1.setOnCheckedChangeListener(null)

            switch1.isChecked = prefs.getBoolean(
                "alarm_1_enabled",
                true
            )

            switch1.setOnCheckedChangeListener { _, checked ->

                prefs.edit() {
                    putBoolean("alarm_1_enabled", checked)
                }
            }
        }

        // Second Alarm Card
        val card2 = findViewById<View>(
            R.id.alarmCard2
        )

        val tvAlarm2 = findViewById<TextView>(
            R.id.tvAlarmTime2
        )

        val tvDay2 = findViewById<TextView>(
            R.id.tvAlarmDay2
        )

        val tvRingtone2 = findViewById<TextView>(
            R.id.tvRingtone2
        )

        val switch2 = findViewById<MaterialSwitch>(
            R.id.switchAlarm2
        )

        val alarm2Saved = prefs.getBoolean(
            "alarm_2_saved",
            false
        )

        card2.visibility = if (alarm2Saved) {
            View.VISIBLE
        } else {
            View.GONE
        }

        if (alarm2Saved) {

            val hour = prefs.getInt("alarm_2_hour", 7)
            val minute = prefs.getInt("alarm_2_minute", 0)

            val name = prefs.getString(
                "alarm_2_name",
                "Alarm"
            ) ?: "Alarm"

            val time = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                hour,
                minute
            )

            tvAlarm2.text = "$time  $name"

            tvDay2.text = prefs.getString(
                "alarm_2_days",
                "No repeat"
            )

            val savedRingtone2 = prefs.getString("alarm_2_ringtone", null)

            val ringtoneUri2 = savedRingtone2?.let {
                Uri.parse(it)
            } ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

            val ringtone2 = RingtoneManager.getRingtone(this, ringtoneUri2)

            tvRingtone2.text = ringtone2?.getTitle(this) ?: "Default Alarm"

            switch2.setOnCheckedChangeListener(null)

            switch2.isChecked = prefs.getBoolean(
                "alarm_2_enabled",
                true
            )

            switch2.setOnCheckedChangeListener { _, checked ->

                prefs.edit() {
                    putBoolean("alarm_2_enabled", checked)
                }
            }
        }
    }
}

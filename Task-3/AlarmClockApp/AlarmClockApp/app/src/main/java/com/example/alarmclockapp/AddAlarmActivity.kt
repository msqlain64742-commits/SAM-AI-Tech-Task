package com.example.alarmclockapp

import android.content.Intent
import androidx.core.net.toUri
import android.provider.Settings
import android.app.AlarmManager
import android.os.Build
import android.media.RingtoneManager
import android.net.Uri
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.EditText
import android.widget.TimePicker
import android.widget.CheckBox
import android.widget.Toast
import androidx.core.content.edit

class AddAlarmActivity : AppCompatActivity() {
    private var selectedRingtoneUri: Uri? = null
    private val defaultRingtonePicker =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                selectedRingtoneUri =
                    if (android.os.Build.VERSION.SDK_INT >= 33) {
                        result.data?.getParcelableExtra(
                            RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                            Uri::class.java
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        result.data?.getParcelableExtra(
                            RingtoneManager.EXTRA_RINGTONE_PICKED_URI
                        )
                    }

                selectedRingtoneUri?.let { uri ->
                    val ringtone =
                        RingtoneManager.getRingtone(this, uri)

                    findViewById<TextView>(
                        R.id.tvSelectedRingtone
                    ).text = ringtone.getTitle(this)
                }
            }
        }
    private val customRingtonePicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->

            if (uri != null) {

                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                selectedRingtoneUri = uri

                findViewById<TextView>(
                    R.id.tvSelectedRingtone
                ).text = uri.lastPathSegment ?: "Custom Ringtone"
            }
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_alarm)
        val btnDefaultRingtone =
            findViewById<Button>(R.id.btnDefaultRingtone)

        val btnCustomRingtone =
            findViewById<Button>(R.id.btnCustomRingtone)

        btnDefaultRingtone.setOnClickListener {

            val intent = Intent(
                RingtoneManager.ACTION_RINGTONE_PICKER
            )

            intent.putExtra(
                RingtoneManager.EXTRA_RINGTONE_TYPE,
                RingtoneManager.TYPE_ALARM
            )

            intent.putExtra(
                RingtoneManager.EXTRA_RINGTONE_TITLE,
                "Select Alarm Ringtone"
            )

            intent.putExtra(
                RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT,
                true
            )

            defaultRingtonePicker.launch(intent)
        }

        btnCustomRingtone.setOnClickListener {

            customRingtonePicker.launch(arrayOf("audio/*"))
        }
        val timePicker = findViewById<TimePicker>(R.id.timePicker)
        val etAlarmName = findViewById<EditText>(R.id.etAlarmName)
        val btnSaveAlarm = findViewById<Button>(R.id.btnSaveAlarm)
        timePicker.setIs24HourView(false)


// Repeat Days
        val monday = findViewById<CheckBox>(R.id.checkMonday)
        val tuesday = findViewById<CheckBox>(R.id.checkTuesday)
        val wednesday = findViewById<CheckBox>(R.id.checkWednesday)
        val thursday = findViewById<CheckBox>(R.id.checkThursday)
        val friday = findViewById<CheckBox>(R.id.checkFriday)
        val saturday = findViewById<CheckBox>(R.id.checkSaturday)
        val sunday = findViewById<CheckBox>(R.id.checkSunday)

        btnSaveAlarm.setOnClickListener {

            val hour = timePicker.hour
            val minute = timePicker.minute

            val alarmName = etAlarmName.text.toString()

            val selectedDays = mutableListOf<String>()

            if (monday.isChecked) selectedDays.add("Monday")
            if (tuesday.isChecked) selectedDays.add("Tuesday")
            if (wednesday.isChecked) selectedDays.add("Wednesday")
            if (thursday.isChecked) selectedDays.add("Thursday")
            if (friday.isChecked) selectedDays.add("Friday")
            if (saturday.isChecked) selectedDays.add("Saturday")
            if (sunday.isChecked) selectedDays.add("Sunday")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                val alarmManager =
                    getSystemService(ALARM_SERVICE) as AlarmManager

                if (!alarmManager.canScheduleExactAlarms()) {

                    val intent = Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                    )

                    intent.data = "package:$packageName".toUri()

                    startActivity(intent)

                    Toast.makeText(
                        this,
                        "Please allow exact alarm permission",
                        Toast.LENGTH_LONG
                    ).show()

                    return@setOnClickListener
                }
            }

            val prefs = getSharedPreferences(
                "alarm_data",
                MODE_PRIVATE
            )

// Check which alarm slot is available
            val slot = when {
                !prefs.getBoolean("alarm_1_saved", false) -> 1
                !prefs.getBoolean("alarm_2_saved", false) -> 2
                else -> 0
            }

            if (slot == 0) {

                Toast.makeText(
                    this,
                    "Maximum 2 alarms allowed",
                    Toast.LENGTH_LONG
                ).show()

            } else {

                val ringtoneUri = selectedRingtoneUri
                    ?: RingtoneManager.getDefaultUri(
                        RingtoneManager.TYPE_ALARM
                    )

                prefs.edit() {
                    putBoolean("alarm_${slot}_saved", true)
                        .putString("alarm_${slot}_name", alarmName)
                        .putInt("alarm_${slot}_hour", hour)
                        .putInt("alarm_${slot}_minute", minute)
                        .putString(
                            "alarm_${slot}_days",
                            selectedDays.joinToString(",")
                        )
                        .putString(
                            "alarm_${slot}_ringtone",
                            ringtoneUri?.toString()
                        )
                }
                AlarmScheduler.schedule(
                    this,
                    slot,
                    hour,
                    minute,
                    alarmName
                )

                Toast.makeText(
                    this,
                    "Alarm $slot Saved Successfully!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
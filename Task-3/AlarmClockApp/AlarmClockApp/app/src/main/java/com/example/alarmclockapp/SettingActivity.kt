package com.example.alarmclockapp

import android.annotation.SuppressLint
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.materialswitch.MaterialSwitch

class SettingActivity : AppCompatActivity() {

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setting)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        val prefs = getSharedPreferences(
            "alarm_settings",
            MODE_PRIVATE
        )

        // Alarm Volume
        val seekBar = findViewById<SeekBar>(
            R.id.seekAlarmVolume
        )

        val tvVolumePercent = findViewById<TextView>(
            R.id.tvVolumePercent
        )

        val savedVolume = prefs.getInt("volume", 50)

        seekBar.progress = savedVolume
        tvVolumePercent.text = "$savedVolume%"

        seekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    tvVolumePercent.text = "$progress%"

                    prefs.edit {
                        putInt("volume", progress)
                    }
                }

                override fun onStartTrackingTouch(
                    seekBar: SeekBar?
                ) {}

                override fun onStopTrackingTouch(
                    seekBar: SeekBar?
                ) {}
            }
        )

        // Alarm Sound
        val tvSelectedSound = findViewById<TextView>(
            R.id.tvSelectedSound
        )

        val savedUri = prefs.getString("alarm_sound_uri", null)

        val defaultUri = RingtoneManager.getDefaultUri(
            RingtoneManager.TYPE_ALARM
        )

        val currentUri = savedUri?.let { Uri.parse(it) } ?: defaultUri

        val currentRingtone = RingtoneManager.getRingtone(
            this,
            currentUri
        )

        tvSelectedSound.text = prefs.getString(
            "alarm_sound",
            currentRingtone?.getTitle(this) ?: "Default Alarm"
        )

        // Ringtone Picker
        val ringtonePicker = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val selectedUri: Uri? =
                    result.data?.getParcelableExtra(
                        RingtoneManager.EXTRA_RINGTONE_PICKED_URI
                    )

                if (selectedUri != null) {

                    val selectedRingtone =
                        RingtoneManager.getRingtone(
                            this,
                            selectedUri
                        )

                    val soundName =
                        selectedRingtone?.getTitle(this)
                            ?: "Selected Alarm"

                    tvSelectedSound.text = soundName

                    prefs.edit {
                        putString("alarm_sound", soundName)
                        putString(
                            "alarm_sound_uri",
                            selectedUri.toString()
                        )
                    }
                }
            }
        }

        tvSelectedSound.setOnClickListener {

            val intent = Intent(
                RingtoneManager.ACTION_RINGTONE_PICKER
            ).apply {

                putExtra(
                    RingtoneManager.EXTRA_RINGTONE_TYPE,
                    RingtoneManager.TYPE_ALARM
                )

                putExtra(
                    RingtoneManager.EXTRA_RINGTONE_TITLE,
                    "Select Alarm Sound"
                )

                putExtra(
                    RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                    currentUri
                )

                putExtra(
                    RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT,
                    false
                )

                putExtra(
                    RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT,
                    true
                )
            }

            ringtonePicker.launch(intent)
        }

        // Vibration
        val switchVibration = findViewById<MaterialSwitch>(
            R.id.switchVibration
        )

        switchVibration.isChecked =
            prefs.getBoolean("vibration", true)

        switchVibration.setOnCheckedChangeListener {
                _, isChecked ->

            prefs.edit {
                putBoolean("vibration", isChecked)
            }
        }

        // Snooze Duration
        val spinnerSnooze = findViewById<Spinner>(
            R.id.spinnerSnooze
        )

        val savedSnooze = prefs.getInt("snooze", 0)

        spinnerSnooze.setSelection(savedSnooze)

        spinnerSnooze.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    prefs.edit {
                        putInt("snooze", position)
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }
    }
}
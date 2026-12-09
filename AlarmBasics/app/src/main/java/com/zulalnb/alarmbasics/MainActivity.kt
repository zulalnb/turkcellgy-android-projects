package com.zulalnb.alarmbasics

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.zulalnb.alarmbasics.databinding.ActivityMainBinding
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var alarmScheduler: AlarmScheduler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        alarmScheduler = AlarmScheduler(this)
        setupListeners()
        renderAlarmState(alarmScheduler.getActiveAlarm())
    }

    override fun onResume() {
        super.onResume()
        renderAlarmState(alarmScheduler.getActiveAlarm())
    }

    private fun setupListeners() {
        binding.btnSetAlarm.setOnClickListener {
            showTimePicker()
        }

        binding.btnCancelAlarm.setOnClickListener {
            alarmScheduler.cancel()
            renderAlarmState(null)
            Snackbar.make(binding.root, R.string.snackbar_alarm_cancelled, Snackbar.LENGTH_SHORT)
                .show()
        }
    }

    private fun showTimePicker() {
        val activeAlarm = alarmScheduler.getActiveAlarm()
        val now = Calendar.getInstance()
        val initialHour = activeAlarm?.hour ?: now[Calendar.HOUR_OF_DAY]
        val initialMinute = activeAlarm?.minute ?: now[Calendar.MINUTE]

        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(initialHour)
            .setMinute(initialMinute)
            .setTitleText(R.string.time_picker_title)
            .build()

        picker.addOnPositiveButtonClickListener {
            val scheduledAlarm = alarmScheduler.schedule(picker.hour, picker.minute)
            renderAlarmState(scheduledAlarm)

            val messageRes = if (scheduledAlarm.isTomorrow) {
                R.string.snackbar_alarm_set_tomorrow
            } else {
                R.string.snackbar_alarm_set_today
            }
            Snackbar.make(
                binding.root,
                getString(messageRes, scheduledAlarm.formattedTime),
                Snackbar.LENGTH_SHORT,
            ).show()
        }

        picker.show(supportFragmentManager, TIME_PICKER_TAG)
    }

    private fun renderAlarmState(alarm: ScheduledAlarm?) {
        if (alarm == null) {
            binding.ivAlarmStatus.setImageResource(R.drawable.ic_alarm_off)
            binding.tvAlarmStatus.setText(R.string.alarm_status_none)
            binding.tvAlarmTime.setText(R.string.alarm_time_placeholder)
            binding.tvAlarmDetail.setText(R.string.alarm_detail_none)
            binding.btnSetAlarm.setText(R.string.action_set_alarm)
            binding.btnCancelAlarm.isVisible = false
        } else {
            binding.ivAlarmStatus.setImageResource(R.drawable.ic_alarm)
            binding.tvAlarmStatus.setText(R.string.alarm_status_active)
            binding.tvAlarmTime.text = alarm.formattedTime
            val detailRes = if (alarm.isTomorrow) {
                R.string.alarm_detail_tomorrow
            } else {
                R.string.alarm_detail_today
            }
            binding.tvAlarmDetail.text = getString(detailRes, alarm.formattedTime)
            binding.btnSetAlarm.setText(R.string.action_change_alarm)
            binding.btnCancelAlarm.isVisible = true
        }
    }

    companion object {
        private const val TIME_PICKER_TAG = "alarm_time_picker"
    }
}

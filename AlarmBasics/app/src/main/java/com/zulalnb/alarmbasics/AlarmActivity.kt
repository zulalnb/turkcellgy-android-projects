package com.zulalnb.alarmbasics

import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.zulalnb.alarmbasics.databinding.ActivityAlarmBinding
import java.util.Calendar
import java.util.Locale

class AlarmActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlarmBinding
    private var ringtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.tvRingingTime.text = resolveAlarmTime()
        binding.btnCloseAlarm.setOnClickListener {
            closeAlarm()
        }

        startRingtone()
    }

    override fun onDestroy() {
        stopRingtone()
        super.onDestroy()
    }

    private fun resolveAlarmTime(): String {
        val extraTime = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_TIME)
        if (!extraTime.isNullOrBlank()) {
            return extraTime
        }
        val now = Calendar.getInstance()
        return String.format(
            Locale.getDefault(),
            "%02d:%02d",
            now[Calendar.HOUR_OF_DAY],
            now[Calendar.MINUTE],
        )
    }

    private fun startRingtone() {
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return

        ringtone = RingtoneManager.getRingtone(this, alarmUri)?.also {
            it.play()
        }
    }

    private fun stopRingtone() {
        ringtone?.let { activeRingtone ->
            if (activeRingtone.isPlaying) {
                activeRingtone.stop()
            }
        }
        ringtone = null
    }

    private fun closeAlarm() {
        stopRingtone()
        finish()
    }
}

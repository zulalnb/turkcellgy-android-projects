package com.zulalnb.alarmbasics

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import java.util.Calendar
import java.util.Locale

data class ScheduledAlarm(
    val triggerAtMillis: Long,
    val hour: Int,
    val minute: Int,
    val isTomorrow: Boolean
) {
    val formattedTime: String
        get() = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
}

class AlarmScheduler(context: Context) {

    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun schedule(hour: Int, minute: Int): ScheduledAlarm {
        val now = Calendar.getInstance()
        val selected = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val isTomorrow = selected.timeInMillis <= now.timeInMillis
        if (isTomorrow) {
            selected.add(Calendar.DAY_OF_YEAR, 1)
        }

        val scheduledAlarm = ScheduledAlarm(
            triggerAtMillis = selected.timeInMillis,
            hour = hour,
            minute = minute,
            isTomorrow = isTomorrow
        )

        val pendingIntent = createPendingIntent(scheduledAlarm.formattedTime)
        alarmManager.set(AlarmManager.RTC_WAKEUP, scheduledAlarm.triggerAtMillis, pendingIntent)

        prefs.edit {
            putLong(KEY_TRIGGER_AT_MILLIS, scheduledAlarm.triggerAtMillis)
        }

        return scheduledAlarm
    }

    fun cancel() {
        val pendingIntent = createPendingIntent(alarmTime = null)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
        clearSavedAlarm()
    }

    fun clearSavedAlarm() {
        prefs.edit {
            remove(KEY_TRIGGER_AT_MILLIS)
        }
    }

    fun getActiveAlarm(): ScheduledAlarm? {
        val triggerAtMillis = prefs.getLong(KEY_TRIGGER_AT_MILLIS, NO_ALARM)
        if (triggerAtMillis == NO_ALARM || triggerAtMillis <= System.currentTimeMillis()) {
            if (triggerAtMillis != NO_ALARM) {
                clearSavedAlarm()
            }
            return null
        }

        val now = Calendar.getInstance()
        val alarmCalendar = Calendar.getInstance().apply {
            timeInMillis = triggerAtMillis
        }

        val isTomorrow =
            alarmCalendar.get(Calendar.YEAR) != now.get(Calendar.YEAR) ||
                alarmCalendar.get(Calendar.DAY_OF_YEAR) != now.get(Calendar.DAY_OF_YEAR)

        return ScheduledAlarm(
            triggerAtMillis = triggerAtMillis,
            hour = alarmCalendar.get(Calendar.HOUR_OF_DAY),
            minute = alarmCalendar.get(Calendar.MINUTE),
            isTomorrow = isTomorrow
        )
    }

    private fun createPendingIntent(alarmTime: String?): PendingIntent {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            if (alarmTime != null) {
                putExtra(EXTRA_ALARM_TIME, alarmTime)
            }
        }
        return PendingIntent.getBroadcast(
            appContext,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val PREFS_NAME = "alarm_basics_prefs"
        private const val KEY_TRIGGER_AT_MILLIS = "trigger_at_millis"
        private const val NO_ALARM = -1L
        private const val ALARM_REQUEST_CODE = 1
        const val EXTRA_ALARM_TIME = "com.zulalnb.alarmbasics.EXTRA_ALARM_TIME"
    }
}

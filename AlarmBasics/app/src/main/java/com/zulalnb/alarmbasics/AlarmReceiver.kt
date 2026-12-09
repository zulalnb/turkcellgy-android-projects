package com.zulalnb.alarmbasics

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        AlarmScheduler(context).clearSavedAlarm()

        val alarmTime = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_TIME)
        val alarmIntent = Intent(context, AlarmActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            alarmTime?.let { putExtra(AlarmScheduler.EXTRA_ALARM_TIME, it) }
        }
        context.startActivity(alarmIntent)
    }
}

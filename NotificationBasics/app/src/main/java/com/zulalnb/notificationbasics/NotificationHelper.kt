package com.zulalnb.notificationbasics

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

object NotificationHelper {

    private val notificationIdGenerator = AtomicInteger(1)

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = context.getString(R.string.default_notification_channel_id)
            val channel = NotificationChannel(
                channelId,
                context.getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.channel_description)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun createDetailIntent(
        context: Context,
        title: String?,
        message: String?,
        sentTime: String? = currentTimeFormatted(),
        source: String? = NotificationActivity.SOURCE_LOCAL,
    ): Intent = Intent(context, NotificationActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(NotificationActivity.EXTRA_TITLE, title)
        putExtra(NotificationActivity.EXTRA_MESSAGE, message)
        putExtra(NotificationActivity.EXTRA_TIME, sentTime)
        putExtra(NotificationActivity.EXTRA_SOURCE, source)
    }

    fun showNotification(
        context: Context,
        title: String,
        message: String,
        sentTime: String = currentTimeFormatted(),
        source: String = NotificationActivity.SOURCE_LOCAL,
    ) {
        createNotificationChannel(context)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = context.getString(R.string.default_notification_channel_id)
        val notificationId = notificationIdGenerator.getAndIncrement()

        val notificationIntent = createDetailIntent(
            context = context,
            title = title,
            message = message,
            sentTime = sentTime,
            source = source,
        )

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        notificationManager.notify(notificationId, builder.build())
    }

    fun formatTimestamp(timestampMillis: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMillis))

    fun currentTimeFormatted(): String = formatTimestamp(System.currentTimeMillis())
}

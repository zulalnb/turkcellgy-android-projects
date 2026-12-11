package com.zulalnb.notificationbasics

import android.content.Intent
import android.os.Bundle
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class NotificationService : FirebaseMessagingService() {

    override fun handleIntent(intent: Intent) {
        val enrichedIntent = enrichNotificationIntent(intent)
        super.handleIntent(enrichedIntent)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title?.takeIf { it.isNotBlank() }
            ?: message.data[NotificationActivity.EXTRA_TITLE]?.takeIf { it.isNotBlank() }
            ?: message.data["title"]?.takeIf { it.isNotBlank() }
            ?: getString(R.string.app_name)
        val body = message.notification?.body?.takeIf { it.isNotBlank() }
            ?: message.data[NotificationActivity.EXTRA_MESSAGE]?.takeIf { it.isNotBlank() }
            ?: message.data["body"]?.takeIf { it.isNotBlank() }
            ?: message.data["message"]?.takeIf { it.isNotBlank() }
            ?: return
        val sentTime = message.sentTime.takeIf { it > 0L }
            ?.let(NotificationHelper::formatTimestamp)
            ?: NotificationHelper.currentTimeFormatted()

        NotificationHelper.showNotification(
            context = this,
            title = title,
            message = body,
            sentTime = sentTime,
            source = NotificationActivity.SOURCE_FCM,
        )
    }

    private fun enrichNotificationIntent(originalIntent: Intent): Intent {
        val action = originalIntent.action
        if (action != ACTION_REMOTE_INTENT && action != ACTION_DIRECT_BOOT_REMOTE_INTENT) {
            return originalIntent
        }

        val extras = originalIntent.extras ?: return originalIntent
        val messageType = extras.getString("message_type")
        if (messageType != null && messageType != "gcm") {
            return originalIntent
        }

        val isNotificationPayload =
            extras.getString("gcm.n.e") == "1" || extras.getString("gcm.notification.e") == "1"
        if (!isNotificationPayload) {
            return originalIntent
        }

        NotificationHelper.createNotificationChannel(this)

        val title = firstNonBlank(
            extras,
            "gcm.n.title",
            "gcm.notification.title",
            NotificationActivity.EXTRA_TITLE,
            "title",
        ) ?: getString(R.string.app_name)
        val body = firstNonBlank(
            extras,
            "gcm.n.body",
            "gcm.notification.body",
            NotificationActivity.EXTRA_MESSAGE,
            "body",
            "message",
        )
        val sentTime = extractSentTime(extras)

        return Intent(originalIntent).apply {
            putExtra(NotificationActivity.EXTRA_TITLE, title)
            if (body != null) {
                putExtra(NotificationActivity.EXTRA_MESSAGE, body)
            }
            putExtra(NotificationActivity.EXTRA_TIME, sentTime)
            putExtra(NotificationActivity.EXTRA_SOURCE, NotificationActivity.SOURCE_FCM)

            val hasClickAction =
                firstNonBlank(extras, "gcm.n.click_action", "gcm.notification.click_action") != null
            if (!hasClickAction) {
                putExtra("gcm.n.click_action", NotificationActivity.ACTION_OPEN_NOTIFICATION)
            }
        }
    }

    private fun firstNonBlank(extras: Bundle, vararg keys: String): String? =
        keys.firstNotNullOfOrNull { key -> extras.getString(key)?.takeIf { it.isNotBlank() } }

    private fun extractSentTime(extras: Bundle): String {
        val sentTimeMillis = extras.getLong("google.sent_time", 0L).takeIf { it > 0L }
            ?: extras.getString("google.sent_time")?.toLongOrNull()?.takeIf { it > 0L }
        return sentTimeMillis?.let(NotificationHelper::formatTimestamp)
            ?: NotificationHelper.currentTimeFormatted()
    }

    companion object {
        private const val ACTION_REMOTE_INTENT = "com.google.android.c2dm.intent.RECEIVE"
        private const val ACTION_DIRECT_BOOT_REMOTE_INTENT =
            "com.google.firebase.messaging.RECEIVE_DIRECT_BOOT"
    }
}

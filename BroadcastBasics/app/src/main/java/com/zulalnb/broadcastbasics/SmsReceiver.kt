package com.zulalnb.broadcastbasics

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val sender = messages.firstNotNullOfOrNull {
            it.displayOriginatingAddress ?: it.originatingAddress
        } ?: context.getString(R.string.unknown_sender)
        val messageContent = messages.joinToString(separator = "") {
            it.displayMessageBody ?: it.messageBody.orEmpty()
        }

        Log.d(TAG, "SMS received from=$sender, body=$messageContent")
        BroadcastStore.onSystemSmsReceived(
            BroadcastMessage(
                sender = sender,
                body = messageContent,
            ),
        )
    }

    private companion object {
        const val TAG = "SmsReceiver"
    }
}

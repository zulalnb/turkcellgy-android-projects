package com.zulalnb.broadcastbasics

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

// Kendi yayınlarınızı oluşturabilir ve kendi
// uygulamalarınızda bu yayınları yakalayabilirsiniz.
class CustomReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_CUSTOM_BROADCAST) return

        val sender = intent.getStringExtra(EXTRA_SENDER)
            .orEmpty()
            .ifBlank { context.getString(R.string.unknown_sender) }
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
        if (body.isBlank()) return

        Log.d(TAG, "Custom broadcast received from=$sender, body=$body")
        BroadcastStore.onCustomMessageReceived(
            BroadcastMessage(
                sender = sender,
                body = body,
            ),
        )
    }

    companion object {
        const val ACTION_CUSTOM_BROADCAST = "com.zulalnb.broadcastbasics.custombroadcast"
        const val EXTRA_SENDER = "extra_sender"
        const val EXTRA_BODY = "extra_body"
        private const val TAG = "CustomReceiver"
    }
}

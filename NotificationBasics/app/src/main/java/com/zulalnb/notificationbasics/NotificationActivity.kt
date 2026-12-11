package com.zulalnb.notificationbasics

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

class NotificationActivity : AppCompatActivity() {

    private lateinit var tvBadgeLabel: TextView
    private lateinit var tvTitle: TextView
    private lateinit var tvContent: TextView
    private lateinit var tvTimestamp: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notification)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        tvBadgeLabel = findViewById(R.id.tvBadgeLabel)
        tvTitle = findViewById(R.id.tvTitle)
        tvContent = findViewById(R.id.tvContent)
        tvTimestamp = findViewById(R.id.tvTimestamp)
        val btnBackHome = findViewById<MaterialButton>(R.id.btnBackHome)

        toolbar.setNavigationOnClickListener { navigateHome() }
        btnBackHome.setOnClickListener { navigateHome() }

        renderNotificationIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        renderNotificationIntent(intent)
    }

    private fun renderNotificationIntent(targetIntent: Intent?) {
        val title = targetIntent?.getStringExtra(EXTRA_TITLE)
            ?: targetIntent?.getStringExtra("title")
        val message = targetIntent?.getStringExtra(EXTRA_MESSAGE)
            ?: targetIntent?.getStringExtra("body")
            ?: targetIntent?.getStringExtra("message")
        val sentTime = targetIntent?.getStringExtra(EXTRA_TIME)
        val source = targetIntent?.getStringExtra(EXTRA_SOURCE)

        tvBadgeLabel.setText(
            when (source) {
                SOURCE_FCM -> R.string.detail_badge_fcm
                SOURCE_LOCAL -> R.string.detail_badge_local
                else -> R.string.detail_badge_label
            },
        )

        tvTitle.text = title?.takeIf { it.isNotBlank() } ?: getString(R.string.detail_empty_title)
        tvContent.text = message?.takeIf { it.isNotBlank() }
            ?: getString(R.string.detail_empty_message)

        if (!sentTime.isNullOrBlank()) {
            tvTimestamp.visibility = View.VISIBLE
            tvTimestamp.text = getString(R.string.detail_sent_time, sentTime)
        } else {
            tvTimestamp.visibility = View.GONE
        }
    }

    private fun navigateHome() {
        if (isTaskRoot) {
            val homeIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(homeIntent)
        }
        finish()
    }

    companion object {
        const val ACTION_OPEN_NOTIFICATION = "com.zulalnb.notificationbasics.OPEN_NOTIFICATION"
        const val EXTRA_TITLE = "extra_notification_title"
        const val EXTRA_MESSAGE = "extra_notification_message"
        const val EXTRA_TIME = "extra_notification_time"
        const val EXTRA_SOURCE = "extra_notification_source"
        const val SOURCE_LOCAL = "local"
        const val SOURCE_FCM = "fcm"
    }
}

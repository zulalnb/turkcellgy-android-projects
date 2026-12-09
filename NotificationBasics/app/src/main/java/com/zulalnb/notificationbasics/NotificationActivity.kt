package com.zulalnb.notificationbasics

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
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvContent = findViewById<TextView>(R.id.tvContent)
        val tvTimestamp = findViewById<TextView>(R.id.tvTimestamp)
        val btnBackHome = findViewById<MaterialButton>(R.id.btnBackHome)

        toolbar.setNavigationOnClickListener { finish() }
        btnBackHome.setOnClickListener { finish() }

        val title = intent.getStringExtra(EXTRA_TITLE)
        val message = intent.getStringExtra(EXTRA_MESSAGE)
        val sentTime = intent.getStringExtra(EXTRA_TIME)

        tvTitle.text = title?.takeIf { it.isNotBlank() } ?: getString(R.string.detail_empty_title)
        tvContent.text = message?.takeIf { it.isNotBlank() } ?: getString(R.string.detail_empty_message)

        if (!sentTime.isNullOrBlank()) {
            tvTimestamp.visibility = View.VISIBLE
            tvTimestamp.text = getString(R.string.detail_sent_time, sentTime)
        } else {
            tvTimestamp.visibility = View.GONE
        }
    }

    companion object {
        const val EXTRA_TITLE = "extra_notification_title"
        const val EXTRA_MESSAGE = "extra_notification_message"
        const val EXTRA_TIME = "extra_notification_time"
    }
}
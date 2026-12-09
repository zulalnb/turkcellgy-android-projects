package com.zulalnb.notificationbasics

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var etNotificationTitle: TextInputEditText
    private lateinit var etNotificationMessage: TextInputEditText
    private lateinit var tvNotificationStatus: TextView

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                createNotification()
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.permission_denied_message),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etNotificationTitle = findViewById(R.id.etNotificationTitle)
        etNotificationMessage = findViewById(R.id.etNotificationMessage)
        tvNotificationStatus = findViewById(R.id.tvNotificationStatus)

        createNotificationChannel()

        val btnCreateNotification = findViewById<MaterialButton>(R.id.btnCreateNotification)
        btnCreateNotification.setOnClickListener {
            requestPermissionAndCreateNotification()
        }
    }

    private fun requestPermissionAndCreateNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isPermissionGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (isPermissionGranted) {
                createNotification()
            } else {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            createNotification()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.channel_description)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun createNotification() {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        val title = etNotificationTitle.text?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: getString(R.string.default_notification_title)
        val message = etNotificationMessage.text?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: getString(R.string.default_notification_message)
        val sentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        val notificationIntent = Intent(this, NotificationActivity::class.java).apply {
            putExtra(NotificationActivity.EXTRA_TITLE, title)
            putExtra(NotificationActivity.EXTRA_MESSAGE, message)
            putExtra(NotificationActivity.EXTRA_TIME, sentTime)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        notificationManager.notify(NOTIFICATION_ID, builder.build())
        tvNotificationStatus.text = getString(R.string.status_sent, sentTime)
    }

    companion object {
        private const val CHANNEL_ID = "notification_basics_high_channel"
        private const val NOTIFICATION_ID = 1
    }
}
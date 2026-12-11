package com.zulalnb.notificationbasics

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    private lateinit var etNotificationTitle: TextInputEditText
    private lateinit var etNotificationMessage: TextInputEditText
    private lateinit var tvNotificationStatus: TextView
    private var shouldSendAfterPermission = false

    private val prefs by lazy {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
    }

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            val sendNow = shouldSendAfterPermission
            shouldSendAfterPermission = false

            if (isGranted) {
                if (sendNow) {
                    createNotification()
                }
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.permission_denied_message),
                    Toast.LENGTH_SHORT,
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

        NotificationHelper.createNotificationChannel(this)
        FirebaseMessaging.getInstance().setNotificationDelegationEnabled(false)

        if (savedInstanceState == null) {
            if (!forwardNotificationIntentIfPresent(intent)) {
                ensureNotificationPermission(sendWhenGranted = false)
            }
        }

        val btnCreateNotification = findViewById<MaterialButton>(R.id.btnCreateNotification)
        btnCreateNotification.setOnClickListener {
            ensureNotificationPermission(sendWhenGranted = true)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        forwardNotificationIntentIfPresent(intent)
    }

    private fun forwardNotificationIntentIfPresent(targetIntent: Intent?): Boolean {
        val extras = targetIntent?.extras ?: return false

        val hasFcmMetadata = extras.containsKey("google.message_id") ||
            extras.containsKey("google.sent_time") ||
            extras.containsKey("from")
        val title = extras.getString(NotificationActivity.EXTRA_TITLE)?.takeIf { it.isNotBlank() }
            ?: extras.getString("title")?.takeIf { it.isNotBlank() }
        val message = extras.getString(NotificationActivity.EXTRA_MESSAGE)?.takeIf { it.isNotBlank() }
            ?: extras.getString("body")?.takeIf { it.isNotBlank() }
            ?: extras.getString("message")?.takeIf { it.isNotBlank() }

        if (!hasFcmMetadata && title == null && message == null) {
            return false
        }

        val sentTime = extras.getString(NotificationActivity.EXTRA_TIME)?.takeIf { it.isNotBlank() }
            ?: extras.getLong("google.sent_time", 0L).takeIf { it > 0L }
                ?.let(NotificationHelper::formatTimestamp)
            ?: NotificationHelper.currentTimeFormatted()
        val source = extras.getString(NotificationActivity.EXTRA_SOURCE)
            ?: if (hasFcmMetadata) NotificationActivity.SOURCE_FCM else NotificationActivity.SOURCE_LOCAL

        val detailIntent = NotificationHelper.createDetailIntent(
            context = this,
            title = title ?: getString(R.string.app_name),
            message = message,
            sentTime = sentTime,
            source = source,
        )

        targetIntent.removeExtra(NotificationActivity.EXTRA_TITLE)
        targetIntent.removeExtra(NotificationActivity.EXTRA_MESSAGE)
        targetIntent.removeExtra(NotificationActivity.EXTRA_TIME)
        targetIntent.removeExtra(NotificationActivity.EXTRA_SOURCE)
        targetIntent.removeExtra("google.message_id")
        targetIntent.removeExtra("google.sent_time")
        targetIntent.removeExtra("from")
        targetIntent.removeExtra("title")
        targetIntent.removeExtra("body")
        targetIntent.removeExtra("message")

        startActivity(detailIntent)
        return true
    }

    private fun ensureNotificationPermission(sendWhenGranted: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isPermissionGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

            if (isPermissionGranted) {
                if (sendWhenGranted) {
                    createNotification()
                }
                return
            }

            val hasRequestedBefore = prefs.getBoolean(KEY_PERMISSION_REQUESTED, false)
            when {
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    showPermissionRationaleDialog(sendWhenGranted)
                }
                hasRequestedBefore -> {
                    showNotificationSettingsDialog()
                }
                else -> {
                    launchNotificationPermissionRequest(sendWhenGranted)
                }
            }
        } else {
            if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
                if (sendWhenGranted) {
                    createNotification()
                }
            } else {
                showNotificationSettingsDialog()
            }
        }
    }

    private fun launchNotificationPermissionRequest(sendWhenGranted: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            shouldSendAfterPermission = sendWhenGranted
            prefs.edit { putBoolean(KEY_PERMISSION_REQUESTED, true) }
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun showPermissionRationaleDialog(sendWhenGranted: Boolean) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.permission_rationale_title)
            .setMessage(R.string.permission_rationale_message)
            .setPositiveButton(R.string.action_allow) { _, _ ->
                launchNotificationPermissionRequest(sendWhenGranted)
            }
            .setNegativeButton(R.string.action_not_now, null)
            .show()
    }

    private fun showNotificationSettingsDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.permission_settings_title)
            .setMessage(R.string.permission_settings_message)
            .setPositiveButton(R.string.action_open_settings) { _, _ ->
                openAppNotificationSettings()
            }
            .setNegativeButton(R.string.action_not_now, null)
            .show()
    }

    private fun openAppNotificationSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
        }
        startActivity(intent)
    }

    fun createNotification() {
        val title = etNotificationTitle.text?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: getString(R.string.default_notification_title)
        val message = etNotificationMessage.text?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: getString(R.string.default_notification_message)
        val sentTime = NotificationHelper.currentTimeFormatted()

        NotificationHelper.showNotification(
            context = this,
            title = title,
            message = message,
            sentTime = sentTime,
            source = NotificationActivity.SOURCE_LOCAL,
        )
        tvNotificationStatus.text = getString(R.string.status_sent, sentTime)
    }

    companion object {
        private const val PREFS_NAME = "notification_permission_prefs"
        private const val KEY_PERMISSION_REQUESTED = "post_notifications_requested"
    }
}

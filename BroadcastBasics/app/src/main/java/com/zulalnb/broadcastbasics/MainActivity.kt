package com.zulalnb.broadcastbasics

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.StyleSpan
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.zulalnb.broadcastbasics.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

// Android işletim sistemi içerisinde broadcast yani yayın mantığı bulundurur.
// Broadcast Receiver (Yayın Yakalayıcı) uygulama içinde yayınları yakalamamızı sağlar.

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val customReceiver = CustomReceiver()
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "RECEIVE_SMS permission granted")
        } else {
            Log.w(TAG, "RECEIVE_SMS permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnSendFakeSms.setOnClickListener {
            sendFakeSmsBroadcast()
        }

        observeBroadcasts()
        requestSmsPermissionIfNeeded()
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this,
            customReceiver,
            IntentFilter(CustomReceiver.ACTION_CUSTOM_BROADCAST),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onStop() {
        unregisterReceiver(customReceiver)
        super.onStop()
    }

    private fun observeBroadcasts() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    BroadcastStore.systemSms.collect { message ->
                        renderMessage(
                            message = message,
                            senderView = binding.tvSystemSmsSender,
                            bodyView = binding.tvSystemSmsBody,
                            timeView = binding.tvSystemSmsTime,
                            emptyTextResId = R.string.empty_system_sms,
                        )
                    }
                }
                launch {
                    BroadcastStore.customMessage.collect { message ->
                        renderMessage(
                            message = message,
                            senderView = binding.tvCustomSender,
                            bodyView = binding.tvCustomBody,
                            timeView = binding.tvCustomTime,
                            emptyTextResId = R.string.empty_custom_message,
                        )
                    }
                }
            }
        }
    }

    private fun renderMessage(
        message: BroadcastMessage?,
        senderView: TextView,
        bodyView: TextView,
        timeView: TextView,
        emptyTextResId: Int,
    ) {
        if (message == null) {
            senderView.isVisible = false
            bodyView.setText(emptyTextResId)
            timeView.isVisible = false
            return
        }

        senderView.isVisible = true
        senderView.text = getString(R.string.sender_label, message.sender)
        bodyView.text = formatMessageBody(message.body)
        timeView.isVisible = true
        timeView.text = getString(R.string.timestamp_label, timeFormat.format(Date(message.timestampMillis)))
    }

    private fun formatMessageBody(body: String): CharSequence {
        val spannable = SpannableString(body)
        VERIFICATION_CODE_REGEX.findAll(body).forEach { match ->
            spannable.setSpan(
                StyleSpan(Typeface.BOLD),
                match.range.first,
                match.range.last + 1,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
        return spannable
    }

    private fun sendFakeSmsBroadcast() {
        val code = Random.nextInt(100_000, 1_000_000)
        val intent = Intent(CustomReceiver.ACTION_CUSTOM_BROADCAST).apply {
            setPackage(packageName)
            putExtra(CustomReceiver.EXTRA_SENDER, getString(R.string.fake_sms_sender))
            putExtra(CustomReceiver.EXTRA_BODY, getString(R.string.fake_sms_body_format, code))
        }
        sendBroadcast(intent)
    }

    private fun requestSmsPermissionIfNeeded() {
        val isGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECEIVE_SMS,
        ) == PackageManager.PERMISSION_GRANTED

        if (!isGranted) {
            smsPermissionLauncher.launch(Manifest.permission.RECEIVE_SMS)
        }
    }

    private companion object {
        const val TAG = "MainActivity"
        val VERIFICATION_CODE_REGEX = Regex("""\b\d{4,8}\b""")
    }
}

package com.zulalnb.servicebasics

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private var exampleService: ExampleService? = null
    private var isBound = false
    private lateinit var tvResult: TextView

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? ExampleService.ServiceBinder ?: return
            val boundService = binder.getService()
            exampleService = boundService
            isBound = true

            val number = boundService.getNumber()
            Log.d(TAG, "Service connected. getNumber() = $number")
            tvResult.text = getString(R.string.service_connected_result, number)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            exampleService = null
            Log.d(TAG, "Service disconnected")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        tvResult = findViewById(R.id.tvResult)
    }

    override fun onStart() {
        super.onStart()
        val intent = Intent(this, ExampleService::class.java)
        bindService(intent, serviceConnection, BIND_AUTO_CREATE)
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
            exampleService = null
        }
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
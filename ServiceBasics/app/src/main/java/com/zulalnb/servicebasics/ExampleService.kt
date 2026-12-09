package com.zulalnb.servicebasics

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder

class ExampleService : Service() {

    private val serviceBinder: IBinder = ServiceBinder()

    override fun onBind(intent: Intent): IBinder {
        return serviceBinder
    }

    fun getNumber(): Int {
        return 1
    }

    inner class ServiceBinder : Binder() {
        fun getService(): ExampleService {
            return this@ExampleService
        }
    }
}
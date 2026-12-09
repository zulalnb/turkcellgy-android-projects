package com.zulalnb.broadcastbasics

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BroadcastMessage(
    val sender: String,
    val body: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)

object BroadcastStore {

    private val _systemSms = MutableStateFlow<BroadcastMessage?>(null)
    val systemSms: StateFlow<BroadcastMessage?> = _systemSms.asStateFlow()

    private val _customMessage = MutableStateFlow<BroadcastMessage?>(null)
    val customMessage: StateFlow<BroadcastMessage?> = _customMessage.asStateFlow()

    fun onSystemSmsReceived(message: BroadcastMessage) {
        _systemSms.value = message
    }

    fun onCustomMessageReceived(message: BroadcastMessage) {
        _customMessage.value = message
    }
}

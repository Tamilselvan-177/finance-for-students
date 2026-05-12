package com.hackandslash.financeforstudent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hackandslash.financeforstudent.model.CoachChatRequest
import com.hackandslash.financeforstudent.model.CoachData
import com.hackandslash.financeforstudent.network.RetrofitClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.InterruptedIOException
import java.net.SocketTimeoutException

class CoachViewModel : ViewModel() {

    private val _coachData = MutableStateFlow<CoachData?>(null)
    val coachData: StateFlow<CoachData?> = _coachData

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadCoachData()
    }

    fun loadCoachData() {
        viewModelScope.launch {
            _isLoading.value = true
            fetchCoachData(
                onFailure = { message -> _error.value = message }
            )
            _isLoading.value = false
        }
    }

    fun sendMessage(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            _isSending.value = true
            _error.value = null
            try {
                val response = RetrofitClient.instance.sendCoachMessage(
                    CoachChatRequest(message = trimmed)
                )
                if (response.isSuccessful && response.body() != null) {
                    _coachData.value = response.body()
                } else {
                    _error.value = "Coach could not answer right now."
                }
            } catch (e: Exception) {
                if (isTimeoutError(e)) {
                    _error.value = "Coach is still thinking. Refreshing conversation..."
                    scheduleSilentRefresh()
                } else {
                    _error.value = "Coach message failed: ${e.message}"
                }
            } finally {
                _isSending.value = false
            }
        }
    }

    private suspend fun fetchCoachData(
        onFailure: (String) -> Unit
    ): CoachData? {
        return try {
            val response = RetrofitClient.instance.getCoachData()
            if (response.isSuccessful && response.body() != null) {
                _coachData.value = response.body()
                _error.value = null
                response.body()
            } else {
                onFailure("Could not load coach right now.")
                null
            }
        } catch (e: Exception) {
            onFailure("Coach connection failed: ${e.message}")
            null
        }
    }

    private fun scheduleSilentRefresh() {
        viewModelScope.launch {
            val retryDelays = listOf(3000L, 6000L, 10000L)
            for (waitMs in retryDelays) {
                delay(waitMs)
                val coachData = fetchCoachData(onFailure = { })
                if (coachData != null) {
                    _error.value = null
                    return@launch
                }
            }
            _error.value = "Coach reply is taking longer than expected. Tap Reload in a moment."
        }
    }

    private fun isTimeoutError(e: Exception): Boolean {
        return e is SocketTimeoutException ||
            e is InterruptedIOException ||
            (e.message?.contains("timeout", ignoreCase = true) == true)
    }
}

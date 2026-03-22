package com.hackandslash.financeforstudent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hackandslash.financeforstudent.model.ManualEntry
import com.hackandslash.financeforstudent.model.PendingSMSTransaction
import com.hackandslash.financeforstudent.model.ParsedTransaction
import com.hackandslash.financeforstudent.model.UserState
import com.hackandslash.financeforstudent.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class TrackParseState {
    object Idle : TrackParseState()
    object Parsing : TrackParseState()
    data class Parsed(val resultText: String) : TrackParseState()
}

class TrackViewModel : ViewModel() {

    private val _user = MutableStateFlow(UserState("", "Arun", 5, 1, 450, 1000, 85, 12, 1, 1200, 8000, 5600, 2400))
    val user: StateFlow<UserState> = _user

    private val _pending = MutableStateFlow<List<PendingSMSTransaction>>(emptyList())
    val pending: StateFlow<List<PendingSMSTransaction>> = _pending

    private val _parseState = MutableStateFlow<TrackParseState>(TrackParseState.Idle)
    val parseState: StateFlow<TrackParseState> = _parseState

    fun parseVoiceOrText(input: String) {
        viewModelScope.launch {
            _parseState.value = TrackParseState.Parsing
            try {
                val response = RetrofitClient.instance.parseVoiceText(mapOf("text" to input))
                if (response.isSuccessful) {
                    val results = response.body()?.get("results") ?: emptyList()
                    _parseState.value = TrackParseState.Parsed("Parsed ${results.size} items successfully")
                }
            } catch (e: Exception) {
                _parseState.value = TrackParseState.Parsed("Error parsing: ${e.message}")
            }
        }
    }

    fun confirmSMSTransaction(tx: PendingSMSTransaction) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.confirmSMS(tx.id)
                if (response.isSuccessful) {
                    _pending.value = _pending.value.filter { it.id != tx.id }
                    // Update user XP/Level from response if needed
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun addManual(amount: Int, category: String, type: String, note: String) {
        viewModelScope.launch {
            try {
                val entry = ManualEntry(amount, category, type, note)
                val response = RetrofitClient.instance.addManualEntry(entry)
                if (response.isSuccessful) {
                    // Success toast or refresh
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}

package com.hackandslash.financeforstudent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hackandslash.financeforstudent.model.ManualEntry
import com.hackandslash.financeforstudent.model.PendingSMSTransaction
import com.hackandslash.financeforstudent.model.ParsedTransaction
import com.hackandslash.financeforstudent.model.TransactionHistoryItem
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

    private val _history = MutableStateFlow<List<TransactionHistoryItem>>(emptyList())
    val history: StateFlow<List<TransactionHistoryItem>> = _history

    private val _pending = MutableStateFlow<List<PendingSMSTransaction>>(emptyList())
    val pending: StateFlow<List<PendingSMSTransaction>> = _pending

    private val _parseState = MutableStateFlow<TrackParseState>(TrackParseState.Idle)
    val parseState: StateFlow<TrackParseState> = _parseState

    private val _parsedTransactions = MutableStateFlow<List<ParsedTransaction>>(emptyList())
    val parsedTransactions: StateFlow<List<ParsedTransaction>> = _parsedTransactions

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback

    init {
        loadSummary()
        loadTransactionHistory()
    }

    fun loadSummary() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getHomeData()
                if (response.isSuccessful) {
                    response.body()?.user?.let { _user.value = it }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun loadTransactionHistory() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getTransactions()
                if (response.isSuccessful) {
                    _history.value = response.body().orEmpty()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun parseVoiceOrText(input: String) {
        viewModelScope.launch {
            if (input.isBlank()) {
                _parseState.value = TrackParseState.Parsed("Please speak or type a transaction first.")
                _parsedTransactions.value = emptyList()
                return@launch
            }
            _parseState.value = TrackParseState.Parsing
            try {
                val response = RetrofitClient.instance.parseVoiceText(mapOf("text" to input))
                if (response.isSuccessful) {
                    val results = response.body()?.get("results") ?: emptyList()
                    _parsedTransactions.value = results
                    _parseState.value = if (results.isNotEmpty()) {
                        TrackParseState.Parsed("Detected ${results.size} transaction(s). Tap one below to use it.")
                    } else {
                        TrackParseState.Parsed("No transaction found. Try a clearer message.")
                    }
                } else {
                    _parsedTransactions.value = emptyList()
                    _parseState.value = TrackParseState.Parsed("Could not parse that message right now.")
                }
            } catch (e: Exception) {
                _parsedTransactions.value = emptyList()
                _parseState.value = TrackParseState.Parsed("Error parsing: ${e.message}")
            }
        }
    }

    fun detectSms(rawText: String) {
        viewModelScope.launch {
            if (rawText.isBlank()) {
                _feedback.value = "No SMS text found to detect."
                return@launch
            }

            _isSubmitting.value = true
            try {
                val response = RetrofitClient.instance.sendSMS(mapOf("text" to rawText))
                if (response.isSuccessful && response.body() != null) {
                    val detected = response.body()!!
                    _pending.value = listOf(detected) + _pending.value.filterNot { it.id == detected.id }
                    _feedback.value = "SMS detected. Confirm it below."
                } else {
                    _feedback.value = "Could not detect transaction from SMS."
                }
            } catch (e: Exception) {
                _feedback.value = "SMS detection failed: ${e.message}"
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun confirmSMSTransaction(tx: PendingSMSTransaction) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.confirmSMS(tx.id)
                if (response.isSuccessful) {
                    _pending.value = _pending.value.filter { it.id != tx.id }
                    _feedback.value = "Transaction confirmed successfully."
                    loadSummary()
                    loadTransactionHistory()
                }
            } catch (e: Exception) {
                _feedback.value = "Could not confirm transaction."
            }
        }
    }

    fun addManual(amount: Int, category: String, type: String, note: String) {
        viewModelScope.launch {
            if (amount <= 0) {
                _feedback.value = "Enter a valid amount before saving."
                return@launch
            }

            _isSubmitting.value = true
            _feedback.value = null
            try {
                val entry = ManualEntry(
                    amount = amount,
                    category = normalizeCategory(category),
                    type = type,
                    note = note.trim()
                )
                val response = RetrofitClient.instance.addManualEntry(entry)
                if (response.isSuccessful) {
                    _user.value = updateUserStateAfterManualEntry(_user.value, amount, type)
                    _feedback.value = "${type.replaceFirstChar { it.uppercase() }} added successfully."
                    loadSummary()
                    loadTransactionHistory()
                } else {
                    _feedback.value = "Could not save the $type entry."
                }
            } catch (e: Exception) {
                _feedback.value = "Connection failed while saving the entry."
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    private fun normalizeCategory(category: String): String {
        return category.substringAfter(" ", category).trim()
    }

    private fun updateUserStateAfterManualEntry(user: UserState, amount: Int, type: String): UserState {
        return if (type == "credit") {
            user.copy(
                monthlyIncome = user.monthlyIncome + amount,
                budgetLeft = user.budgetLeft + amount
            )
        } else {
            user.copy(
                monthlySpent = user.monthlySpent + amount,
                budgetLeft = (user.budgetLeft - amount).coerceAtLeast(0)
            )
        }
    }
}

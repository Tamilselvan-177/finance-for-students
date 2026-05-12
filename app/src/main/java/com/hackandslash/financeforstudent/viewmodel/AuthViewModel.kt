package com.hackandslash.financeforstudent.viewmodel

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hackandslash.financeforstudent.model.LoginRequest
import com.hackandslash.financeforstudent.model.RegisterRequest
import com.hackandslash.financeforstudent.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Base64

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class AuthViewModel(private val context: Context) : ViewModel() {

    private val TOKEN_KEY = stringPreferencesKey("jwt_token")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _isAuthReady = MutableStateFlow(false)
    val isAuthReady: StateFlow<Boolean> = _isAuthReady

    init {
        checkLoginStatus()
    }

    private fun checkLoginStatus() {
        viewModelScope.launch {
            val token = context.dataStore.data.first()[TOKEN_KEY]
            if (token.isNullOrEmpty()) {
                RetrofitClient.setToken(null)
                _isLoggedIn.value = false
            } else if (isTokenExpired(token)) {
                clearSession("Session expired. Please log in again.")
            } else {
                _isLoggedIn.value = true
                RetrofitClient.setToken(token)
            }
            _isAuthReady.value = true
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = RetrofitClient.instance.login(LoginRequest(email, password))
                if (response.isSuccessful) {
                    val token = response.body()?.access
                    if (token != null) {
                        saveToken(token)
                        _isLoggedIn.value = true
                        onSuccess()
                    } else {
                        _error.value = "Server error: No token returned"
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    _error.value = "Login failed: Incorrect email or password"
                }
            } catch (e: Exception) {
                _error.value = "Connection failed to server. Check your network."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(name: String, email: String, password: String, phone: String, courseYears: Int, currentYear: Int, monthlyIncome: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val request = RegisterRequest(
                    name = name,
                    email = email,
                    password = password,
                    phone = phone,
                    courseYears = courseYears,
                    currentYear = currentYear,
                    monthlyIncome = monthlyIncome
                )
                val response = RetrofitClient.instance.register(request)
                if (response.isSuccessful) {
                    login(email, password, onSuccess)
                } else {
                    val errorBody = response.errorBody()?.string()
                    _error.value = "Signup failed: Email might already be in use"
                }
            } catch (e: Exception) {
                _error.value = "Connection failed. Please try again."
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
        RetrofitClient.setToken(token)
    }

    fun logout(message: String? = null) {
        viewModelScope.launch {
            clearSession(message)
        }
    }

    private suspend fun clearSession(message: String? = null) {
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }
        RetrofitClient.setToken(null)
        _isLoggedIn.value = false
        if (!message.isNullOrBlank()) {
            _error.value = message
        }
    }

    private fun isTokenExpired(token: String): Boolean {
        return try {
            val payload = token.split(".").getOrNull(1) ?: return true
            val paddedPayload = payload.padEnd(
                payload.length + (4 - payload.length % 4) % 4,
                '='
            )
            val decodedPayload = String(
                Base64.getUrlDecoder().decode(paddedPayload),
                Charsets.UTF_8
            )
            val expirySeconds = JSONObject(decodedPayload).optLong("exp", 0L)
            expirySeconds <= (System.currentTimeMillis() / 1000L)
        } catch (_: Exception) {
            true
        }
    }
}

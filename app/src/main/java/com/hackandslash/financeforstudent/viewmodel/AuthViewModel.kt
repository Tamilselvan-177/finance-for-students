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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class AuthViewModel(private val context: Context) : ViewModel() {

    private val TOKEN_KEY = stringPreferencesKey("jwt_token")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    val tokenFlow = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    init {
        viewModelScope.launch {
            tokenFlow.collect { token ->
                _isLoggedIn.value = !token.isNullOrEmpty()
                RetrofitClient.setToken(token)
            }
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
                        onSuccess()
                    } else {
                        _error.value = "Login failed: Token not found"
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    _error.value = "Login failed: $errorBody"
                }
            } catch (e: Exception) {
                _error.value = "Connection failed: ${e.message}"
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
                    _error.value = "Registration failed: $errorBody"
                }
            } catch (e: Exception) {
                _error.value = "Connection failed: ${e.message}"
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

    fun logout() {
        viewModelScope.launch {
            context.dataStore.edit { preferences ->
                preferences.remove(TOKEN_KEY)
            }
            RetrofitClient.setToken(null)
        }
    }
}

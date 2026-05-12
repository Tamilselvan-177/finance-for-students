package com.hackandslash.financeforstudent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hackandslash.financeforstudent.mock.MockData
import com.hackandslash.financeforstudent.model.LevelNode
import com.hackandslash.financeforstudent.model.UserState
import com.hackandslash.financeforstudent.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LevelsViewModel : ViewModel() {

    private val _levels = MutableStateFlow<List<LevelNode>>(emptyList())
    val levels: StateFlow<List<LevelNode>> = _levels

    private val _user = MutableStateFlow<UserState?>(null)
    val user: StateFlow<UserState?> = _user

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // Fetch user data for the player card
                val userResponse = RetrofitClient.instance.getHomeData()
                if (userResponse.isSuccessful) {
                    _user.value = userResponse.body()?.user
                } else {
                    _user.value = MockData.homeData.user
                }

                // Fetch levels
                val response = RetrofitClient.instance.getLevels()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (!body.isNullOrEmpty()) {
                        _levels.value = body
                    } else {
                        // Empty response — fall back to mock
                        useMockData()
                    }
                } else {
                    useMockData()
                }
            } catch (e: Exception) {
                // Network unavailable — show mock data instead of an error screen
                useMockData()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun useMockData() {
        _user.value = MockData.homeData.user
        // Flatten all levels from all mock zones into a single list
        _levels.value = MockData.levelMap.zones.flatMap { it.levels }
        _error.value = null
    }
}

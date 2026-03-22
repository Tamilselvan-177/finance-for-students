package com.hackandslash.financeforstudent.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hackandslash.financeforstudent.ui.theme.ThemePrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ThemeViewModel(app: Application) : AndroidViewModel(app) {

    private val _darkTheme = MutableStateFlow<Boolean?>(null) // null = follow system
    val darkTheme: StateFlow<Boolean?> = _darkTheme

    init {
        viewModelScope.launch {
            ThemePrefs.themeFlow(getApplication()).collect { saved ->
                _darkTheme.value = saved
            }
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            ThemePrefs.setDarkTheme(getApplication(), enabled)
        }
    }
}


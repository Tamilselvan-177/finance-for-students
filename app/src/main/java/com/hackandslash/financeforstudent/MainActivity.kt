package com.hackandslash.financeforstudent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.ui.theme.FinanceForStudentTheme
import com.hackandslash.financeforstudent.ui.navigation.AppNav
import com.hackandslash.financeforstudent.viewmodel.ThemeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeVm: ThemeViewModel = viewModel()
            val darkPref by themeVm.darkTheme.collectAsState()
            FinanceForStudentTheme(darkTheme = darkPref ?: androidx.compose.foundation.isSystemInDarkTheme()) {
                AppNav(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
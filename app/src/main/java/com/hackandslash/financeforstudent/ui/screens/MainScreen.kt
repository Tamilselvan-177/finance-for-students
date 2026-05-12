package com.hackandslash.financeforstudent.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hackandslash.financeforstudent.ui.components.BottomNavBar
import com.hackandslash.financeforstudent.ui.navigation.MainTabs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onOpenLevel: (Int) -> Unit,
    onShowZoneUnlock: () -> Unit,
    onOpenTransactionHistory: () -> Unit,
    onLogout: () -> Unit,
    home: @Composable () -> Unit,
    track: @Composable () -> Unit,
    levels: @Composable ((Int) -> Unit) -> Unit,
    coach: @Composable () -> Unit,
    leaderboard: @Composable () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(MainTabs.Home) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(text = tabTitle(selectedTab))
                },
                actions = {
                    TextButton(onClick = onOpenTransactionHistory) {
                        Text("🧾")
                    }
                    TextButton(onClick = onLogout) {
                        Text("Logout")
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                MainTabs.Home -> home()
                MainTabs.Track -> track()
                MainTabs.Levels -> levels(onOpenLevel)
                MainTabs.Coach -> coach()
                MainTabs.Leaderboard -> leaderboard()
                else -> home()
            }
        }
    }
}

private fun tabTitle(selectedTab: String): String {
    return when (selectedTab) {
        MainTabs.Track -> "Track"
        MainTabs.Levels -> "Levels"
        MainTabs.Coach -> "Coach"
        MainTabs.Leaderboard -> "Leaderboard"
        else -> "Home"
    }
}


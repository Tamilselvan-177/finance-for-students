package com.hackandslash.financeforstudent.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hackandslash.financeforstudent.ui.components.BottomNavBar
import com.hackandslash.financeforstudent.ui.navigation.MainTabs

@Composable
fun MainScreen(
    onOpenLevel: (Int) -> Unit,
    onShowZoneUnlock: () -> Unit,
    home: @Composable () -> Unit,
    track: @Composable () -> Unit,
    levels: @Composable ((Int) -> Unit) -> Unit,
    coach: @Composable () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(MainTabs.Home) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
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
                else -> home()
            }
        }
    }
}


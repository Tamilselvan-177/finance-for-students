package com.hackandslash.financeforstudent.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun LevelDetailScreen(
    levelNumber: Int,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "Level detail $levelNumber (mock)",
            color = MaterialTheme.financeColors.ink
        )
    }
}


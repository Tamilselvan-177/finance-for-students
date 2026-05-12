package com.hackandslash.financeforstudent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.navigationBarsPadding
import com.hackandslash.financeforstudent.ui.navigation.MainTabs
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun BottomNavBar(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.bg2)
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(
            label = "Home",
            icon = "🏠",
            selected = selected == MainTabs.Home,
            onClick = { onSelect(MainTabs.Home) }
        )
        BottomNavItem(
            label = "Track",
            icon = "➕",
            selected = selected == MainTabs.Track,
            onClick = { onSelect(MainTabs.Track) }
        )
        BottomNavItem(
            label = "Levels",
            icon = "⚔️",
            selected = selected == MainTabs.Levels,
            onClick = { onSelect(MainTabs.Levels) }
        )
        BottomNavItem(
            label = "Coach",
            icon = "🤖",
            selected = selected == MainTabs.Coach,
            onClick = { onSelect(MainTabs.Coach) }
        )
        BottomNavItem(
            label = "Rank",
            icon = "🏆",
            selected = selected == MainTabs.Leaderboard,
            onClick = { onSelect(MainTabs.Leaderboard) }
        )
    }
}

@Composable
private fun RowScope.BottomNavItem(
    label: String,
    icon: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    val bg = if (selected) c.plum4 else c.bg2
    val fg = if (selected) c.plum else c.ink3

    TextButton(
        onClick = onClick,
        modifier = modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
        contentPadding = PaddingValues(horizontal = 1.dp, vertical = 6.dp)
    ) {
        Text(
            text = "$icon\n$label",
            color = fg,
            fontSize = 8.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

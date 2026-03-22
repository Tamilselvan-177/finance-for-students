package com.hackandslash.financeforstudent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hackandslash.financeforstudent.model.StatCard
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun StatCard(
    data: StatCard,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    val accent = zoneAccent(data.accentZone)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(accent)
        )
        Column(modifier = Modifier.padding(13.dp)) {
            Text(
                text = data.icon,
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = data.value,
                color = accent,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = data.label,
                color = c.ink3,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun zoneAccent(zone: String) = when (zone.lowercase()) {
    "rose" -> MaterialTheme.financeColors.rose
    "gold" -> MaterialTheme.financeColors.gold
    "teal" -> MaterialTheme.financeColors.teal
    "plum" -> MaterialTheme.financeColors.plum
    else -> MaterialTheme.financeColors.plum
}


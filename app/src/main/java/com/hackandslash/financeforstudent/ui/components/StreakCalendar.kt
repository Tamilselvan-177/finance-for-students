package com.hackandslash.financeforstudent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hackandslash.financeforstudent.model.StreakDay
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun StreakCalendar(
    days: List<StreakDay>,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEach { day ->
            val bg = when (day.status) {
                "done" -> c.plum.copy(alpha = 0.16f)
                "today" -> c.plum
                else -> c.bg3
            }
            val border = when (day.status) {
                "done" -> c.plum
                "today" -> c.plum2
                else -> c.border
            }
            val fg = when (day.status) {
                "done" -> c.plum2
                "today" -> MaterialTheme.colorScheme.onPrimary
                "missed" -> c.ink3.copy(alpha = 0.7f)
                else -> c.ink3.copy(alpha = 0.45f)
            }
            val icon = when (day.status) {
                "done" -> "🔥"
                "today" -> "⚡"
                "missed" -> "•"
                else -> "•"
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(10.dp))
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(text = icon, fontSize = 15.sp)
                Text(
                    text = day.dayLabel,
                    color = fg,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

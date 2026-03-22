package com.hackandslash.financeforstudent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEach { day ->
            val (bg, border, fg, icon) = when (day.status) {
                "done" -> Quad(
                    c.plum.copy(alpha = 0.18f),
                    c.plum,
                    c.plum2,
                    "🔥"
                )
                "today" -> Quad(
                    c.plum,
                    c.plum2,
                    MaterialTheme.colorScheme.onPrimary,
                    "⚡"
                )
                "missed" -> Quad(
                    c.bg3,
                    c.border,
                    c.ink3.copy(alpha = 0.6f),
                    "·"
                )
                else -> Quad(
                    c.bg3,
                    c.border,
                    c.ink3.copy(alpha = 0.35f),
                    "·"
                )
            }

            Column(
                modifier = Modifier
                    .size(width = 36.dp, height = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg as Color)
                    .border(1.dp, border as Color, RoundedCornerShape(10.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = icon as String, fontSize = 14.sp)
                Text(
                    text = day.dayLabel,
                    color = fg as Color,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private data class Quad<T>(val a: T, val b: T, val c: T, val d: T)

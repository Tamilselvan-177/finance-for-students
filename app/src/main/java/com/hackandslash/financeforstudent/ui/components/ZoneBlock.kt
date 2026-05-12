package com.hackandslash.financeforstudent.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hackandslash.financeforstudent.model.ZoneData
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun ZoneBlock(
    zone: ZoneData,
    opacity: Float,
    onLevelClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    val accent = when (zone.theme) {
        "rose" -> c.rose
        "gold" -> c.gold
        "teal" -> c.teal
        "plum" -> c.plum
        else -> c.plum
    }
    val tint = accent.copy(alpha = 0.08f)
    val border = accent.copy(alpha = 0.25f)
    val locked = zone.status == "locked"

    Column(
        modifier = modifier
            .alpha(opacity)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(tint)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Zone ${zone.zoneNumber} — ${zone.title}",
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = when (zone.status) {
                    "active" -> "Active"
                    "complete" -> "Complete"
                    else -> "🔒 Locked"
                },
                color = c.ink3,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        val columns = 5
        val cellGap = 5.dp
        Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
            zone.levels.chunked(columns).forEach { rowLevels ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(cellGap)
                ) {
                    rowLevels.forEach { node ->
                        LevelNode(
                            node = node,
                            locked = locked,
                            onClick = onLevelClick,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    repeat(columns - rowLevels.size) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        )
                    }
                }
            }
        }
    }
}


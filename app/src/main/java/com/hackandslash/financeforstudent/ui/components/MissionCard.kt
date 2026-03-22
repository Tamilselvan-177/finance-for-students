package com.hackandslash.financeforstudent.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hackandslash.financeforstudent.model.Mission
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun MissionCard(
    mission: Mission,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    val accent = zoneAccent(mission.accentZone)
    val p by animateFloatAsState(
        targetValue = (mission.progressPercent / 100f).coerceIn(0f, 1f),
        label = "mission_progress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = mission.icon,
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(10.dp),
                fontSize = 18.sp
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mission.title,
                        color = c.ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "+${mission.xpReward} XP",
                        color = c.gold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.gold.copy(alpha = 0.12f))
                            .border(1.dp, c.gold.copy(alpha = 0.24f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (mission.completed) "Done ✓" else "${mission.progressPercent}% complete",
                    color = if (mission.completed) c.teal else c.ink2,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(7.dp))
                BoxProgress(
                    progress = p,
                    accent = accent
                )
            }
        }
    }
}

@Composable
private fun BoxProgress(progress: Float, accent: androidx.compose.ui.graphics.Color) {
    val c = MaterialTheme.financeColors
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(c.bg3)
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(accent)
        )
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


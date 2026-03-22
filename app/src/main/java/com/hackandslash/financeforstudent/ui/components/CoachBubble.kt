package com.hackandslash.financeforstudent.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun CoachBubble(
    message: String,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    val infinite = rememberInfiniteTransition(label = "coach_pulse")
    val alphaValue by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "coach_alpha"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(c.bg2)
            .border(1.dp, c.border2, RoundedCornerShape(16.dp))
            .padding(13.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(c.plum.copy(alpha = 0.22f))
                .border(2.dp, c.plum, CircleShape)
                .alpha(alphaValue),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🤖", fontSize = 18.sp)
        }

        Column {
            Text(
                text = "Coach says",
                color = c.plum2,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = message,
                color = c.ink,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

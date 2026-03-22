package com.hackandslash.financeforstudent.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun XPBar(
    progress: Float,
    accent: Color,
    accent2: Color,
    height: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    val pct = progress.coerceIn(0f, 1f)

    val infinite = rememberInfiniteTransition(label = "xp_shimmer")
    val shift by infinite.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "xp_shift"
    )

    val brush = Brush.linearGradient(
        colors = listOf(accent, accent2, accent),
        start = Offset(shift * 200f, 0f),
        end = Offset(shift * 200f + 400f, 0f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .background(c.bg4)
            .border(width = 1.dp, color = c.border, shape = RoundedCornerShape(8.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(pct)
                .height(height)
                .clip(RoundedCornerShape(8.dp))
                .background(brush)
        )
    }
}


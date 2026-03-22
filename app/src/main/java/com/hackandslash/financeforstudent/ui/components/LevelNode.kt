package com.hackandslash.financeforstudent.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.hackandslash.financeforstudent.model.LevelNode
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun LevelNode(
    node: LevelNode,
    locked: Boolean,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors

    val infinite = rememberInfiniteTransition(label = "level_pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(animation = tween(1500), repeatMode = RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    val isCurrent = node.status == "current" && !locked
    val isComplete = node.status == "complete" && !locked
    val isLocked = locked || node.status == "locked"

    val bg = when {
        isLocked -> c.bg3
        isCurrent -> c.plum
        isComplete -> c.plum.copy(alpha = 0.18f)
        else -> c.bg3
    }
    val border = when {
        isLocked -> c.border
        isCurrent -> c.plum2
        isComplete -> c.plum
        else -> c.border2
    }
    val fg = when {
        isCurrent -> MaterialTheme.colorScheme.onPrimary
        isLocked -> c.ink3
        else -> c.plum2
    }
    val icon = when {
        isLocked -> "🔒"
        isCurrent -> "★"
        isComplete -> "✓"
        else -> "·"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .alpha(if (isCurrent) pulseAlpha else if (isLocked) 0.4f else 1f)
            .clickable(enabled = !isLocked) { onClick(node.levelNumber) },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = icon, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(
            text = node.levelNumber.toString(),
            color = fg.copy(alpha = 0.8f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


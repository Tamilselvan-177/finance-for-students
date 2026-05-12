package com.hackandslash.financeforstudent.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hackandslash.financeforstudent.model.Badge
import com.hackandslash.financeforstudent.ui.theme.financeColors

@Composable
fun BadgeShelf(
    badges: List<Badge>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(badges, key = { it.id }) { badge ->
            BadgeCard(badge = badge)
        }
    }
}

@Composable
private fun BadgeCard(
    badge: Badge,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    val infinite = rememberInfiniteTransition(label = "badge_glow")
    val glow by infinite.animateFloat(
        initialValue = 2f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val earned = badge.earned
    val bg = if (earned) c.gold4 else c.bg2
    val border = if (earned) c.gold3 else c.border
    val alpha = if (earned) 1f else 0.4f
    val elev = if (earned) glow.dp else 0.dp

    Column(
        modifier = modifier
            .size(width = 96.dp, height = 108.dp)
            .alpha(alpha)
            .shadow(elevation = elev, shape = RoundedCornerShape(14.dp), ambientColor = c.gold, spotColor = c.gold)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .padding(horizontal = 7.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = badge.icon, fontSize = 22.sp)
        Text(
            text = badge.name,
            color = c.ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            textAlign = TextAlign.Center
        )
        Text(
            text = badge.subtitle,
            color = c.ink3,
            fontSize = 9.sp,
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}


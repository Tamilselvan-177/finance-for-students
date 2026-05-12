package com.hackandslash.financeforstudent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
//import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.model.LeaderboardEntry
import com.hackandslash.financeforstudent.ui.components.ScreenContainer
import com.hackandslash.financeforstudent.ui.theme.financeColors
import com.hackandslash.financeforstudent.viewmodel.HomeViewModel

@Composable
fun LeaderboardScreen(vm: HomeViewModel = viewModel()) {
    val c = MaterialTheme.financeColors
    val data by vm.homeData.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()
    val showInitialLoading = isLoading && data == null

    LaunchedEffect(Unit) {
        vm.loadHomeData()
    }

    ScreenContainer(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp)) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                showInitialLoading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = c.gold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Loading leaderboard...", color = c.ink2, fontSize = 14.sp)
                    }
                }

                error != null && data == null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🏆", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = error ?: "Could not load leaderboard",
                            color = c.rose,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { vm.loadHomeData() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.plum)
                        ) {
                            Text("Retry", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }

                else -> {
                    data?.let { homeData ->
                        LeaderboardContent(
                            entries = homeData.leaderboard.sortedBy { it.rank },
                            isRefreshing = isLoading,
                            onRefresh = { vm.loadHomeData() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardContent(
    entries: List<LeaderboardEntry>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    val c = MaterialTheme.financeColors
    val topThree = entries.take(3)
    val currentUser = entries.firstOrNull { it.isCurrentUser }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LeaderboardHeroCard(
                currentUser = currentUser,
                isRefreshing = isRefreshing,
                onRefresh = onRefresh
            )
        }

        item {
            Text(
                text = "Top XP Champions".uppercase(),
                color = c.ink3,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            PodiumSection(entries = topThree)
        }

        currentUser?.let { me ->
            item {
                Text(
                    text = "Your Position".uppercase(),
                    color = c.ink3,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                CurrentUserSpotlight(entry = me)
            }
        }

        item {
            Text(
                text = "Full Ranking".uppercase(),
                color = c.ink3,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
        }

        items(entries.size) { index ->
            LeaderboardListRow(entry = entries[index])
        }
    }
}

@Composable
private fun LeaderboardHeroCard(
    currentUser: LeaderboardEntry?,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    val c = MaterialTheme.financeColors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(c.plum, c.plum2, c.teal2)
                )
            )
            .border(1.dp, c.plum3, RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "XP Arena",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Climb the rank by earning XP from levels, streaks, and tracking.",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
            Text(
                text = "🏆",
                fontSize = 34.sp,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (currentUser != null) "Your rank: #${currentUser.rank}" else "Your rank: --",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (currentUser != null) "${currentUser.xp} XP total" else "No XP yet",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                    fontSize = 12.sp
                )
            }
            TextButton(onClick = onRefresh, enabled = !isRefreshing) {
                Text(
                    text = if (isRefreshing) "Refreshing..." else "Refresh",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PodiumSection(entries: List<LeaderboardEntry>) {
    val c = MaterialTheme.financeColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(22.dp))
            .padding(horizontal = 12.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        PodiumColumn(
            entry = entries.firstOrNull { it.rank == 2 } ?: entries.getOrNull(1),
            medal = "🥈",
            accentBrush = Brush.verticalGradient(listOf(c.teal3, c.teal)),
            pillarHeight = 110.dp,
            modifier = Modifier.weight(1f)
        )
        PodiumColumn(
            entry = entries.firstOrNull { it.rank == 1 } ?: entries.firstOrNull(),
            medal = "🥇",
            accentBrush = Brush.verticalGradient(listOf(c.gold3, c.gold)),
            pillarHeight = 150.dp,
            modifier = Modifier.weight(1f)
        )
        PodiumColumn(
            entry = entries.firstOrNull { it.rank == 3 } ?: entries.getOrNull(2),
            medal = "🥉",
            accentBrush = Brush.verticalGradient(listOf(c.plum3, c.plum)),
            pillarHeight = 95.dp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PodiumColumn(
    entry: LeaderboardEntry?,
    medal: String,
    accentBrush: Brush,
    pillarHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(c.bg3)
                .border(1.dp, c.border, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = medal, fontSize = 24.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = entry?.name ?: "--",
            color = c.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.widthIn(max = 88.dp)
        )
        Text(
            text = if (entry != null) "${entry.xp} XP" else "--",
            color = c.ink3,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pillarHeight)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(accentBrush),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = if (entry != null) "#${entry.rank}" else "--",
                color = c.bg2,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun CurrentUserSpotlight(entry: LeaderboardEntry) {
    val c = MaterialTheme.financeColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(c.plum.copy(alpha = 0.18f), c.gold.copy(alpha = 0.10f))
                )
            )
            .border(1.dp, c.plum, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.plum),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${entry.rank}",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column {
                Text(
                    text = "${entry.name} (You)",
                    color = c.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Keep earning XP to move higher.",
                    color = c.ink2,
                    fontSize = 11.sp
                )
            }
        }
        Text(
            text = "${entry.xp} XP",
            color = c.gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun LeaderboardListRow(entry: LeaderboardEntry) {
    val c = MaterialTheme.financeColors
    val bg = if (entry.isCurrentUser) c.plum.copy(alpha = 0.10f) else c.bg2
    val border = if (entry.isCurrentUser) c.plum else c.border
    val accent = when (entry.rank) {
        1 -> c.gold
        2 -> c.teal
        3 -> c.plum
        else -> c.ink3
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#${entry.rank}",
                color = accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.width(44.dp)
            )
            Column {
                Text(
                    text = if (entry.isCurrentUser) "${entry.name} (You)" else entry.name,
                    color = c.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (entry.rank <= 3) "Top player" else "XP contender",
                    color = c.ink3,
                    fontSize = 11.sp
                )
            }
        }
        Text(
            text = "${entry.xp} XP",
            color = c.plum2,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

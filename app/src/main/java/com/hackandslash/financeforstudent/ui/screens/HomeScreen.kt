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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.ui.components.AvatarCard
import com.hackandslash.financeforstudent.ui.components.BadgeShelf
import com.hackandslash.financeforstudent.ui.components.CoachBubble
import com.hackandslash.financeforstudent.ui.components.MissionCard
import com.hackandslash.financeforstudent.ui.components.QuestBar
import com.hackandslash.financeforstudent.ui.components.ScreenContainer
import com.hackandslash.financeforstudent.ui.components.StatCard
import com.hackandslash.financeforstudent.ui.components.StreakCalendar
import com.hackandslash.financeforstudent.ui.components.XPBar
import com.hackandslash.financeforstudent.ui.theme.financeColors
import com.hackandslash.financeforstudent.viewmodel.HomeViewModel
import com.hackandslash.financeforstudent.viewmodel.ThemeViewModel

@Composable
fun HomeScreen(vm: HomeViewModel = viewModel()) {
    val c = MaterialTheme.financeColors
    val data by vm.homeData.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    val themeVm: ThemeViewModel = viewModel()
    val darkPref by themeVm.darkTheme.collectAsState()
    val showInitialLoading = isLoading && data == null

    ScreenContainer(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp)) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (showInitialLoading) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = c.plum)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Loading data...", color = c.ink2, fontSize = 14.sp)
                }
            } else if (error != null && data == null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "⚠️", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = error ?: "Unknown Error",
                        color = c.rose,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { vm.loadHomeData() },
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = c.plum)
                    ) {
                        Text("Retry", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            } else {
                data?.let { d ->
                    HomeContent(
                        d = d,
                        themeVm = themeVm,
                        darkPref = darkPref,
                        isRefreshing = isLoading,
                        onReload = { vm.loadHomeData() }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeContent(
    d: com.hackandslash.financeforstudent.model.HomeData,
    themeVm: ThemeViewModel,
    darkPref: Boolean?,
    isRefreshing: Boolean,
    onReload: () -> Unit
) {
    val c = MaterialTheme.financeColors
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        val u = d.user
        item {
            AvatarCard(
                user = u,
                zoneChipText = zoneChipLabel(u.zone)
            )

            Column {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onReload,
                        enabled = !isRefreshing
                    ) {
                        Text(
                            text = if (isRefreshing) "Reloading..." else "Reload",
                            color = c.plum,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                ThemeToggleRow(
                    isDark = (darkPref ?: false),
                    onLight = { themeVm.setDarkTheme(false) },
                    onDark = { themeVm.setDarkTheme(true) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${u.xp} / ${u.xpToNext} XP",
                        color = c.ink3,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "+${u.xpToNext - u.xp} to next level",
                        color = c.gold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                XPBar(
                    progress = u.xp.toFloat() / u.xpToNext.toFloat(),
                    accent = c.plum,
                    accent2 = c.plum2,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                StreakCalendar(days = d.streakDays)
                Text(
                    text = "🔥 ${u.streak}-DAY STREAK — KEEP GOING!",
                    modifier = Modifier.padding(top = 8.dp),
                    color = c.plum2,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            CoachBubble(message = d.coachMessage)
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(data = d.stats[0], modifier = Modifier.weight(1f))
                    StatCard(data = d.stats[1], modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(data = d.stats[2], modifier = Modifier.weight(1f))
                    StatCard(data = d.stats[3], modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            QuestBar(quest = d.zoneQuest)
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Daily missions".uppercase(),
                color = c.ink3,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(d.missions.size) { idx ->
            MissionCard(mission = d.missions[idx])
            Spacer(modifier = Modifier.height(10.dp))
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Available badges".uppercase(),
                color = c.ink3,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Locked badges stay dim until you earn them.",
                color = c.ink3,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            BadgeShelf(badges = d.badges)
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ThemeToggleRow(
    isDark: Boolean,
    onLight: () -> Unit,
    onDark: () -> Unit
) {
    val c = MaterialTheme.financeColors
    Row(
        modifier = Modifier
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.TextButton(
            onClick = onLight,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (!isDark) c.plum4 else c.bg3)
        ) {
            Text(
                text = "Light",
                color = if (!isDark) c.plum else c.ink2,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        androidx.compose.material3.TextButton(
            onClick = onDark,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDark) c.plum4 else c.bg3)
        ) {
            Text(
                text = "Dark",
                color = if (isDark) c.plum else c.ink2,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

private fun zoneChipLabel(zone: Int): String {
    val title = when (zone.coerceIn(1, 4)) {
        1 -> "Money Awareness"
        2 -> "Career Launchpad"
        3 -> "Investing Basics"
        else -> "Financial Freedom"
    }
    return "⚔️ Zone $zone — $title"
}

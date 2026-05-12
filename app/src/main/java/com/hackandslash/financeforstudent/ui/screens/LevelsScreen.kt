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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.model.LevelNode
import com.hackandslash.financeforstudent.model.UserState
import com.hackandslash.financeforstudent.model.ZoneData
import com.hackandslash.financeforstudent.ui.components.ScreenContainer
import com.hackandslash.financeforstudent.ui.components.XPBar
import com.hackandslash.financeforstudent.ui.components.ZoneBlock
import com.hackandslash.financeforstudent.ui.theme.financeColors
import com.hackandslash.financeforstudent.viewmodel.LevelsViewModel

@Composable
fun LevelsScreen(
    onOpenLevel: (Int) -> Unit,
    vm: LevelsViewModel = viewModel()
) {
    val c = MaterialTheme.financeColors
    val levels by vm.levels.collectAsState()
    val user by vm.user.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    ScreenContainer(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp)) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = c.plum
                    )
                }

                // Only show error if we also have no data to display
                error != null && levels.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "⚠️", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = error!!, color = c.rose, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(16.dp))
                        androidx.compose.material3.Button(
                            onClick = { vm.load() },
                            shape = RoundedCornerShape(12.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = c.plum
                            )
                        ) {
                            Text("Retry", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }

                else -> {
                    val zones = createZonesFromLevels(levels, user?.zone ?: 1)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Player card
                        user?.let { u ->
                            item(key = "player_card") {
                                PlayerCard(u)
                            }
                        }

                        // Each zone as its own lazy item for proper layout
                        items(zones, key = { "zone_${it.zoneNumber}" }) { zone ->
                            val opacity = when (zone.zoneNumber) {
                                1    -> 1f
                                2    -> if ((user?.zone ?: 1) >= 2) 1f else 0.72f
                                3    -> if ((user?.zone ?: 1) >= 3) 1f else 0.5f
                                else -> if ((user?.zone ?: 1) >= 4) 1f else 0.3f
                            }
                            ZoneBlock(
                                zone = zone,
                                opacity = opacity,
                                onLevelClick = onOpenLevel
                            )
                        }

                        // Bottom breathing room
                        item { Spacer(modifier = Modifier.height(8.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerCard(u: UserState) {
    val c = MaterialTheme.financeColors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(c.bg2)
            .border(1.dp, c.border2, RoundedCornerShape(20.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "🧑", fontSize = 40.sp)
        Text(
            text = "${u.name} · Level ${u.level}",
            color = c.ink,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MiniStat(value = u.xp.toString(), label = "XP", accent = c.plum2)
            MiniStat(value = u.streak.toString(), label = "Streak", accent = c.gold)
            MiniStat(value = "₹${u.monthlySaved}", label = "Saved", accent = c.teal)
            MiniStat(value = "${u.hp}%", label = "HP", accent = c.rose)
        }
        XPBar(
            progress = u.xp.toFloat() / u.xpToNext.toFloat(),
            accent = c.plum,
            accent2 = c.plum2,
            height = 12.dp,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
private fun MiniStat(value: String, label: String, accent: androidx.compose.ui.graphics.Color) {
    val c = MaterialTheme.financeColors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = c.ink3, fontSize = 10.sp)
    }
}

private fun createZonesFromLevels(levels: List<LevelNode>, currentZone: Int): List<ZoneData> {
    val zoneTitles = listOf("Money Awareness", "Career Launchpad", "Investing Basics", "Financial Freedom")
    val zoneThemes = listOf("rose", "gold", "teal", "plum")

    return (1..4).map { z ->
        ZoneData(
            zoneNumber = z,
            title = zoneTitles[z - 1],
            theme = zoneThemes[z - 1],
            status = when {
                z < currentZone  -> "complete"
                z == currentZone -> "active"
                else             -> "locked"
            },
            levels = levels.filter { it.levelNumber in ((z - 1) * 25 + 1)..(z * 25) }
        )
    }
}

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.model.CoachMessage
import com.hackandslash.financeforstudent.ui.components.ScreenContainer
import com.hackandslash.financeforstudent.ui.theme.financeColors
import com.hackandslash.financeforstudent.viewmodel.CoachViewModel

@Composable
fun CoachScreen(vm: CoachViewModel = viewModel()) {
    val c = MaterialTheme.financeColors
    val coachData by vm.coachData.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val isSending by vm.isSending.collectAsState()
    val error by vm.error.collectAsState()
    var input by remember { mutableStateOf("") }

    ScreenContainer(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp)) {
        when {
            isLoading && coachData == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = c.plum)
                }
            }

            coachData != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    CoachHeader(
                        focusArea = coachData!!.focusArea,
                        zone = coachData!!.zone,
                        onReload = { vm.loadCoachData() }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    QuickChipRow(
                        chips = coachData!!.quickChips,
                        onChipClick = { chip ->
                            input = chip
                            vm.sendMessage(chip)
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(coachData!!.chatHistory, key = { it.id }) { message ->
                            CoachChatBubble(message = message)
                        }
                    }
                    if (!error.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = error!!,
                            color = c.rose,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Ask your coach anything") },
                            maxLines = 4
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val message = input.trim()
                                if (message.isNotEmpty()) {
                                    vm.sendMessage(message)
                                    input = ""
                                }
                            },
                            enabled = !isSending,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.plum)
                        ) {
                            Text(if (isSending) "..." else "Send")
                        }
                    }
                }
            }

            else -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Coach is unavailable", color = c.rose, fontWeight = FontWeight.Bold)
                        if (!error.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = error!!, color = c.ink2, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { vm.loadCoachData() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.plum)
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachHeader(
    focusArea: String,
    zone: Int,
    onReload: () -> Unit
) {
    val c = MaterialTheme.financeColors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("AI Coach", color = c.ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Zone $zone", color = c.plum, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            androidx.compose.material3.TextButton(onClick = onReload) {
                Text("Reload", color = c.plum, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(focusArea, color = c.ink2, fontSize = 13.sp)
    }
}

@Composable
private fun QuickChipRow(
    chips: List<String>,
    onChipClick: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(chips) { chip ->
            androidx.compose.material3.TextButton(
                onClick = { onChipClick(chip) },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.financeColors.bg2)
                    .border(1.dp, MaterialTheme.financeColors.border, RoundedCornerShape(12.dp))
            ) {
                Text(chip, fontSize = 11.sp, color = MaterialTheme.financeColors.ink2)
            }
        }
    }
}

@Composable
private fun CoachChatBubble(message: CoachMessage) {
    val c = MaterialTheme.financeColors
    val isAi = message.role == "ai"
    val bubbleColor = if (isAi) c.bg2 else c.plum.copy(alpha = 0.14f)
    val borderColor = if (isAi) c.border else c.plum.copy(alpha = 0.35f)
    val alignment = if (isAi) Alignment.CenterStart else Alignment.CenterEnd

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .clip(RoundedCornerShape(16.dp))
                .background(bubbleColor)
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Text(
                text = if (isAi) "Coach" else "You",
                color = if (isAi) c.plum else c.teal,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = message.text, color = c.ink, fontSize = 13.sp, lineHeight = 19.sp)
            if (message.xpEarned > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text("+${message.xpEarned} XP", color = c.gold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


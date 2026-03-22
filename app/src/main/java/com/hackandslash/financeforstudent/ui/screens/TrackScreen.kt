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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.ui.components.SMSConfirmCard
import com.hackandslash.financeforstudent.ui.components.ScreenContainer
import com.hackandslash.financeforstudent.ui.theme.financeColors
import com.hackandslash.financeforstudent.viewmodel.TrackParseState
import com.hackandslash.financeforstudent.viewmodel.TrackViewModel

@Composable
fun TrackScreen(vm: TrackViewModel = viewModel()) {
    val c = MaterialTheme.financeColors
    val user by vm.user.collectAsState()
    val pending by vm.pending.collectAsState()
    val parseState by vm.parseState.collectAsState()

    var voiceInput by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val categories = listOf("🍜 Food", "🚌 Transport", "🛍️ Shopping", "📚 Study", "🎮 Fun", "💊 Health")
    var selectedCat by remember { mutableStateOf(categories.first()) }

    ScreenContainer(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "XP: ${user.xp} / ${user.xpToNext}",
                    color = c.ink3,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                // AI parse panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(c.bg2)
                        .border(1.dp, c.border2, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(c.plum.copy(alpha = 0.16f))
                            .border(2.dp, c.plum, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🎙️", fontSize = 26.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tell the AI your expenses",
                        color = c.ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "\"spent 150 on lunch, 80 on auto, got 500 from friend\"",
                        color = c.ink2,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Button(
                        onClick = { vm.parseVoiceOrText(voiceInput.ifBlank { "spent 150 on lunch and 80 on auto" }) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = c.plum),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "🎙️ Speak or type",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedTextField(
                        value = voiceInput,
                        onValueChange = { voiceInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        placeholder = { Text("Or type here…", color = c.ink3) },
                        singleLine = true
                    )

                    val parseText = when (val s = parseState) {
                        TrackParseState.Idle -> ""
                        TrackParseState.Parsing -> "🤖 Parsing…"
                        is TrackParseState.Parsed -> s.resultText
                    }
                    Text(
                        text = parseText,
                        color = c.teal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 7.dp)
                            .height(18.dp)
                    )
                }
            }

            item {
                // Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Spacer(modifier = Modifier.weight(1f).height(1.dp).background(c.border))
                    Text(text = "or add manually", color = c.ink3, fontSize = 11.sp)
                    Spacer(modifier = Modifier.weight(1f).height(1.dp).background(c.border))
                }
            }

            item {
                // Manual entry
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.bg2)
                        .border(1.dp, c.border, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Amount (₹)", color = c.ink3) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Text(
                        text = "Category".uppercase(),
                        color = c.ink3,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            CategoryPill(
                                text = cat,
                                selected = selectedCat == cat,
                                onClick = { selectedCat = cat }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Note (optional)", color = c.ink3) },
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { 
                                val amt = amount.toIntOrNull() ?: 0
                                vm.addManual(amt, selectedCat, "debit", note)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = c.rose),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("⬇️ Debit", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { 
                                val amt = amount.toIntOrNull() ?: 0
                                vm.addManual(amt, selectedCat, "credit", note)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = c.teal),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("⬆️ Credit", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "🔔 Auto-detected from SMS".uppercase(),
                    color = c.ink3,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
            }

            items(pending, key = { it.id }) { tx ->
                SMSConfirmCard(
                    tx = tx,
                    visible = true,
                    onConfirm = { vm.confirmSMSTransaction(tx) }
                )
            }
        }
    }
}

@Composable
private fun CategoryPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = MaterialTheme.financeColors
    val bg = if (selected) c.plum.copy(alpha = 0.25f) else c.bg3
    val border = if (selected) c.plum else c.border
    val fg = if (selected) c.plum2 else c.ink2

    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp)),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

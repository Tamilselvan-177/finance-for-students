package com.hackandslash.financeforstudent.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.speech.RecognizerIntent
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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.ui.components.SMSConfirmCard
import com.hackandslash.financeforstudent.ui.components.ScreenContainer
import com.hackandslash.financeforstudent.ui.theme.financeColors
import com.hackandslash.financeforstudent.model.ParsedTransaction
import com.hackandslash.financeforstudent.model.TransactionHistoryItem
import com.hackandslash.financeforstudent.viewmodel.TrackParseState
import com.hackandslash.financeforstudent.viewmodel.TrackViewModel
import java.util.Locale

@Composable
fun TrackScreen(vm: TrackViewModel = viewModel()) {
    val c = MaterialTheme.financeColors
    val context = LocalContext.current
    val user by vm.user.collectAsState()
    val pending by vm.pending.collectAsState()
    val parseState by vm.parseState.collectAsState()
    val parsedTransactions by vm.parsedTransactions.collectAsState()
    val history by vm.history.collectAsState()
    val isSubmitting by vm.isSubmitting.collectAsState()
    val feedback by vm.feedback.collectAsState()

    var voiceInput by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val categories = listOf("🍜 Food", "🚌 Transport", "🛍️ Shopping", "📚 Study", "🎮 Fun", "💊 Health", "💵 Income")
    var selectedCat by remember { mutableStateOf(categories.first()) }
    var selectedType by remember { mutableStateOf("debit") }
    val sampleVoiceMessages = listOf(
        "spent 150 on lunch and 80 on auto",
        "paid 349 for books and got 500 from friend",
        "spent 220 on groceries"
    )
    val sampleSmsMessages = listOf(
        "HDFC Bank: Your a/c XXXX1234 is debited by Rs.245.00 at SWIGGY on 12-05-26.",
        "SBI Alert: Rs 500 credited to your account from Rahul via UPI Ref 245781.",
        "ICICI Bank Ac XX91 debited for INR 120 at UBER on 12 May. Avl bal INR 5,540."
    )

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (spokenText.isNotBlank()) {
                voiceInput = spokenText
                vm.parseVoiceOrText(spokenText)
            } else {
                vm.clearFeedback()
            }
        }
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val latestSms = readLatestFinanceSms(context)
            if (latestSms != null) {
                voiceInput = latestSms
                vm.detectSms(latestSms)
            } else {
                vm.clearFeedback()
                vm.detectSms("")
            }
        } else {
            vm.clearFeedback()
        }
    }

    LaunchedEffect(feedback) {
        if (feedback?.contains("successfully", ignoreCase = true) == true) {
            amount = ""
            note = ""
            selectedCat = categories.first()
            selectedType = "debit"
        }
    }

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
                        text = "Tell the AI your income or expenses",
                        color = c.ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "\"spent 150 on lunch, 80 on auto, received 500 from friend\"",
                        color = c.ink2,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your income or expense")
                                    }
                                    speechLauncher.launch(intent)
                                } catch (_: ActivityNotFoundException) {
                                    vm.detectSms("")
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = c.plum),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Speak",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = {
                                vm.parseVoiceOrText(
                                    voiceInput.ifBlank { "spent 150 on lunch and 80 on auto" }
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = c.teal),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Detect",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = {
                                smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = c.gold),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "SMS",
                                color = c.ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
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

                    if (parsedTransactions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Detected transactions",
                            color = c.ink3,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            parsedTransactions.take(3).forEach { tx ->
                                ParsedTransactionCard(
                                    tx = tx,
                                    onUse = {
                                        amount = tx.amount.toString()
                                        selectedCat = categoryChipFor(tx.category, categories)
                                        note = tx.note
                                        selectedType = tx.type.lowercase()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                SampleMessageSection(
                    title = "Try voice samples",
                    samples = sampleVoiceMessages,
                    onPick = { sample ->
                        voiceInput = sample
                        vm.parseVoiceOrText(sample)
                    }
                )
            }

            item {
                SampleMessageSection(
                    title = "Try SMS samples",
                    samples = sampleSmsMessages,
                    onPick = { sample ->
                        voiceInput = sample
                        vm.detectSms(sample)
                    }
                )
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

                    Text(
                        text = "Type".uppercase(),
                        color = c.ink3,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TypePill(
                            text = "⬇️ Debit",
                            selected = selectedType == "debit",
                            accent = c.rose,
                            onClick = { selectedType = "debit" },
                            modifier = Modifier.weight(1f)
                        )
                        TypePill(
                            text = "⬆️ Credit",
                            selected = selectedType == "credit",
                            accent = c.teal,
                            onClick = { selectedType = "credit" },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = if (selectedType == "credit") {
                            "Detected as income/received amount. Saving will use Credit."
                        } else {
                            "Detected as spending amount. Saving will use Debit."
                        },
                        color = if (selectedType == "credit") c.teal else c.rose,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val amt = amount.toIntOrNull() ?: 0
                                vm.addManual(amt, selectedCat, selectedType, note)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedType == "credit") c.teal else c.rose
                            ),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isSubmitting
                        ) {
                            Text(
                                if (isSubmitting) {
                                    "Saving..."
                                } else if (selectedType == "credit") {
                                    "⬆️ Save Credit"
                                } else {
                                    "⬇️ Save Debit"
                                },
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    feedback?.let { message ->
                        Text(
                            text = message,
                            color = if (message.contains("success", ignoreCase = true)) c.teal else c.rose,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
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

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Transaction history".uppercase(),
                    color = c.ink3,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (history.isEmpty()) {
                item {
                    Text(
                        text = "No credit or debit history yet. Add one above to see it here.",
                        color = c.ink3,
                        fontSize = 12.sp
                    )
                }
            } else {
                items(history, key = { it.id }) { tx ->
                    TransactionHistoryCard(tx = tx)
                }
            }
        }
    }
}

@Composable
private fun TypePill(
    text: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.financeColors
    val bg = if (selected) accent.copy(alpha = 0.18f) else c.bg3
    val border = if (selected) accent else c.border
    val fg = if (selected) accent else c.ink2

    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp)),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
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

@Composable
private fun ParsedTransactionCard(
    tx: ParsedTransaction,
    onUse: () -> Unit
) {
    val c = MaterialTheme.financeColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.bg3)
            .border(1.dp, c.border, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${tx.type.replaceFirstChar { it.uppercase() }} • ₹${tx.amount}",
                color = c.ink,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${tx.category} • ${tx.note.ifBlank { "Detected from AI parser" }}",
                color = c.ink2,
                fontSize = 11.sp
            )
        }
        Button(
            onClick = onUse,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = c.plum)
        ) {
            Text("Use")
        }
    }
}

@Composable
private fun SampleMessageSection(
    title: String,
    samples: List<String>,
    onPick: (String) -> Unit
) {
    val c = MaterialTheme.financeColors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = title, color = c.ink, fontWeight = FontWeight.Bold)
        samples.forEach { sample ->
            androidx.compose.material3.TextButton(
                onClick = { onPick(sample) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.bg3)
            ) {
                Text(text = sample, color = c.ink2, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun TransactionHistoryCard(tx: TransactionHistoryItem) {
    val c = MaterialTheme.financeColors
    val accent = if (tx.type.equals("credit", ignoreCase = true)) c.teal else c.rose
    val sign = if (tx.type.equals("credit", ignoreCase = true)) "+" else "-"
    val title = tx.merchant.ifBlank { tx.category }
    val subtitle = listOf(
        tx.category,
        tx.source.replaceFirstChar { it.uppercase() },
        tx.date,
    ).filter { it.isNotBlank() }.joinToString(" • ")
    val noteText = tx.note.ifBlank { "No note added" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = c.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = c.ink3,
                    fontSize = 11.sp
                )
            }
            Text(
                text = "$sign₹${tx.amount}",
                color = accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = noteText,
            color = c.ink2,
            fontSize = 12.sp
        )
    }
}

private fun categoryChipFor(category: String, categories: List<String>): String {
    return categories.firstOrNull {
        it.substringAfter(" ", it).equals(category, ignoreCase = true)
    } ?: categories.first()
}

private fun readLatestFinanceSms(context: Context): String? {
    val keywords = listOf("debited", "credited", "upi", "bank", "txn", "spent", "received")
    val projection = arrayOf(Telephony.Sms.BODY, Telephony.Sms.DATE)
    context.contentResolver.query(
        Telephony.Sms.Inbox.CONTENT_URI,
        projection,
        null,
        null,
        "${Telephony.Sms.DATE} DESC"
    )?.use { cursor ->
        val bodyIndex = cursor.getColumnIndex(Telephony.Sms.BODY)
        var checked = 0
        while (cursor.moveToNext() && checked < 20) {
            checked++
            val body = cursor.getString(bodyIndex).orEmpty()
            if (keywords.any { body.contains(it, ignoreCase = true) }) {
                return body
            }
        }
    }
    return null
}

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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.model.TransactionHistoryItem
import com.hackandslash.financeforstudent.ui.components.ScreenContainer
import com.hackandslash.financeforstudent.ui.theme.financeColors
import com.hackandslash.financeforstudent.viewmodel.TransactionHistoryViewModel
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    onBack: () -> Unit,
    vm: TransactionHistoryViewModel = viewModel()
) {
    val c = MaterialTheme.financeColors
    val items by vm.items.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val isLoadingMore by vm.isLoadingMore.collectAsState()
    val hasMore by vm.hasMore.collectAsState()
    val error by vm.error.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(listState, items.size, hasMore, isLoadingMore) {
        observeListEnd(
            listState = listState,
            itemCount = items.size,
            hasMore = hasMore,
            isLoadingMore = isLoadingMore,
            onLoadMore = vm::loadMore
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction History") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        ScreenContainer(modifier = Modifier.padding(innerPadding)) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading && items.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = c.plum)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Loading transactions...", color = c.ink2)
                        }
                    }

                    error != null && items.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🧾", fontSize = 46.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = error ?: "Could not load transaction history.",
                                color = c.rose,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { vm.refresh() },
                                colors = ButtonDefaults.buttonColors(containerColor = c.plum),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Retry", color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    else -> {
                        TransactionHistoryContent(
                            items = items,
                            listState = listState,
                            isLoadingMore = isLoadingMore,
                            hasMore = hasMore,
                            onRefresh = vm::refresh
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionHistoryContent(
    items: List<TransactionHistoryItem>,
    listState: LazyListState,
    isLoadingMore: Boolean,
    hasMore: Boolean,
    onRefresh: () -> Unit
) {
    val c = MaterialTheme.financeColors
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HistoryHeroCard(onRefresh = onRefresh)
        }

        if (items.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(c.bg2)
                        .border(1.dp, c.border, RoundedCornerShape(18.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "No transaction history yet.", color = c.ink, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your credit and debit entries will appear here automatically.",
                        color = c.ink3,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(items, key = { it.id }) { tx ->
                HistoryCard(tx = tx)
            }
        }

        if (isLoadingMore) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        strokeWidth = 3.dp,
                        color = c.plum
                    )
                }
            }
        } else if (!hasMore && items.isNotEmpty()) {
            item {
                Text(
                    text = "You reached the end of your history.",
                    color = c.ink3,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun HistoryHeroCard(onRefresh: () -> Unit) {
    val c = MaterialTheme.financeColors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(c.teal, c.plum2, c.plum)
                )
            )
            .border(1.dp, c.plum3, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Live Transaction Feed",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Browse every credit and debit entry with smooth infinite scrolling.",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
            Text(text = "🧾", fontSize = 34.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onRefresh) {
            Text(
                text = "Refresh history",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HistoryCard(tx: TransactionHistoryItem) {
    val c = MaterialTheme.financeColors
    val isCredit = tx.type.equals("credit", ignoreCase = true)
    val accent = if (isCredit) c.teal else c.rose
    val chipBg = accent.copy(alpha = 0.15f)
    val sign = if (isCredit) "+" else "-"
    val title = tx.merchant.ifBlank { tx.category }
    val meta = listOf(
        tx.category,
        tx.source.replaceFirstChar { it.uppercase() },
        tx.date,
    ).filter { it.isNotBlank() }.joinToString(" • ")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        color = c.ink3,
                        fontSize = 11.sp
                    )
                }
            }
            Text(
                text = "$sign₹${tx.amount}",
                color = accent,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(chipBg)
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (isCredit) "Credit" else "Debit",
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = tx.note.ifBlank { "No note added for this transaction." },
            color = c.ink2,
            fontSize = 12.sp
        )
    }
}

private suspend fun observeListEnd(
    listState: LazyListState,
    itemCount: Int,
    hasMore: Boolean,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit
) {
    snapshotFlow {
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        lastVisible >= itemCount - 4
    }
        .distinctUntilChanged()
        .collect { shouldLoad ->
            if (shouldLoad && hasMore && !isLoadingMore && itemCount > 0) {
                onLoadMore()
            }
        }
}

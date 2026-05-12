package com.hackandslash.financeforstudent.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hackandslash.financeforstudent.ui.components.ScreenContainer
import com.hackandslash.financeforstudent.ui.theme.financeColors
import com.hackandslash.financeforstudent.viewmodel.LevelDetailViewModel
import kotlinx.coroutines.delay
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelDetailScreen(
    levelNumber: Int,
    onBack: () -> Unit,
    onOpenNextLevel: (Int) -> Unit,
    vm: LevelDetailViewModel = viewModel()
) {
    val c = MaterialTheme.financeColors
    val data by vm.levelData.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val quizResult by vm.quizResult.collectAsState()
    val error by vm.error.collectAsState()
    var showCelebration by remember(levelNumber) { mutableStateOf(false) }
    var handledSuccess by remember(levelNumber) { mutableStateOf(false) }

    LaunchedEffect(levelNumber) {
        vm.loadLevel(levelNumber)
    }

    LaunchedEffect(levelNumber, quizResult?.message, quizResult?.xpEarned) {
        if (!handledSuccess && (quizResult?.xpEarned ?: 0) > 0) {
            handledSuccess = true
            showCelebration = true
            delay(1800)
            showCelebration = false
            if (levelNumber < 100) {
                onOpenNextLevel(levelNumber + 1)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Level $levelNumber", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = c.bg,
                    titleContentColor = c.ink
                )
            )
        }
    ) { innerPadding ->
        ScreenContainer(modifier = Modifier.padding(innerPadding)) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = c.plum)
                    }
                } else {
                    data?.let { d ->
                        var selectedAnswers by remember(d.levelNumber, d.quiz.size) {
                            mutableStateOf(List(d.quiz.size) { -1 })
                        }
                        val allQuestionsAnswered = d.quiz.isNotEmpty() && selectedAnswers.all { it >= 0 }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    text = d.title,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = c.ink
                                )
                                if (!error.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = error!!,
                                        color = c.gold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = c.bg2),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(text = "Lesson", fontWeight = FontWeight.Bold, color = c.plum2)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(text = d.lessonText, color = c.ink2, lineHeight = 20.sp)
                                    }
                                }
                                if (d.exampleText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = c.bg2),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(text = "Example", fontWeight = FontWeight.Bold, color = c.teal)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(text = d.exampleText, color = c.ink2, lineHeight = 20.sp)
                                        }
                                    }
                                }
                            }

                            item {
                                Text(text = "Quiz", fontWeight = FontWeight.Bold, color = c.ink)
                            }

                            itemsIndexed(d.quiz) { index, q ->
                                QuizQuestionItem(
                                    q = q,
                                    selectedOption = selectedAnswers.getOrElse(index) { -1 },
                                    onAnswerSelected = { chosen ->
                                        selectedAnswers = selectedAnswers.toMutableList().also {
                                            it[index] = chosen
                                        }
                                    }
                                )
                            }

                            item {
                                Button(
                                    onClick = { vm.submitQuiz(levelNumber, selectedAnswers) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = c.plum),
                                    enabled = allQuestionsAnswered
                                ) {
                                    Text(
                                        if (allQuestionsAnswered) "Submit Quiz & Earn XP"
                                        else "Answer all questions first"
                                    )
                                }
                            }

                            quizResult?.let { res ->
                                item {
                                    Text(
                                        text = res.message,
                                        color = if (res.xpEarned > 0) c.teal else c.rose,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } ?: Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Level data is unavailable.", color = c.rose)
                    }
                }

                if (showCelebration) {
                    ConfettiBlastOverlay(
                        modifier = Modifier.fillMaxSize(),
                        nextLevel = levelNumber + 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfettiBlastOverlay(
    modifier: Modifier = Modifier,
    nextLevel: Int
) {
    val progress = remember { Animatable(0f) }
    val pieces = remember {
        listOf(
            0.06f, 0.12f, 0.18f, 0.24f, 0.31f, 0.38f, 0.45f, 0.52f,
            0.59f, 0.66f, 0.73f, 0.80f, 0.87f, 0.94f
        )
    }
    val colors = listOf(
        Color(0xFFFF6B8A),
        Color(0xFFFFC857),
        Color(0xFF4ECDC4),
        Color(0xFF9B5DE5),
        Color(0xFF00BBF9)
    )

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1600)
        )
    }

    Box(
        modifier = modifier.background(Color(0x44000000)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            pieces.forEachIndexed { index, xFraction ->
                val pieceProgress = (progress.value * (1f + index * 0.04f)).coerceAtMost(1.1f)
                val xBase = size.width * xFraction
                val xWave = (sin((progress.value * 8f) + index) * 28f).toFloat()
                val y = (size.height * pieceProgress) - 120f
                drawRoundRect(
                    color = colors[index % colors.size],
                    topLeft = Offset(xBase + xWave, y),
                    size = androidx.compose.ui.geometry.Size(14f, 26f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Level Complete!", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Color blast unlocked", color = Color(0xFF9B5DE5), fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Opening Level $nextLevel...", color = Color(0xFF4ECDC4))
            }
        }
    }
}

@Composable
fun QuizQuestionItem(
    q: com.hackandslash.financeforstudent.model.QuizQuestion,
    selectedOption: Int,
    onAnswerSelected: (Int) -> Unit
) {
    val c = MaterialTheme.financeColors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.bg2)
            .border(1.dp, c.border, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(text = q.question, color = c.ink, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        q.options.forEachIndexed { index, option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedOption == index,
                    onClick = { onAnswerSelected(index) }
                )
                Text(text = option, color = c.ink2, fontSize = 14.sp)
            }
        }
    }
}

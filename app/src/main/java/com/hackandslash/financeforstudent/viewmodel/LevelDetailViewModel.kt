package com.hackandslash.financeforstudent.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hackandslash.financeforstudent.mock.MockData
import com.hackandslash.financeforstudent.model.ActionResult
import com.hackandslash.financeforstudent.model.LevelDetail
import com.hackandslash.financeforstudent.model.QuizQuestion
import com.hackandslash.financeforstudent.model.QuizSubmitRequest
import com.hackandslash.financeforstudent.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LevelDetailViewModel : ViewModel() {

    private val _levelData = MutableStateFlow<LevelDetail?>(null)
    val levelData: StateFlow<LevelDetail?> = _levelData

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _quizResult = MutableStateFlow<ActionResult?>(null)
    val quizResult: StateFlow<ActionResult?> = _quizResult

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadLevel(levelNumber: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _quizResult.value = null
            try {
                val response = RetrofitClient.instance.getLevelDetail(levelNumber)
                if (response.isSuccessful && response.body() != null) {
                    _levelData.value = response.body()
                } else {
                    _levelData.value = fallbackLevel(levelNumber)
                    _error.value = "Showing offline level data."
                }
            } catch (e: Exception) {
                _levelData.value = fallbackLevel(levelNumber)
                _error.value = "Could not load live level data. Showing offline content."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun submitQuiz(levelNumber: Int, answers: List<Int>) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.submitQuiz(
                    levelNumber,
                    QuizSubmitRequest(answers = answers)
                )
                if (response.isSuccessful && response.body() != null) {
                    _quizResult.value = response.body()
                } else {
                    val errorBody = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                    _quizResult.value = ActionResult(
                        message = errorBody ?: "Quiz submission failed. Please try again."
                    )
                }
            } catch (e: Exception) {
                val detail = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
                _quizResult.value = ActionResult(
                    message = "Could not submit quiz right now: $detail"
                )
            }
        }
    }

    private fun fallbackLevel(levelNumber: Int): LevelDetail {
        return MockData.levelDetailsByNumber[levelNumber] ?: LevelDetail(
            levelNumber = levelNumber,
            zone = ((levelNumber - 1) / 25) + 1,
            title = "Level $levelNumber",
            lessonText = "This level could not be loaded from the server, so the app is showing a safe offline placeholder instead.",
            exampleText = "Reconnect to the backend to see the full lesson content for this level.",
            quiz = listOf(
                QuizQuestion(
                    id = "offline-1",
                    question = "What should you do when a level cannot load from the server?",
                    options = listOf("Close the app", "Try again later", "Delete progress"),
                    correctIndex = 1,
                    explanation = "Retrying later is the safest option when the backend is unavailable."
                )
            ),
            practical = null,
            xpReward = 0
        )
    }
}

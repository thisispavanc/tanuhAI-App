package com.tanuh.phq9.presentation.phq9

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanuh.phq9.domain.model.Answer
import com.tanuh.phq9.domain.usecase.SubmitPhqUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class Phq9ViewModel @Inject constructor(
    private val submitPhqUseCase: SubmitPhqUseCase
) : ViewModel() {

    private val _answers = mutableStateMapOf<Int, Int>()
    val answers: Map<Int, Int> = _answers

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _submissionSuccess = mutableStateOf(false)
    val submissionSuccess: State<Boolean> = _submissionSuccess

    private val _submittedScore = mutableStateOf(0)
    val submittedScore: State<Int> = _submittedScore

    private val _submittedCategory = mutableStateOf("")
    val submittedCategory: State<String> = _submittedCategory

    val questions = listOf(
        1 to "Little interest or pleasure in doing things",
        2 to "Feeling down, depressed or hopeless",
        3 to "Trouble falling asleep, staying asleep, or sleeping too much",
        4 to "Feeling tired or having little energy",
        5 to "Poor appetite or overeating",
        6 to "Feeling bad about yourself — or that you’re a failure or have let yourself or your family down",
        7 to "Trouble concentrating on things, such as reading the newspaper or watching television",
        8 to "Moving or speaking so slowly that other people could have noticed. Or, the opposite — being so fidgety or restless that you have been moving around a lot more than usual",
        9 to "Thoughts that you would be better off dead or of hurting yourself in some way"
    )

    fun onOptionSelected(questionId: Int, value: Int) {
        _answers[questionId] = value
    }

    fun onSubmit() {
        viewModelScope.launch {
            try {
                android.util.Log.d("Phq9ViewModel", "onSubmit called")
                _isLoading.value = true
                _error.value = null
                _submissionSuccess.value = false // Reset state

                val answerList = questions.map { (id, text) ->
                    Answer(id, text, _answers[id] ?: 0)
                }

                android.util.Log.d("Phq9ViewModel", "Calling submitPhqUseCase")
                val result = submitPhqUseCase(answerList)
                
                if (result.isSuccess) {
                    val response = result.getOrNull()!!
                    android.util.Log.d("Phq9ViewModel", "Submission successful - Server score: ${response.totalScore}, category: ${response.category}")
                    
                    // Use server-calculated score and category
                    _submittedScore.value = response.totalScore
                    _submittedCategory.value = response.category
                    _submissionSuccess.value = true
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Submission failed"
                    android.util.Log.e("Phq9ViewModel", "Submission failed: $errorMsg")
                    _error.value = errorMsg
                }
            } catch (e: Exception) {
                android.util.Log.e("Phq9ViewModel", "Exception in onSubmit: ${e.message}", e)
                _error.value = "An unexpected error occurred: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun isSubmitEnabled(): Boolean {
        return _answers.size == 9
    }
}

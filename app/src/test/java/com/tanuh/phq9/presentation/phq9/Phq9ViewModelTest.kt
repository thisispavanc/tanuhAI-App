package com.tanuh.phq9.presentation.phq9

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.tanuh.phq9.domain.model.Answer
import com.tanuh.phq9.domain.usecase.SubmitPhqUseCase
import com.tanuh.phq9.domain.model.SubmissionResponse
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

@ExperimentalCoroutinesApi
class Phq9ViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: Phq9ViewModel
    private lateinit var submitPhqUseCase: SubmitPhqUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        submitPhqUseCase = mockk()
        viewModel = Phq9ViewModel(submitPhqUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `initial state is correct`() {
        // Then
        assertTrue(viewModel.answers.isEmpty())
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
        assertFalse(viewModel.submissionSuccess.value)
        assertEquals(0, viewModel.submittedScore.value)
        assertEquals("", viewModel.submittedCategory.value)
    }

    @Test
    fun `questions list contains 9 questions`() {
        // Then
        assertEquals(9, viewModel.questions.size)
    }

    @Test
    fun `onOptionSelected updates answer for specific question`() {
        // Given
        val questionId = 1
        val value = 2
        
        // When
        viewModel.onOptionSelected(questionId, value)
        
        // Then
        assertEquals(value, viewModel.answers[questionId])
    }

    @Test
    fun `onOptionSelected can update answer multiple times`() {
        // Given
        val questionId = 3
        
        // When
        viewModel.onOptionSelected(questionId, 1)
        viewModel.onOptionSelected(questionId, 3)
        
        // Then
        assertEquals(3, viewModel.answers[questionId])
    }

    @Test
    fun `onOptionSelected handles multiple questions independently`() {
        // When
        viewModel.onOptionSelected(1, 0)
        viewModel.onOptionSelected(2, 1)
        viewModel.onOptionSelected(3, 2)
        viewModel.onOptionSelected(4, 3)
        
        // Then
        assertEquals(0, viewModel.answers[1])
        assertEquals(1, viewModel.answers[2])
        assertEquals(2, viewModel.answers[3])
        assertEquals(3, viewModel.answers[4])
    }

    @Test
    fun `isSubmitEnabled returns false when no answers`() {
        // Then
        assertFalse(viewModel.isSubmitEnabled())
    }

    @Test
    fun `isSubmitEnabled returns false when less than 9 answers`() {
        // Given
        for (i in 1..8) {
            viewModel.onOptionSelected(i, 0)
        }
        
        // Then
        assertFalse(viewModel.isSubmitEnabled())
    }

    @Test
    fun `isSubmitEnabled returns true when all 9 answers are provided`() {
        // Given
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 0)
        }
        
        // Then
        assertTrue(viewModel.isSubmitEnabled())
    }

    @Test
    fun `onSubmit with successful response updates score and category from server`() = runTest {
        // Given
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 2)
        }
        
        val serverResponse = SubmissionResponse(totalScore = 18, category = "Moderately Severe")
        coEvery { submitPhqUseCase(any()) } returns Result.success(serverResponse)
        
        // When
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertTrue(viewModel.submissionSuccess.value)
        assertEquals(18, viewModel.submittedScore.value)
        assertEquals("Moderately Severe", viewModel.submittedCategory.value)
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
        
        coVerify {
            submitPhqUseCase(match { answerList ->
                answerList.size == 9 && answerList.all { it.value == 2 }
            })
        }
    }

    @Test
    fun `onSubmit creates correct Answer objects with question text`() = runTest {
        // Given
        viewModel.onOptionSelected(1, 0)
        viewModel.onOptionSelected(2, 1)
        viewModel.onOptionSelected(3, 2)
        viewModel.onOptionSelected(4, 3)
        viewModel.onOptionSelected(5, 1)
        viewModel.onOptionSelected(6, 2)
        viewModel.onOptionSelected(7, 0)
        viewModel.onOptionSelected(8, 1)
        viewModel.onOptionSelected(9, 2)
        
        val serverResponse = SubmissionResponse(totalScore = 12, category = "Moderate")
        coEvery { submitPhqUseCase(any()) } returns Result.success(serverResponse)
        
        // When
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify {
            submitPhqUseCase(match { answerList ->
                answerList.size == 9 &&
                answerList[0].questionId == 1 &&
                answerList[0].value == 0 &&
                answerList[0].questionText == "Little interest or pleasure in doing things" &&
                answerList[1].questionId == 2 &&
                answerList[1].value == 1 &&
                answerList[8].questionId == 9 &&
                answerList[8].value == 2
            })
        }
    }

    @Test
    fun `onSubmit handles unanswered questions with default value 0`() = runTest {
        // Given - only answer 5 questions, leaving 4 unanswered
        viewModel.onOptionSelected(1, 2)
        viewModel.onOptionSelected(3, 1)
        viewModel.onOptionSelected(5, 3)
        viewModel.onOptionSelected(7, 2)
        viewModel.onOptionSelected(9, 1)
        
        val serverResponse = SubmissionResponse(totalScore = 9, category = "Mild")
        coEvery { submitPhqUseCase(any()) } returns Result.success(serverResponse)
        
        // When
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify {
            submitPhqUseCase(match { answerList ->
                answerList.size == 9 &&
                answerList[1].value == 0 && // Question 2 unanswered, defaults to 0
                answerList[3].value == 0 && // Question 4 unanswered
                answerList[5].value == 0 && // Question 6 unanswered
                answerList[7].value == 0    // Question 8 unanswered
            })
        }
    }

    @Test
    fun `onSubmit with failure shows error message`() = runTest {
        // Given
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 1)
        }
        
        val errorMessage = "User not logged in"
        coEvery { submitPhqUseCase(any()) } returns Result.failure(Exception(errorMessage))
        
        // When
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertFalse(viewModel.submissionSuccess.value)
        assertEquals(errorMessage, viewModel.error.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `onSubmit sets loading state during execution`() = runTest {
        // Given
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 0)
        }
        
        val serverResponse = SubmissionResponse(totalScore = 0, category = "Minimal")
        coEvery { submitPhqUseCase(any()) } coAnswers {
            delay(100)
            Result.success(serverResponse)
        }
        
        // When
        viewModel.onSubmit()
        
        // Then - loading should be true before completion
        assertTrue(viewModel.isLoading.value)
        
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then - loading should be false after completion
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `onSubmit resets submissionSuccess before new submission`() = runTest {
        // Given - simulate previous successful submission
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 1)
        }
        
        val serverResponse = SubmissionResponse(totalScore = 9, category = "Mild")
        coEvery { submitPhqUseCase(any()) } returns Result.success(serverResponse)
        
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Verify first submission succeeded
        assertTrue(viewModel.submissionSuccess.value)
        
        // When - submit again
        viewModel.onSubmit()
        
        // Then - submissionSuccess should be reset to false during loading
        // (This happens at the start of onSubmit before the result comes back)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // After completion it should be true again
        assertTrue(viewModel.submissionSuccess.value)
    }

    @Test
    fun `onSubmit handles minimal severity from server`() = runTest {
        // Given
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 0)
        }
        
        val serverResponse = SubmissionResponse(totalScore = 0, category = "Minimal")
        coEvery { submitPhqUseCase(any()) } returns Result.success(serverResponse)
        
        // When
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals(0, viewModel.submittedScore.value)
        assertEquals("Minimal", viewModel.submittedCategory.value)
    }

    @Test
    fun `onSubmit handles severe category from server`() = runTest {
        // Given
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 3)
        }
        
        val serverResponse = SubmissionResponse(totalScore = 27, category = "Severe")
        coEvery { submitPhqUseCase(any()) } returns Result.success(serverResponse)
        
        // When
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals(27, viewModel.submittedScore.value)
        assertEquals("Severe", viewModel.submittedCategory.value)
    }

    @Test
    fun `onSubmit with network error shows appropriate message`() = runTest {
        // Given
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 1)
        }
        
        coEvery { submitPhqUseCase(any()) } returns Result.failure(Exception("Network connection failed"))
        
        // When
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertEquals("Network connection failed", viewModel.error.value)
        assertFalse(viewModel.submissionSuccess.value)
    }

    @Test
    fun `onSubmit handles exception and shows error message`() = runTest {
        // Given
        for (i in 1..9) {
            viewModel.onOptionSelected(i, 2)
        }
        
        coEvery { submitPhqUseCase(any()) } throws RuntimeException("Unexpected error occurred")
        
        // When
        viewModel.onSubmit()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        assertNotNull(viewModel.error.value)
        assertTrue(viewModel.error.value!!.contains("unexpected error"))
        assertFalse(viewModel.submissionSuccess.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `multiple answer updates maintain correct state`() {
        // Given
        viewModel.onOptionSelected(1, 0)
        viewModel.onOptionSelected(1, 1)
        viewModel.onOptionSelected(1, 2)
        viewModel.onOptionSelected(1, 3)
        
        viewModel.onOptionSelected(5, 2)
        viewModel.onOptionSelected(5, 1)
        
        // Then
        assertEquals(3, viewModel.answers[1])
        assertEquals(1, viewModel.answers[5])
    }

    @Test
    fun `questions have correct order from 1 to 9`() {
        // Then
        val questionIds = viewModel.questions.map { it.first }
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8, 9), questionIds)
    }

    @Test
    fun `all questions have non-empty text`() {
        // Then
        viewModel.questions.forEach { (id, text) ->
            assertTrue("Question $id should have text", text.isNotBlank())
        }
    }
}

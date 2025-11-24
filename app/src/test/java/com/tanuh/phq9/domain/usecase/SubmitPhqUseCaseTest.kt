package com.tanuh.phq9.domain.usecase

import com.tanuh.phq9.domain.model.Answer
import com.tanuh.phq9.domain.repository.AuthRepository
import com.tanuh.phq9.domain.repository.SubmissionRepository
import com.tanuh.phq9.domain.repository.SubmissionResult
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class SubmitPhqUseCaseTest {

    private lateinit var submitPhqUseCase: SubmitPhqUseCase
    private lateinit var submissionRepository: SubmissionRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var calculateScoreUseCase: CalculateScoreUseCase

    @Before
    fun setup() {
        submissionRepository = mockk()
        authRepository = mockk()
        calculateScoreUseCase = mockk()
        
        submitPhqUseCase = SubmitPhqUseCase(
            submissionRepository,
            authRepository,
            calculateScoreUseCase
        )
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `invoke with valid answers should return success with server score`() = runTest {
        // Given
        val userId = "test-user-id"
        val answers = List(9) { index ->
            Answer(questionId = index + 1, questionText = "Question ${index + 1}", value = index % 4)
        }
        val localScore = 12
        val localCategory = "Mild"
        val serverScore = 13
        val serverCategory = "Moderate"
        
        every { authRepository.getCurrentUserId() } returns userId
        every { calculateScoreUseCase(answers) } returns Pair(localScore, localCategory)
        coEvery { submissionRepository.submitPhq9(any()) } returns Result.success(
            SubmissionResult(serverScore, serverCategory)
        )
        
        // When
        val result = submitPhqUseCase(answers)
        
        // Then
        assertTrue(result.isSuccess)
        val response = result.getOrNull()!!
        assertEquals(serverScore, response.totalScore)
        assertEquals(serverCategory, response.category)
        
        coVerify { submissionRepository.submitPhq9(any()) }
    }

    @Test
    fun `invoke when user not logged in should return failure`() = runTest {
        // Given
        val answers = List(9) { index ->
            Answer(questionId = index + 1, questionText = "Question ${index + 1}", value = 1)
        }
        
        every { authRepository.getCurrentUserId() } returns null
        
        // When
        val result = submitPhqUseCase(answers)
        
        // Then
        assertTrue(result.isFailure)
        assertEquals("User not logged in", result.exceptionOrNull()?.message)
        
        coVerify(exactly = 0) { submissionRepository.submitPhq9(any()) }
    }

    @Test
    fun `invoke with less than 9 answers should return failure`() = runTest {
        // Given
        val userId = "test-user-id"
        val answers = List(5) { index ->
            Answer(questionId = index + 1, questionText = "Question ${index + 1}", value = 1)
        }
        
        every { authRepository.getCurrentUserId() } returns userId
        
        // When
        val result = submitPhqUseCase(answers)
        
        // Then
        assertTrue(result.isFailure)
        assertEquals("All 9 questions must be answered", result.exceptionOrNull()?.message)
        
        coVerify(exactly = 0) { submissionRepository.submitPhq9(any()) }
    }

    @Test
    fun `invoke with more than 9 answers should return failure`() = runTest {
        // Given
        val userId = "test-user-id"
        val answers = List(12) { index ->
            Answer(questionId = index + 1, questionText = "Question ${index + 1}", value = 1)
        }
        
        every { authRepository.getCurrentUserId() } returns userId
        
        // When
        val result = submitPhqUseCase(answers)
        
        // Then
        assertTrue(result.isFailure)
        assertEquals("All 9 questions must be answered", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke when repository fails should return failure`() = runTest {
        // Given
        val userId = "test-user-id"
        val answers = List(9) { index ->
            Answer(questionId = index + 1, questionText = "Question ${index + 1}", value = 2)
        }
        val errorMessage = "Network error"
        
        every { authRepository.getCurrentUserId() } returns userId
        every { calculateScoreUseCase(answers) } returns Pair(18, "Moderate")
        coEvery { submissionRepository.submitPhq9(any()) } returns Result.failure(
            Exception(errorMessage)
        )
        
        // When
        val result = submitPhqUseCase(answers)
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(errorMessage, result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke should calculate local score as fallback`() = runTest {
        // Given
        val userId = "test-user-id"
        val answers = List(9) { index ->
            Answer(questionId = index + 1, questionText = "Question ${index + 1}", value = 1)
        }
        val localScore = 9
        val localCategory = "Mild"
        
        every { authRepository.getCurrentUserId() } returns userId
        every { calculateScoreUseCase(answers) } returns Pair(localScore, localCategory)
        coEvery { submissionRepository.submitPhq9(any()) } returns Result.success(
            SubmissionResult(localScore, localCategory)
        )
        
        // When
        val result = submitPhqUseCase(answers)
        
        // Then
        verify { calculateScoreUseCase(answers) }
        coVerify { 
            submissionRepository.submitPhq9(
                match { 
                    it.totalScore == localScore && it.category == localCategory 
                }
            )
        }
    }
}

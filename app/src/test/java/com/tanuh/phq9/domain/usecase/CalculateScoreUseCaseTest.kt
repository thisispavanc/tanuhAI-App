package com.tanuh.phq9.domain.usecase

import com.tanuh.phq9.domain.model.Answer
import org.junit.Test
import org.junit.Assert.*

class CalculateScoreUseCaseTest {

    private val calculateScoreUseCase = CalculateScoreUseCase()

    @Test
    fun `calculate score for minimal depression 0-4`() {
        // Given - all answers are 0
        val answers = List(9) { Answer(it + 1, "Question ${it + 1}", 0) }
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(0, score)
        assertEquals("Minimal or none", category)
    }

    @Test
    fun `calculate score for minimal depression upper boundary`() {
        // Given - score = 4
        val answers = listOf(
            Answer(1, "Q1", 1),
            Answer(2, "Q2", 1),
            Answer(3, "Q3", 1),
            Answer(4, "Q4", 1),
            Answer(5, "Q5", 0),
            Answer(6, "Q6", 0),
            Answer(7, "Q7", 0),
            Answer(8, "Q8", 0),
            Answer(9, "Q9", 0)
        )
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(4, score)
        assertEquals("Minimal or none", category)
    }

    @Test
    fun `calculate score for mild depression 5-9`() {
        // Given - score = 7
        val answers = listOf(
            Answer(1, "Q1", 1),
            Answer(2, "Q2", 1),
            Answer(3, "Q3", 1),
            Answer(4, "Q4", 1),
            Answer(5, "Q5", 1),
            Answer(6, "Q6", 1),
            Answer(7, "Q7", 1),
            Answer(8, "Q8", 0),
            Answer(9, "Q9", 0)
        )
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(7, score)
        assertEquals("Mild", category)
    }

    @Test
    fun `calculate score for moderate depression 10-14`() {
        // Given - score = 12
        val answers = listOf(
            Answer(1, "Q1", 2),
            Answer(2, "Q2", 2),
            Answer(3, "Q3", 1),
            Answer(4, "Q4", 1),
            Answer(5, "Q5", 1),
            Answer(6, "Q6", 1),
            Answer(7, "Q7", 2),
            Answer(8, "Q8", 1),
            Answer(9, "Q9", 1)
        )
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(12, score)
        assertEquals("Moderate", category)
    }

    @Test
    fun `calculate score for moderately severe depression 15-19`() {
        // Given - score = 17
        val answers = listOf(
            Answer(1, "Q1", 2),
            Answer(2, "Q2", 2),
            Answer(3, "Q3", 2),
            Answer(4, "Q4", 2),
            Answer(5, "Q5", 2),
            Answer(6, "Q6", 2),
            Answer(7, "Q7", 2),
            Answer(8, "Q8", 1),
            Answer(9, "Q9", 2)
        )
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(17, score)
        assertEquals("Moderately severe", category)
    }

    @Test
    fun `calculate score for severe depression 20-27`() {
        // Given - score = 24
        val answers = listOf(
            Answer(1, "Q1", 3),
            Answer(2, "Q2", 3),
            Answer(3, "Q3", 3),
            Answer(4, "Q4", 3),
            Answer(5, "Q5", 3),
            Answer(6, "Q6", 3),
            Answer(7, "Q7", 2),
            Answer(8, "Q8", 2),
            Answer(9, "Q9", 2)
        )
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(24, score)
        assertEquals("Severe", category)
    }

    @Test
    fun `calculate maximum score 27`() {
        // Given - all answers are 3
        val answers = List(9) { Answer(it + 1, "Question ${it + 1}", 3) }
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(27, score)
        assertEquals("Severe", category)
    }

    @Test
    fun `calculate score boundary between mild and moderate`() {
        // Given - score = 10
        val answers = listOf(
            Answer(1, "Q1", 1),
            Answer(2, "Q2", 1),
            Answer(3, "Q3", 1),
            Answer(4, "Q4", 1),
            Answer(5, "Q5", 1),
            Answer(6, "Q6", 1),
            Answer(7, "Q7", 2),
            Answer(8, "Q8", 1),
            Answer(9, "Q9", 1)
        )
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(10, score)
        assertEquals("Moderate", category)
    }

    @Test
    fun `calculate score boundary between moderate and moderately severe`() {
        // Given - score = 15
        val answers = listOf(
            Answer(1, "Q1", 2),
            Answer(2, "Q2", 2),
            Answer(3, "Q3", 2),
            Answer(4, "Q4", 2),
            Answer(5, "Q5", 2),
            Answer(6, "Q6", 1),
            Answer(7, "Q7", 1),
            Answer(8, "Q8", 1),
            Answer(9, "Q9", 2)
        )
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(15, score)
        assertEquals("Moderately severe", category)
    }

    @Test
    fun `calculate score boundary between moderately severe and severe`() {
        // Given - score = 20
        val answers = listOf(
            Answer(1, "Q1", 2),
            Answer(2, "Q2", 2),
            Answer(3, "Q3", 2),
            Answer(4, "Q4", 2),
            Answer(5, "Q5", 3),
            Answer(6, "Q6", 3),
            Answer(7, "Q7", 2),
            Answer(8, "Q8", 2),
            Answer(9, "Q9", 2)
        )
        
        // When
        val (score, category) = calculateScoreUseCase(answers)
        
        // Then
        assertEquals(20, score)
        assertEquals("Severe", category)
    }
}

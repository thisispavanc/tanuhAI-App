package com.tanuh.phq9.domain.usecase

import com.tanuh.phq9.domain.model.Answer
import javax.inject.Inject

class CalculateScoreUseCase @Inject constructor() {
    operator fun invoke(answers: List<Answer>): Pair<Int, String> {
        val totalScore = answers.sumOf { it.value }
        val category = when (totalScore) {
            in 0..4 -> "Minimal or none"
            in 5..9 -> "Mild"
            in 10..14 -> "Moderate"
            in 15..19 -> "Moderately severe"
            in 20..27 -> "Severe"
            else -> "Unknown"
        }
        return totalScore to category
    }
}

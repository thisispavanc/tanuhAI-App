package com.tanuh.phq9.domain.repository

import com.tanuh.phq9.domain.model.Submission
import kotlinx.coroutines.flow.Flow

data class SubmissionResult(
    val totalScore: Int,
    val category: String
)

interface SubmissionRepository {
    suspend fun submitPhq9(submission: Submission): Result<SubmissionResult>
    fun getHistory(userId: String): Flow<List<Submission>>
    suspend fun syncSubmissions(userId: String)
}

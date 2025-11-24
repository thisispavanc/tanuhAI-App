package com.tanuh.phq9.domain.usecase

import com.tanuh.phq9.domain.model.Answer
import com.tanuh.phq9.domain.model.Submission
import com.tanuh.phq9.domain.repository.AuthRepository
import com.tanuh.phq9.domain.repository.SubmissionRepository
import com.tanuh.phq9.domain.repository.SubmissionResult
import java.util.UUID
import javax.inject.Inject

data class SubmissionResponse(
    val totalScore: Int,
    val category: String
)

class SubmitPhqUseCase @Inject constructor(
    private val submissionRepository: SubmissionRepository,
    private val authRepository: AuthRepository,
    private val calculateScoreUseCase: CalculateScoreUseCase
) {
    suspend operator fun invoke(answers: List<Answer>): Result<SubmissionResponse> {
        android.util.Log.d("SubmitPhqUseCase", "Starting submission with ${answers.size} answers")
        
        val userId = authRepository.getCurrentUserId()
        if (userId == null) {
            android.util.Log.e("SubmitPhqUseCase", "User not logged in")
            return Result.failure(IllegalStateException("User not logged in"))
        }
        android.util.Log.d("SubmitPhqUseCase", "User ID: $userId")

        if (answers.size != 9) {
            android.util.Log.e("SubmitPhqUseCase", "Invalid answer count: ${answers.size}")
            return Result.failure(IllegalArgumentException("All 9 questions must be answered"))
        }

        // Calculate score locally as fallback, but server will provide the final score
        val (localScore, localCategory) = calculateScoreUseCase(answers)
        android.util.Log.d("SubmitPhqUseCase", "Local calculated score: $localScore, category: $localCategory")

        val submission = Submission(
            submissionId = UUID.randomUUID().toString(),
            userId = userId,
            timestamp = System.currentTimeMillis(),
            answers = answers,
            totalScore = localScore,  // Will be updated with server response
            category = localCategory,  // Will be updated with server response
            deviceId = "android_device",
            appVersion = "1.0"
        )

        android.util.Log.d("SubmitPhqUseCase", "Submitting to repository...")
        val result = submissionRepository.submitPhq9(submission)
        
        return if (result.isSuccess) {
            val serverResult = result.getOrNull()!!
            android.util.Log.d("SubmitPhqUseCase", "Submission successful - Server score: ${serverResult.totalScore}, category: ${serverResult.category}")
            Result.success(SubmissionResponse(serverResult.totalScore, serverResult.category))
        } else {
            android.util.Log.e("SubmitPhqUseCase", "Submission failed: ${result.exceptionOrNull()?.message}")
            Result.failure(result.exceptionOrNull() ?: Exception("Submission failed"))
        }
    }
}

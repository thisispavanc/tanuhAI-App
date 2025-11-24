package com.tanuh.phq9.domain.usecase

import com.tanuh.phq9.domain.model.Submission
import com.tanuh.phq9.domain.repository.AuthRepository
import com.tanuh.phq9.domain.repository.SubmissionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val submissionRepository: SubmissionRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<List<Submission>> {
        val userId = authRepository.getCurrentUserId() ?: return emptyFlow()
        return submissionRepository.getHistory(userId)
    }
}

package com.tanuh.phq9.domain.usecase

import com.tanuh.phq9.domain.repository.AuthRepository
import javax.inject.Inject

class SignupUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<String> {
        if (username.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Username and password cannot be empty"))
        }
        
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }
        
        return authRepository.signup(username, password)
    }
}

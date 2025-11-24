package com.tanuh.phq9.domain.repository

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<String> // Returns userId on success
    suspend fun signup(username: String, password: String): Result<String> // Returns userId on success
    suspend fun logout()
    fun isUserLoggedIn(): Boolean
    fun getCurrentUserId(): String?
}

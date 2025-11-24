package com.tanuh.phq9.data.repository

import android.util.Log
import com.tanuh.phq9.data.local.UserPreferences
import com.tanuh.phq9.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userPreferences: UserPreferences
) : AuthRepository {

    private val baseUrl = "https://tanuhai-be.onrender.com/api"

    override suspend fun login(username: String, password: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("$baseUrl/auth/login")
                val connection = url.openConnection() as HttpURLConnection
                
                Log.d("AuthRepository", "=== LOGIN REQUEST ===")
                Log.d("AuthRepository", "URL: $url")
                
                connection.apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    doOutput = true
                    connectTimeout = 10000
                    readTimeout = 10000
                }

                // Create JSON body
                val jsonBody = JSONObject().apply {
                    put("username", username)
                    put("password", password)
                }
                
                Log.d("AuthRepository", "Request Body: ${jsonBody.toString()}")

                // Write request body
                connection.outputStream.use { os ->
                    val input = jsonBody.toString().toByteArray(Charsets.UTF_8)
                    os.write(input, 0, input.size)
                }

                // Read response
                val responseCode = connection.responseCode
                Log.d("AuthRepository", "Response Code: $responseCode")
                
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("AuthRepository", "Success Response: $response")
                    
                    val jsonResponse = JSONObject(response)
                    
                    // Try to get userId from different possible locations in the response
                    var userId = jsonResponse.optString("userId", "")
                    if (userId.isEmpty()) {
                        // Check if userId is nested in a "user" object
                        val userObject = jsonResponse.optJSONObject("user")
                        if (userObject != null) {
                            userId = userObject.optString("id", "")
                            if (userId.isEmpty()) {
                                userId = userObject.optString("_id", "")
                            }
                        }
                    }
                    
                    val token = jsonResponse.optString("token", "")
                    
                    Log.d("AuthRepository", "Parsed userId: $userId")
                    Log.d("AuthRepository", "Parsed token: ${if (token.isNotEmpty()) "***EXISTS***" else "EMPTY"}")
                    
                    if (userId.isNotEmpty()) {
                        userPreferences.saveUserId(userId)
                        if (token.isNotEmpty()) {
                            userPreferences.saveAuthToken(token)
                        }
                        Result.success(userId)
                    } else {
                        Log.e("AuthRepository", "ERROR: userId is empty in response")
                        Log.e("AuthRepository", "Full response structure: $response")
                        Result.failure(Exception("Login failed: Invalid response"))
                    }
                } else {
                    val errorResponse = connection.errorStream?.bufferedReader()?.use { it.readText() }
                    Log.e("AuthRepository", "Error Response: $errorResponse")
                    
                    val errorMessage = try {
                        JSONObject(errorResponse ?: "{}").optString("message", "Login failed")
                    } catch (e: Exception) {
                        "Login failed: HTTP $responseCode"
                    }
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Log.e("AuthRepository", "Exception occurred: ${e.message}", e)
                Result.failure(Exception("Network error: ${e.message}"))
            }
        }
    }

    override suspend fun signup(username: String, password: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("$baseUrl/auth/register")
                val connection = url.openConnection() as HttpURLConnection
                
                Log.d("AuthRepository", "=== SIGNUP REQUEST ===")
                Log.d("AuthRepository", "URL: $url")
                
                connection.apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    doOutput = true
                    connectTimeout = 10000
                    readTimeout = 10000
                }

                // Create JSON body
                val jsonBody = JSONObject().apply {
                    put("username", username)
                    put("password", password)
                }
                
                Log.d("AuthRepository", "Request Body: ${jsonBody.toString()}")

                // Write request body
                connection.outputStream.use { os ->
                    val input = jsonBody.toString().toByteArray(Charsets.UTF_8)
                    os.write(input, 0, input.size)
                }

                // Read response
                val responseCode = connection.responseCode
                Log.d("AuthRepository", "Response Code: $responseCode")
                
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("AuthRepository", "Success Response: $response")
                    
                    val jsonResponse = JSONObject(response)
                    
                    // Try to get userId from different possible locations in the response
                    var userId = jsonResponse.optString("userId", "")
                    if (userId.isEmpty()) {
                        // Check if userId is nested in a "user" object
                        val userObject = jsonResponse.optJSONObject("user")
                        if (userObject != null) {
                            userId = userObject.optString("id", "")
                            if (userId.isEmpty()) {
                                userId = userObject.optString("_id", "")
                            }
                        }
                    }
                    
                    val token = jsonResponse.optString("token", "")
                    
                    Log.d("AuthRepository", "Parsed userId: $userId")
                    Log.d("AuthRepository", "Parsed token: ${if (token.isNotEmpty()) "***EXISTS***" else "EMPTY"}")
                    
                    if (userId.isNotEmpty()) {
                        userPreferences.saveUserId(userId)
                        if (token.isNotEmpty()) {
                            userPreferences.saveAuthToken(token)
                        }
                        Result.success(userId)
                    } else {
                        Log.e("AuthRepository", "ERROR: userId is empty in response")
                        Log.e("AuthRepository", "Full response structure: $response")
                        Result.failure(Exception("Signup failed: Invalid response"))
                    }
                } else {
                    val errorResponse = connection.errorStream?.bufferedReader()?.use { it.readText() }
                    Log.e("AuthRepository", "Error Response: $errorResponse")
                    
                    val errorMessage = try {
                        JSONObject(errorResponse ?: "{}").optString("message", "Signup failed")
                    } catch (e: Exception) {
                        "Signup failed: HTTP $responseCode"
                    }
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Log.e("AuthRepository", "Exception occurred: ${e.message}", e)
                Result.failure(Exception("Network error: ${e.message}"))
            }
        }
    }

    override suspend fun logout() {
        userPreferences.clearUserId()
        userPreferences.clearAuthToken()
    }

    override fun isUserLoggedIn(): Boolean {
        return runBlocking {
            val userId = userPreferences.userId.first()
            val token = userPreferences.authToken.first()
            !userId.isNullOrEmpty() && !token.isNullOrEmpty()
        }
    }

    override fun getCurrentUserId(): String? {
        return runBlocking {
            userPreferences.userId.first()
        }
    }
}

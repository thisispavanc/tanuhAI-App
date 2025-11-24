package com.tanuh.phq9.data.repository

import android.util.Log
import com.tanuh.phq9.data.local.SubmissionDao
import com.tanuh.phq9.data.local.UserPreferences
import com.tanuh.phq9.data.mapper.SubmissionMapper
import com.tanuh.phq9.domain.model.Answer
import com.tanuh.phq9.domain.model.Submission
import com.tanuh.phq9.domain.repository.SubmissionRepository
import com.tanuh.phq9.domain.repository.SubmissionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

class SubmissionRepositoryImpl @Inject constructor(
    private val submissionDao: SubmissionDao,
    private val submissionMapper: SubmissionMapper,
    private val userPreferences: UserPreferences
) : SubmissionRepository {

    private val baseUrl = "https://tanuhai-be.onrender.com/api"

    override suspend fun submitPhq9(submission: Submission): Result<SubmissionResult> = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d("SubmissionRepo", "Starting submission save for ID: ${submission.submissionId}")
            
            var serverScore = submission.totalScore
            var serverCategory = submission.category
            
            // Save to Remote API first to get the calculated score
            try {
                val url = URL("$baseUrl/phq9/submit")
                val connection = url.openConnection() as HttpURLConnection
                
                Log.d("SubmissionRepo", "=== PHQ9 SUBMIT REQUEST ===")
                Log.d("SubmissionRepo", "URL: $url")
                
                // Get auth token
                val token = userPreferences.authToken.first()
                
                connection.apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Authorization", "Bearer $token")
                    doOutput = true
                    connectTimeout = 10000
                    readTimeout = 10000
                }

                // Create JSON body - send only answers, let server calculate score
                val answersArray = JSONArray()
                submission.answers.forEach { answersArray.put(it) }
                
                val jsonBody = JSONObject().apply {
                    put("userId", submission.userId)
                    put("answers", answersArray)
                }
                
                Log.d("SubmissionRepo", "Request Body: ${jsonBody.toString()}")

                // Write request body
                connection.outputStream.use { os ->
                    val input = jsonBody.toString().toByteArray(Charsets.UTF_8)
                    os.write(input, 0, input.size)
                }

                // Read response
                val responseCode = connection.responseCode
                Log.d("SubmissionRepo", "Response Code: $responseCode")
                
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("SubmissionRepo", "API Response: $response")
                    
                    // Parse the response to get score and interpretation
                    val jsonResponse = JSONObject(response)
                    serverScore = jsonResponse.optInt("totalScore", submission.totalScore)
                    serverCategory = jsonResponse.optString("category", submission.category)
                    
                    // Also check for alternative response formats
                    if (serverScore == submission.totalScore && jsonResponse.has("score")) {
                        serverScore = jsonResponse.getInt("score")
                    }
                    if (serverCategory == submission.category && jsonResponse.has("interpretation")) {
                        serverCategory = jsonResponse.getString("interpretation")
                    }
                    
                    Log.d("SubmissionRepo", "Server calculated score: $serverScore")
                    Log.d("SubmissionRepo", "Server category: $serverCategory")
                } else {
                    val errorResponse = connection.errorStream?.bufferedReader()?.use { it.readText() }
                    Log.e("SubmissionRepo", "API Error Response: $errorResponse")
                }
            } catch (e: Exception) {
                Log.e("SubmissionRepo", "API save failed: ${e.message}", e)
                // Continue with local calculation if API fails
            }
            
            // Save to Local DB with server-calculated score
            val updatedSubmission = submission.copy(
                totalScore = serverScore,
                category = serverCategory
            )
            val entity = submissionMapper.toEntity(updatedSubmission)
            Log.d("SubmissionRepo", "Saving to Room database...")
            submissionDao.insertSubmission(entity)
            Log.d("SubmissionRepo", "Room save successful")
            
            Log.d("SubmissionRepo", "Submission completed successfully")
            Result.success(SubmissionResult(serverScore, serverCategory))
        } catch (e: Exception) {
            Log.e("SubmissionRepo", "Submission failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    override fun getHistory(userId: String): Flow<List<Submission>> {
        return submissionDao.getSubmissions(userId).map { entities ->
            entities.map { submissionMapper.toDomain(it) }
        }
    }

    override suspend fun syncSubmissions(userId: String) {
        // Sync from API to local database
        withContext(Dispatchers.IO) {
            try {
                val url = URL("$baseUrl/phq9/history/$userId")
                val connection = url.openConnection() as HttpURLConnection
                
                val token = userPreferences.authToken.first()
                
                connection.apply {
                    requestMethod = "GET"
                    setRequestProperty("Authorization", "Bearer $token")
                    connectTimeout = 10000
                    readTimeout = 10000
                }

                val responseCode = connection.responseCode
                
                when (responseCode) {
                    HttpURLConnection.HTTP_OK -> {
                        val response = connection.inputStream.bufferedReader().use { it.readText() }
                        val jsonArray = JSONArray(response)
                        
                        val submissions = mutableListOf<Submission>()
                        for (i in 0 until jsonArray.length()) {
                            val json = jsonArray.getJSONObject(i)
                            val answersArray = json.getJSONArray("answers")
                            val answers = mutableListOf<Answer>()
                            for (j in 0 until answersArray.length()) {
                                val answerValue = answersArray.getInt(j)
                                answers.add(Answer(
                                    questionId = j + 1,
                                    questionText = "", 
                                    value = answerValue
                                ))
                            }
                            
                            val submission = Submission(
                                submissionId = json.optString("submissionId", ""),
                                userId = json.optString("userId", userId),
                                answers = answers,
                                totalScore = json.optInt("totalScore", 0),
                                category = json.optString("category", ""),
                                timestamp = json.optLong("timestamp", 0L),
                                deviceId = json.optString("deviceId", ""),
                                appVersion = json.optString("appVersion", "")
                            )
                            submissions.add(submission)
                        }
                        
                        if (submissions.isNotEmpty()) {
                            val entities = submissions.map { submissionMapper.toEntity(it) }
                            submissionDao.insertSubmissions(entities)
                        }
                        Unit // <--- ADD THIS LINE. This tells Kotlin the block is done and returns nothing.
                    }
                    else -> {
                        Log.e("SubmissionRepo", "Sync failed with response code: $responseCode")
                    }
                }
            } catch (e: Exception) {
                Log.e("SubmissionRepo", "Sync failed: ${e.message}", e)
            }
        }
    }
}

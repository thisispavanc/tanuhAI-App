package com.tanuh.phq9.domain.model

data class Submission(
    val submissionId: String = "",
    val userId: String = "",
    val timestamp: Long = 0L,
    val answers: List<Answer> = emptyList(),
    val totalScore: Int = 0,
    val category: String = "",
    val deviceId: String = "",
    val appVersion: String = ""
)

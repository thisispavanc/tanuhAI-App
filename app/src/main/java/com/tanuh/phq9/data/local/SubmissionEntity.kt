package com.tanuh.phq9.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "phq9_submissions")
data class SubmissionEntity(
    @PrimaryKey
    val submissionId: String,
    val userId: String,
    val timestamp: Long,
    val totalScore: Int,
    val category: String,
    val answersJson: String, // Storing answers as JSON string
    val deviceId: String,
    val appVersion: String
)

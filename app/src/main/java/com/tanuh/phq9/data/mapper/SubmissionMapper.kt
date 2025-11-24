package com.tanuh.phq9.data.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.tanuh.phq9.data.local.SubmissionEntity
import com.tanuh.phq9.domain.model.Answer
import com.tanuh.phq9.domain.model.Submission
import javax.inject.Inject

class SubmissionMapper @Inject constructor(
    private val gson: Gson
) {
    fun toEntity(domain: Submission): SubmissionEntity {
        return SubmissionEntity(
            submissionId = domain.submissionId,
            userId = domain.userId,
            timestamp = domain.timestamp,
            totalScore = domain.totalScore,
            category = domain.category,
            answersJson = gson.toJson(domain.answers),
            deviceId = domain.deviceId,
            appVersion = domain.appVersion
        )
    }

    fun toDomain(entity: SubmissionEntity): Submission {
        val type = object : TypeToken<List<Answer>>() {}.type
        val answers: List<Answer> = gson.fromJson(entity.answersJson, type)
        return Submission(
            submissionId = entity.submissionId,
            userId = entity.userId,
            timestamp = entity.timestamp,
            answers = answers,
            totalScore = entity.totalScore,
            category = entity.category,
            deviceId = entity.deviceId,
            appVersion = entity.appVersion
        )
    }
}

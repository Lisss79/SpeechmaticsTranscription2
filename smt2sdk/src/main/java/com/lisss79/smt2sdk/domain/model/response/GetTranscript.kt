package com.lisss79.smt2sdk.domain.model.response

import java.time.Duration
import java.time.LocalDateTime

data class GetTranscript(
    val format: String,
    val job: GetTranscriptJob,
    val messages: List<TranscriptMessage>,
) {
    fun toText(): String {
        return buildString {
            messages.forEach {
                appendLine("Спикер: ${it.speaker}")
                appendLine(it.text)
            }
        }
    }
}

data class GetTranscriptJob(
    val id: String,
    val createdAt: LocalDateTime,
    val dataName: String,
    val duration: Duration,
)

data class TranscriptMessage(
    val speaker: String,
    val text: String,
    val startTime: Double,
    val endTime: Double,
)
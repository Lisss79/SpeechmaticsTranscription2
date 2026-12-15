package com.lisss79.smt2sdk.data.mappers

import com.lisss79.smt2sdk.data.model.response.GetTranscriptDto
import com.lisss79.smt2sdk.data.model.response.GetTranscriptJobDto
import com.lisss79.smt2sdk.data.model.response.GetTranscriptResultDto
import com.lisss79.smt2sdk.domain.model.response.GetTranscript
import com.lisss79.smt2sdk.domain.model.response.GetTranscriptJob
import com.lisss79.smt2sdk.domain.model.response.TranscriptMessage
import java.time.Duration

fun GetTranscriptDto.toTranscript(): GetTranscript {
    return GetTranscript(
        format = format,
        job = job.toDomain(),
        messages = results.toMessages(),
    )
}

private fun GetTranscriptJobDto.toDomain(): GetTranscriptJob {
    return GetTranscriptJob(
        id = id,
        createdAt = createdAt.toLocalDateTime(),
        dataName = dataName,
        duration = Duration.ofSeconds(duration.toLong())
    )
}

private fun List<GetTranscriptResultDto>.toMessages(): List<TranscriptMessage> {
    if (isEmpty()) return emptyList()

    val messages = mutableListOf<TranscriptMessage>()
    var currentSpeaker: String? = null
    val currentText = StringBuilder()
    var currentStartTime: Double = 0.0
    var currentEndTime: Double = 0.0

    for (result in this) {
        val alternative = result.alternatives.maxByOrNull { it.confidence } ?: continue
        val speaker = alternative.speaker ?: "unknown"
        val content = alternative.content

        if (currentSpeaker == null) {
            currentSpeaker = speaker
            currentText.append(content)
            currentStartTime = result.startTime
            currentEndTime = result.endTime
        } else if (currentSpeaker == speaker) {
            val isPunctuation = content.length == 1 && content.first() in ".,!?;:"
            if (!isPunctuation) {
                currentText.append(" ")
            }
            currentText.append(content)
            currentEndTime = result.endTime // Обновляем время окончания фразы
        } else {
            // Спикер сменился — сохраняем предыдущую реплику
            messages.add(
                TranscriptMessage(
                    speaker = currentSpeaker!!,
                    text = currentText.toString(),
                    startTime = currentStartTime,
                    endTime = currentEndTime
                )
            )
            // Начинаем новую
            currentSpeaker = speaker
            currentText.clear().append(content)
            currentStartTime = result.startTime
            currentEndTime = result.endTime
        }
    }

    // Сохраняем последнюю накопленную реплику
    if (currentSpeaker != null && currentText.isNotEmpty()) {
        messages.add(
            TranscriptMessage(
                speaker = currentSpeaker,
                text = currentText.toString(),
                startTime = currentStartTime,
                endTime = currentEndTime
            )
        )
    }

    return messages
}
package com.lisss79.smt2sdk.data.mock

import com.lisss79.smt2sdk.data.model.response.GetTranscriptAlternativeDto
import com.lisss79.smt2sdk.data.model.response.GetTranscriptDto
import com.lisss79.smt2sdk.data.model.response.GetTranscriptJobDto
import com.lisss79.smt2sdk.data.model.response.GetTranscriptResultDto
import java.time.Instant

/**
 * Преобразует обычный текст в мок-объект GetTranscriptDto.
 * Разбивает текст на слова, генерируя для каждого фейковые таймкоды,
 * чтобы можно было полноценно протестировать логику маппера toMessages().
 */
fun String.toMockTranscriptDto(
    jobId: String = "mock-job-id-123",
    dataName: String = "mock_audio.mp3",
    speaker: String = "UU",
    language: String = "ru",
    format: String = "2.9",
    secondsPerWord: Double = 0.5 // Скорость речи для генерации таймкодов
): GetTranscriptDto {

    // Разбиваем текст на слова/токены, игнорируя множественные пробелы
    val tokens = this.split("\\s+".toRegex()).filter { it.isNotBlank() }
    val results = mutableListOf<GetTranscriptResultDto>()

    var currentTime = 0.0

    for (token in tokens) {
        val startTime = currentTime
        val endTime = currentTime + secondsPerWord

        results.add(
            GetTranscriptResultDto(
                startTime = startTime,
                endTime = endTime,
                alternatives = listOf(
                    GetTranscriptAlternativeDto(
                        confidence = 1.0,
                        content = token,
                        language = language,
                        speaker = speaker
                    )
                )
            )
        )
        currentTime = endTime
    }

    // Длительность в секундах (минимум 1 секунда, если текст пустой)
    val totalDuration = currentTime.toInt().coerceAtLeast(1)

    return GetTranscriptDto(
        format = format,
        job = GetTranscriptJobDto(
            id = jobId,
            createdAt = Instant.now()
                .toString(), // Формат ISO-8601, совместимый с toLocalDateTime()
            dataName = dataName,
            duration = totalDuration
        ),
        results = results
    )
}
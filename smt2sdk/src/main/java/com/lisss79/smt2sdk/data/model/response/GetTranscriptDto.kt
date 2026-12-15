package com.lisss79.smt2sdk.data.model.response

import androidx.annotation.Keep
import com.lisss79.smt2sdk.data.mappers.toTranscript
import com.lisss79.smt2sdk.domain.model.response.GetTranscript
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Keep
data class GetTranscriptDto(
    val format: String,
    val job: GetTranscriptJobDto,
    val results: List<GetTranscriptResultDto>,
) : Domainable<GetTranscript> {
    override fun toDomain(): GetTranscript = this.toTranscript()
}

@Serializable
data class GetTranscriptJobDto(
    val id: String,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("data_name")
    val dataName: String,
    val duration: Int,
)

@Serializable
data class GetTranscriptResultDto(
    @SerialName("start_time") val startTime: Double,
    @SerialName("end_time") val endTime: Double,
    val alternatives: List<GetTranscriptAlternativeDto>,
)

@Serializable
data class GetTranscriptAlternativeDto(
    val confidence: Double,
    val content: String,
    val language: String,
    val speaker: String? = null,
)

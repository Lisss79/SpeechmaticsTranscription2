package com.lisss79.smt2sdk.data.model.response

import androidx.annotation.Keep
import com.lisss79.smt2sdk.data.mappers.toJobId
import kotlinx.serialization.Serializable

@Serializable
@Keep
data class CreateTranscriptionJobResponseDto(
    val id: String,
) : Domainable<String> {
    override fun toDomain(): String = this.toJobId()
}

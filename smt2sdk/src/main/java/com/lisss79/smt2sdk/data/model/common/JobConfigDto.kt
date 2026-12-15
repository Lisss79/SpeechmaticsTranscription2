package com.lisss79.smt2sdk.data.model.common

import androidx.annotation.Keep
import com.lisss79.smt2sdk.domain.model.common.Diarization
import com.lisss79.smt2sdk.domain.model.common.Model
import kotlinx.serialization.Serializable

@Serializable
@Keep
data class JobConfigDto(
    val type: String,
    val transcriptionConfig: TranscriptionConfigDto,
)

@Serializable
data class TranscriptionConfigDto(
    val language: String,
    val model: String = Model.STANDARD.toText(),
    val diarization: String = Diarization.NONE.toText(),
)
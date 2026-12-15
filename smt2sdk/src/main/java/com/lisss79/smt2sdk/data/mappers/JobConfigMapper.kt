package com.lisss79.smt2sdk.data.mappers

import com.lisss79.smt2sdk.data.model.common.JobConfigDto
import com.lisss79.smt2sdk.data.model.common.TranscriptionConfigDto
import com.lisss79.smt2sdk.domain.model.common.Diarization
import com.lisss79.smt2sdk.domain.model.common.JobConfig
import com.lisss79.smt2sdk.domain.model.common.JobConfigType
import com.lisss79.smt2sdk.domain.model.common.LanguageType
import com.lisss79.smt2sdk.domain.model.common.Model
import com.lisss79.smt2sdk.domain.model.common.TranscriptionConfig

fun JobConfig.toDto(): JobConfigDto = JobConfigDto(
    type = type.toText(),
    transcriptionConfig = transcriptionConfig.toDto()
)

private fun TranscriptionConfig.toDto(): TranscriptionConfigDto = TranscriptionConfigDto(
    language = language.toText(),
    model = model.toText(),
    diarization = diarization.toText(),
)

fun JobConfigDto.toDomain(): JobConfig = JobConfig(
    type = JobConfigType.fromText(type),
    transcriptionConfig = transcriptionConfig.toDomain()
)

private fun TranscriptionConfigDto.toDomain(): TranscriptionConfig = TranscriptionConfig(
    language = LanguageType.fromText(language),
    model = Model.fromText(model),
    diarization = Diarization.fromText(diarization),
)
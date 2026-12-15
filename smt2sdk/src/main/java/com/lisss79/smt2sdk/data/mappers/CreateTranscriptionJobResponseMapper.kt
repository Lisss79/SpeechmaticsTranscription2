package com.lisss79.smt2sdk.data.mappers

import com.lisss79.smt2sdk.data.model.response.CreateTranscriptionJobResponseDto

fun String.toCreateTranscriptionJobResponseDto(): CreateTranscriptionJobResponseDto =
    CreateTranscriptionJobResponseDto(id = this)

fun CreateTranscriptionJobResponseDto.toJobId(): String = this.id
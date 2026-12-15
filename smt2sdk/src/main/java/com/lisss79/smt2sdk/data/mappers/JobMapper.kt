package com.lisss79.smt2sdk.data.mappers

import com.lisss79.smt2sdk.data.model.response.JobDto
import com.lisss79.smt2sdk.domain.model.response.Job
import com.lisss79.smt2sdk.domain.model.response.JobStatus
import kotlin.time.Duration.Companion.seconds

fun JobDto.toJob(): Job = Job(
    id = id,
    status = JobStatus.fromText(status),
    createdAt = createdAt.toLocalDateTime(),
    dataName = dataName,
    duration = duration.seconds,
    config = config.toDomain()
)

fun Job.toJobDto(): JobDto = JobDto(
    id = id,
    status = status.toText(),
    createdAt = createdAt.toIsoString(),
    dataName = dataName,
    duration = duration.inWholeSeconds.toInt(),
    config = config.toDto()
)
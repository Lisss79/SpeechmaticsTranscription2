package com.lisss79.smt2.presentation.mappers

import com.lisss79.smt2.presentation.models.FileStatus
import com.lisss79.smt2.presentation.models.JobUiState
import com.lisss79.smt2sdk.domain.model.response.Job

fun Job.toUiState(inProcess: Boolean = false): JobUiState = JobUiState(
    elementId = id,
    jobId = id,
    fileName = dataName,
    createdAt = createdAt,
    duration = duration,
    language = config.transcriptionConfig.language,
    model = config.transcriptionConfig.model,
    diarization = config.transcriptionConfig.diarization,
    jobStatus = status,
    fileStatus = FileStatus.Unknown,
    inProcess = inProcess,
)

fun JobUiState.updateWith(job: Job): JobUiState =
    copy(
        createdAt = job.createdAt,
        duration = job.duration,
        jobStatus = job.status,
        language = job.config.transcriptionConfig.language,
        model = job.config.transcriptionConfig.model,
        diarization = job.config.transcriptionConfig.diarization,
    )
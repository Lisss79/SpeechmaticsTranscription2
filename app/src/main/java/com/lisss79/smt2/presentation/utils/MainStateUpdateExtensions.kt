package com.lisss79.smt2.presentation.utils

import com.lisss79.smt2.data.store.TokensStore
import com.lisss79.smt2.presentation.mappers.updateWith
import com.lisss79.smt2.presentation.models.FileStatus
import com.lisss79.smt2.presentation.models.JobUiState
import com.lisss79.smt2.presentation.models.MainState
import com.lisss79.smt2.presentation.models.TranscriptDialogData
import com.lisss79.smt2sdk.domain.model.common.JobConfig
import com.lisss79.smt2sdk.domain.model.response.Job
import com.lisss79.smt2sdk.domain.model.response.JobStatus
import com.lisss79.smt2sdk.domain.result.Smt2Result

// Обновление конкретной задачи в списке
fun MainState.updateJob(jobId: String, transform: (JobUiState) -> JobUiState): MainState {
    val index = jobsState.indexOfFirst { it.jobId == jobId }
    if (index == -1) return this

    val updatedJobs = jobsState.toMutableList().apply {
        set(index, transform(this[index]))
    }
    return copy(jobsState = updatedJobs)
}

// Обновление списка задач
fun MainState.updateJobs(jobIds: List<String>, transform: (JobUiState) -> JobUiState): MainState {
    val indices = jobIds.map { jobId -> jobsState.indexOfFirst { it.jobId == jobId } }
    if (indices.any { it == -1 }) return this

    val updatedJobs = jobsState.toMutableList().apply {
        indices.forEach { index ->
            set(index, transform(this[index]))
        }
    }
    return copy(jobsState = updatedJobs)
}

fun MainState.deleteJob(jobId: String): MainState {
    return copy(jobsState = jobsState.filter { it.jobId != jobId })
}

fun MainState.replaceJob(jobId: String? = null, newJob: JobUiState): MainState {
    return if (jobId == null) {
        updateJob(newJob.jobId) { newJob }
    } else {
        updateJob(jobId) { newJob }
    }
}

fun MainState.replaceJobs(newJobs: List<JobUiState>): MainState {
    val jobMap = newJobs.associateBy { it.jobId }
    return copy(
        jobsState = jobsState.map { currentJob ->
            jobMap[currentJob.jobId] ?: currentJob
        }
    )
}

fun MainState.updateJobWithData(jobId: String, data: Job): MainState {
    return updateJob(jobId) { it.updateWith(data) }
}

fun MainState.updateJobWithSendingStatus(
    jobId: String,
    percent: Int,
): MainState {
    return updateJob(jobId) { jobUiState ->
        val fileInfo = jobUiState.fileStatus.info
        jobUiState.copy(
            fileStatus = FileStatus.Sending(percent = percent, info = fileInfo)
        )
    }
}

// Добавление задач в начало списка
fun MainState.addJobsAtStart(newJobs: List<JobUiState>): MainState {
    return copy(jobsState = newJobs + jobsState)
}

fun MainState.replaceRemoteJobs(newJobs: List<JobUiState>): MainState {
    val localJobs = jobsState.filter { it.isLocal() }
    return copy(jobsState = localJobs + newJobs)
}

// Пометить задачу как "в процессе"
fun MainState.markJobInProcess(jobId: String): MainState {
    return updateJob(jobId) { it.copy(inProcess = true) }
}

fun MainState.markJobsAsTranscriptLoading(jobIds: List<String>): MainState {
    return updateJobs(jobIds) { it.copy(isTranscriptLoading = true) }
}

fun MainState.markJobAsTranscriptLoading(jobId: String): MainState {
    return updateJob(jobId) { it.copy(isTranscriptLoading = true) }
}

fun MainState.toggleJobAsSelected(jobId: String, selected: Boolean? = null): MainState {
    return updateJob(jobId) { it.copy(isSelected = selected ?: it.isSelected.not()) }
}

fun MainState.selectAllJobs(selected: Boolean): MainState {
    return copy(
        jobsState = jobsState.map { it.copy(isSelected = selected) }
    )
}

// Снять пометку "в процессе"
fun MainState.unmarkJobInProcess(jobId: String): MainState {
    return updateJob(jobId) { it.copy(inProcess = false) }
}

fun MainState.unmarkJobAsTranscriptLoading(jobId: String): MainState {
    return updateJob(jobId) { it.copy(isTranscriptLoading = false) }
}

fun MainState.unmarkJobsAsTranscriptLoading(jobIds: List<String>): MainState {
    return updateJobs(jobIds) { it.copy(isTranscriptLoading = false) }
}

fun MainState.updateJobConfig(config: JobConfig): MainState {
    return with(config.transcriptionConfig) {
        this@updateJobConfig.copy(
            selectedLanguage = language,
            selectedModel = model,
            selectedDiarization = diarization
        )
    }
}

suspend fun MainState.updateTokens(tokensStore: TokensStore): MainState {
    return copy(
        activeToken = tokensStore.readActiveTokenName().orEmpty(),
        allTokens = tokensStore.readTokensNames(),
    )
}

fun MainState.markJobAsSent(jobId: String, newJobId: String): MainState {
    return updateJob(jobId) { job ->
        val info = job.fileStatus.info
        job.copy(
            jobId = newJobId,
            fileStatus = FileStatus.Sent(info),
            jobStatus = JobStatus.RUNNING,
        )
    }
}

fun MainState.markJobAsFailedToSent(jobId: String, error: Smt2Result.Error): MainState {
    return updateJob(jobId) { job ->
        val info = job.fileStatus.info
        val errorStatus = when {
            error.isInvalidAudio() -> FileStatus.WrongFormat(info)
            error.isFileNotFound() -> FileStatus.NotFound(info)
            else -> FileStatus.ErrorSending(info)
        }
        job.copy(
            fileStatus = errorStatus,
            jobStatus = JobStatus.UNKNOWN,
        )
    }
}

fun MainState.updateShowTranscriptDialog(jobId: String, transcript: String?): MainState {
    val fileName = getJobById(jobId)?.fileName?.toTxtName().orEmpty()
    return copy(
        showTranscript = transcript?.let {
            TranscriptDialogData(
                text = it,
                jobId = jobId,
                fileName = fileName,
            )
        }
    )
}
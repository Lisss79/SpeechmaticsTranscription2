package com.lisss79.smt2.presentation.utils

import android.net.Uri
import com.lisss79.smt2.presentation.models.JobFilter
import com.lisss79.smt2.presentation.models.JobUiState
import com.lisss79.smt2.presentation.models.MainState
import com.lisss79.smt2sdk.domain.model.response.JobStatus
import java.time.LocalDate

fun List<JobUiState>.filterJobs(filter: JobFilter): List<JobUiState> = when (filter) {
    JobFilter.TODAY -> filter {
        it.createdAt?.toLocalDate() == LocalDate.now() ||
                it.isLocal()
    }

    JobFilter.ALL -> this
}

fun MainState.getSelectedJobs() = jobsState.filter { it.isSelected }
fun MainState.getSelectedJobsIds() = getSelectedJobs().map { it.jobId }
fun MainState.getLocalJobsIds() = jobsState.filter { it.isLocal() }.map { it.jobId }
fun MainState.hasSelected() = jobsState.any { it.isSelected }
fun MainState.hasLocal() = jobsState.any { it.isLocal() }
fun MainState.hasLocalSelected(): Boolean {
    val selected = getSelectedJobs()
    return selected.all { it.isLocal() } && selected.isNotEmpty()
}

fun MainState.hasDoneSelected(): Boolean {
    val selected = getSelectedJobs()
    return selected.all { !it.isLocal() && it.jobStatus == JobStatus.DONE } && selected.isNotEmpty()
}

// Возвращает uri из списка uris, которые не содержатся в MainState
fun MainState.uniqueUris(uris: List<Uri>): List<Uri> {
    return buildList {
        uris.forEach { currentUri ->
            val contain = jobsState.any { it.fileStatus.info.uri == currentUri }
            if (!contain) add(currentUri)
        }
    }
}
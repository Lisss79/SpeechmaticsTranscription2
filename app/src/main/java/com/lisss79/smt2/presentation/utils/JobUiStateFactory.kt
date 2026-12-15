package com.lisss79.smt2.presentation.utils

import com.lisss79.smt2.presentation.models.FileStatus
import com.lisss79.smt2.presentation.models.JobUiState
import com.lisss79.smt2sdk.domain.model.info.AudioFileInfo
import java.util.UUID

object JobUiStateFactory {
    fun generateId() = UUID.randomUUID().toString().take(10)
    fun createFromFileInfo(id: String, info: AudioFileInfo): JobUiState {
        return JobUiState(
            elementId = id,
            jobId = id,
            fileName = info.displayName,
            createdAt = info.createdAt,
            duration = info.duration,
            fileStatus = FileStatus.Selected(info)
        )
    }

    fun createPlaceholder(id: String): JobUiState {
        return JobUiState(
            elementId = id,
            jobId = id,
            fileName = null,
            createdAt = null,
            duration = null,
            fileStatus = FileStatus.Processing
        )
    }
}
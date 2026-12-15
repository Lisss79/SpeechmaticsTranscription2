package com.lisss79.smt2.presentation.models

import android.net.Uri
import com.lisss79.smt2.presentation.views.JobElementAction
import com.lisss79.smt2sdk.domain.model.common.Diarization
import com.lisss79.smt2sdk.domain.model.common.LanguageType
import com.lisss79.smt2sdk.domain.model.common.Model

sealed interface MainEvent {
    data object Update : MainEvent
    data class OnFilesPicked(val uris: List<Uri>) : MainEvent
    data class SaveToFile(val jobId: String, val destinationUri: Uri) : MainEvent
    data class PutCurrentJobId(val jobId: String? = null) : MainEvent
    data class SaveToArchive(val destinationUri: Uri) : MainEvent
    data class ActionButtonClicked(val jobId: String, val action: JobElementAction) : MainEvent
    data class ChangeTokenDialogState(val state: TokenRequestDialogMode?) : MainEvent
    data class ChangeTranscriptDialogState(val state: TranscriptDialogData?) : MainEvent
    data class AddNewToken(val name: String, val token: String, val isActive: Boolean) : MainEvent
    data class SelectToken(val name: String) : MainEvent
    data class DeleteToken(val name: String) : MainEvent
    data class FilterChange(val filter: JobFilter) : MainEvent
    data class ChangeJobConfig(
        val language: LanguageType? = null,
        val model: Model? = null,
        val diarization: Diarization? = null,
    ) : MainEvent

    data class ChangeServerMode(val mockServer: Boolean) : MainEvent
    data object UnselectAll : MainEvent
    data object SendSelectedJobs : MainEvent
    data object SendUnsentJobs : MainEvent
    data object DeleteSelectedJobs : MainEvent
    data object DeleteUnsentJobs : MainEvent
}

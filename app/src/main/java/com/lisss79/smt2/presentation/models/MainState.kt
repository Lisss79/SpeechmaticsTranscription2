package com.lisss79.smt2.presentation.models

import android.content.Context
import com.lisss79.smt2.R
import com.lisss79.smt2.presentation.mappers.toUi
import com.lisss79.smt2sdk.domain.model.common.Diarization
import com.lisss79.smt2sdk.domain.model.common.LanguageType
import com.lisss79.smt2sdk.domain.model.common.Model
import com.lisss79.smt2sdk.domain.model.info.AudioFileInfo
import com.lisss79.smt2sdk.domain.model.response.JobStatus
import java.time.LocalDateTime
import kotlin.time.Duration

data class MainState(
    val version: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val filter: JobFilter = JobFilter.ALL,
    val showTokenRequest: TokenRequestDialogMode? = null,
    val showTranscript: TranscriptDialogData? = null,
    val jobsState: List<JobUiState> = listOf(),
    val activeToken: String = "",
    val allTokens: List<String> = listOf(),
    val selectedLanguage: LanguageType = LanguageType.RU,
    val selectedModel: Model = Model.STANDARD,
    val selectedDiarization: Diarization = Diarization.SPEAKER,
    val mockServer: Boolean = false,
    // Затемнение и неактивное состояние если нет
    val actualData: Boolean = true,
    // Текущий id работы для вызова лончера для сохранения файла
    val currentJobId: String? = null,
) {
    fun getJobById(id: String): JobUiState? {
        return jobsState.find { it.jobId == id }
    }

    fun getFileInfoById(id: String): AudioFileInfo? {
        return getJobById(id)?.fileStatus?.info
    }
}

data class JobUiState(
    val elementId: String,
    val jobId: String,
    val fileName: String?,
    val createdAt: LocalDateTime?,
    val duration: Duration?,
    val language: LanguageType? = null,
    val diarization: Diarization? = null,
    val model: Model? = null,
    val jobStatus: JobStatus = JobStatus.UNKNOWN,
    // Отображение шиммера при загрузке файла если FileStatus.Processing
    val fileStatus: FileStatus = FileStatus.Unknown,
    // Выбрана
    val isSelected: Boolean = false,
    // Отображение крутилки вместо кнопок (при загрузке файла)
    val inProcess: Boolean = false,
    // Отображение крутилки вместо кнопки "расшифровка" (при загрузке расшифровки)
    val isTranscriptLoading: Boolean = false,
) {
    fun displayStatus() = if (isLocal()) fileStatus.toUi()
    else jobStatus.toUi()

    fun isLocal() = jobStatus == JobStatus.UNKNOWN
}

sealed class TokenRequestDialogMode(open val authError: Boolean) {
    data class SelectToken(override val authError: Boolean) : TokenRequestDialogMode(authError)
    data class NewTokenOnly(override val authError: Boolean) : TokenRequestDialogMode(authError)
}

data class TranscriptDialogData(
    val text: String,
    val jobId: String,
    val fileName: String,
)

enum class JobFilter {
    TODAY, ALL;

    fun toName(context: Context) = context.getString(
        when (this) {
            TODAY -> R.string.filter_today
            ALL -> R.string.filter_all
        }
    )
}
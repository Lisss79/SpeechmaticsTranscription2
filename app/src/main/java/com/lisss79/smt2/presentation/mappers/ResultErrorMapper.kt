package com.lisss79.smt2.presentation.mappers

import com.lisss79.smt2.presentation.models.SnackbarEvent
import com.lisss79.smt2sdk.domain.result.Smt2Result

fun Smt2Result.Error.toSnackbarEvent(): SnackbarEvent {
    return when {
        isNoConnection() -> SnackbarEvent.NO_INTERNET_CONNECTION
        isServerNotResponse() -> SnackbarEvent.SERVER_NOT_RESPONSE
        isInternalServerError() -> SnackbarEvent.INTERNAL_SERVER_ERROR
        isJobNotFound() -> SnackbarEvent.JOB_NOT_FOUND
        isInvalidAudio() -> SnackbarEvent.INVALID_AUDIO_FORMAT
        isFileNotFound() -> SnackbarEvent.FILE_NOT_FOUND
        else -> SnackbarEvent.OTHER_ERROR
    }
}
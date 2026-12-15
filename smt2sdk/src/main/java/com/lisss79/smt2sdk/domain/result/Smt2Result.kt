package com.lisss79.smt2sdk.domain.result

import com.lisss79.smt2sdk.domain.result.DataErrorType.UNKNOWN
import com.lisss79.smt2sdk.domain.result.DataErrorType.entries
import java.net.HttpURLConnection

sealed class Smt2Result<out T> {
    data class Success<T>(val data: T) : Smt2Result<T>()

    sealed class Error(errorMessage: String) : Smt2Result<Nothing>() {
        data class DataError(
            val code: Int,
            val errorType: DataErrorType,
            val errorMessage: String,
        ) : Error(errorMessage)

        data class NetworkError(
            val errorType: NetworkErrorType,
            val errorMessage: String,
        ) : Error(errorMessage)

        data class FileError(
            val errorType: FileErrorType,
            val errorMessage: String,
        ) : Error(errorMessage)

        data class UnknownError(
            val errorMessage: String,
        ) : Error(errorMessage)

        fun isAuthError() = this is DataError && this.errorType == DataErrorType.UNAUTHORIZED
        fun isInternalServerError() =
            this is DataError && this.errorType == DataErrorType.INTERNAL_SERVER_ERROR

        fun isNoConnection() =
            this is NetworkError && this.errorType == NetworkErrorType.UNKNOWN_HOST

        fun isServerNotResponse() =
            this is NetworkError && this.errorType == NetworkErrorType.CONNECT_EXCEPTION

        fun isJobNotFound() = this is DataError && this.errorType == DataErrorType.JOB_NOT_FOUND
        fun isInvalidAudio() =
            this is DataError && this.errorType == DataErrorType.JOB_REJECTED_DUE_TO_INVALID_AUDIO

        fun isFileNotFound() = this is FileError && this.errorType == FileErrorType.FILE_NOT_FOUND
    }

    suspend fun ifSuccess(block: suspend (T) -> Unit): Smt2Result<T> {
        if (this is Success) block(this.data)
        return this
    }

    suspend fun ifError(block: suspend (Error) -> Unit): Smt2Result<T> {
        if (this is Error) block(this)
        return this
    }
}

enum class DataErrorType {
    UNAUTHORIZED,
    BAD_REQUEST,
    FORBIDDEN,
    JOB_NOT_FOUND,
    JOB_REJECTED,
    INTERNAL_SERVER_ERROR,
    JOB_REJECTED_DUE_TO_INVALID_AUDIO,
    UNKNOWN,
}

enum class NetworkErrorType {
    UNKNOWN_HOST,
    CONNECT_EXCEPTION,
    ERROR_WRITING,
    UNKNOWN,
}

enum class FileErrorType {
    FILE_NOT_FOUND,
    ERROR_READING_FILE,
    ERROR_WRITING_FILE,
    UNKNOWN,
}

fun String.toDataErrorType(code: Int): DataErrorType {
    val value = uppercase().replace(' ', '_')
    val dataErrorType = entries.find { it.name == value }
    return dataErrorType.takeIf { it != null } ?: code.toDataErrorType()
}

fun Int.toDataErrorType(): DataErrorType {
    return when (this) {
        HttpURLConnection.HTTP_UNAUTHORIZED -> DataErrorType.UNAUTHORIZED
        HttpURLConnection.HTTP_BAD_REQUEST -> DataErrorType.BAD_REQUEST
        HttpURLConnection.HTTP_INTERNAL_ERROR -> DataErrorType.INTERNAL_SERVER_ERROR
        HttpURLConnection.HTTP_FORBIDDEN -> DataErrorType.FORBIDDEN
        else -> UNKNOWN
    }
}
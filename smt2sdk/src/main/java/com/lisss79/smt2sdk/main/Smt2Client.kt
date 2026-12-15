package com.lisss79.smt2sdk.main

import android.content.Context
import android.net.Uri
import com.lisss79.smt2sdk.data.file.getAudioFileInfo
import com.lisss79.smt2sdk.data.mappers.toDto
import com.lisss79.smt2sdk.data.model.response.Domainable
import com.lisss79.smt2sdk.data.model.response.ErrorResponse
import com.lisss79.smt2sdk.data.network.ApiProvider
import com.lisss79.smt2sdk.data.network.FileReadException
import com.lisss79.smt2sdk.data.network.NetworkWriteException
import com.lisss79.smt2sdk.data.network.ProgressFileRequestBody
import com.lisss79.smt2sdk.domain.model.common.JobConfig
import com.lisss79.smt2sdk.domain.model.info.AudioFileInfo
import com.lisss79.smt2sdk.domain.model.response.GetTranscript
import com.lisss79.smt2sdk.domain.model.response.Job
import com.lisss79.smt2sdk.domain.result.FileErrorType
import com.lisss79.smt2sdk.domain.result.NetworkErrorType
import com.lisss79.smt2sdk.domain.result.Smt2Result
import com.lisss79.smt2sdk.domain.result.toDataErrorType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.FileNotFoundException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.EmptyCoroutineContext

private const val DATA_FILE_PART = "data_file"

class Smt2Client(
    val context: Context,
    val scope: CoroutineScope,
    token: String,
    mock: Boolean = false
) {
    companion object {
        fun createMock(context: Context, scope: CoroutineScope) = Smt2Client(
            context = context,
            scope = scope,
            token = "",
            mock = true,
        )

        fun createClient(context: Context, token: String) = Smt2Client(
            context = context,
            scope = CoroutineScope(EmptyCoroutineContext),
            token = token,
            mock = false,
        )
    }

    private val api = if (mock) ApiProvider.getTestApi(scope)
    else ApiProvider.getApi(token)

    suspend fun getJob(id: String): Smt2Result<Job> = apiCall {
        api.getJob(id)
    }

    suspend fun deleteJob(id: String): Smt2Result<Job> = apiCall {
        api.deleteJob(id)
    }

    suspend fun getAllJobs(): Smt2Result<List<Job>> = apiCall {
        api.getAllJobs()
    }

    suspend fun createTranscriptionJob(
        uri: Uri,
        config: JobConfig = JobConfig.default(),
        onProgress: ((Int) -> Unit)? = null,
    ): Smt2Result<String> {
        val streamProvider = { context.contentResolver.openInputStream(uri) }
        val fileInfo = getAudioFileInfo(context, uri)
        val configRequestBody = getConfigRequestBody(config)
        val filePart = prepareFilePart(
            streamProvider = streamProvider,
            fileInfo = fileInfo,
            onProgress = onProgress,
        )
        val result = apiCall {
            api.createTranscriptionJob(configRequestBody, filePart)
        }
        return result
    }

    suspend fun getTranscript(id: String): Smt2Result<GetTranscript> = apiCall {
        api.getTranscript(id)
    }

    private fun getConfigRequestBody(config: JobConfig): RequestBody {

        val contentType = "application/json".toMediaType()
        val configString = ApiProvider.getNetworkJson().encodeToString(config.toDto())
        val configRequestBody = configString.toRequestBody(contentType)
        return configRequestBody
    }

    private fun prepareFilePart(
        streamProvider: () -> InputStream?,
        fileInfo: AudioFileInfo,
        onProgress: ((Int) -> Unit)?,
    ): MultipartBody.Part {
        val mimeType = fileInfo.mimeType?.toMediaTypeOrNull()
        val fileBody = ProgressFileRequestBody(
            streamProvider = streamProvider,
            contentLength = fileInfo.size,
            contentType = mimeType,
            onProgress = onProgress,
        )
        return MultipartBody.Part.createFormData(
            name = DATA_FILE_PART,
            filename = fileInfo.displayName,
            body = fileBody
        )
    }
}

private suspend fun <T : Domainable<R>, R> apiCall(
    call: suspend () -> T,
): Smt2Result<R> {
    val result = withContext(Dispatchers.IO) {
        runCatching { call() }
    }
    return result
        .fold(
            onSuccess = {
                Smt2Result.Success(it.toDomain())
            },
            onFailure = {
                createError(it)
            }
        )
}

private fun createError(exception: Throwable): Smt2Result<Nothing> {
    return when (exception) {
        is HttpException -> {
            val errorBody = exception.response()?.errorBody()?.string().orEmpty()
            val code = exception.code()
            val errorResponse = if (code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                ErrorResponse.unauthorized()
            } else {
                runCatching { Json.decodeFromString<ErrorResponse>(errorBody) }.getOrNull()
                    ?: ErrorResponse.unknown(code)
            }
            val errorMessage = errorResponse.error
            Smt2Result.Error.DataError(
                code = code,
                errorType = errorMessage.toDataErrorType(code),
                errorMessage = errorResponse.detail ?: errorMessage
            )
        }

        is UnknownHostException -> {
            Smt2Result.Error.NetworkError(
                errorType = NetworkErrorType.UNKNOWN_HOST,
                errorMessage = exception.message.orEmpty(),
            )
        }

        is SocketTimeoutException -> {
            Smt2Result.Error.NetworkError(
                errorType = NetworkErrorType.CONNECT_EXCEPTION,
                errorMessage = exception.message.orEmpty(),
            )
        }

        is FileNotFoundException -> {
            Smt2Result.Error.FileError(
                errorType = FileErrorType.FILE_NOT_FOUND,
                errorMessage = exception.message.orEmpty(),
            )
        }

        is FileReadException -> {
            Smt2Result.Error.FileError(
                errorType = FileErrorType.ERROR_READING_FILE,
                errorMessage = exception.message.orEmpty(),
            )
        }

        is NetworkWriteException -> {
            Smt2Result.Error.NetworkError(
                errorType = NetworkErrorType.ERROR_WRITING,
                errorMessage = exception.message.orEmpty(),
            )
        }

        else -> {
            Smt2Result.Error.UnknownError(
                errorMessage = exception.message.orEmpty(),
            )
        }
    }
}
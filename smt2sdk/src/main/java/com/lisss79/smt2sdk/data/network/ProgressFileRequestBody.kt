package com.lisss79.smt2sdk.data.network

import okhttp3.MediaType
import okhttp3.RequestBody
import okio.Buffer
import okio.BufferedSink
import okio.source
import java.io.IOException
import java.io.InputStream
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class FileReadException(
    message: String,
    cause: Throwable? = null
) : IOException(message, cause)

class NetworkWriteException(
    message: String,
    cause: Throwable? = null
) : IOException(message, cause)

/**
 * RequestBody для файла с опциональным отслеживанием прогресса.
 *
 * @param streamProvider предоставляет поток для загрузки
 * @param contentLength длина файла в байтах
 * @param contentType MIME-тип файла
 * @param onProgress коллбэк с процентом (0..100). Может быть null — тогда прогресс не отслеживается.
 */
class ProgressFileRequestBody(
    private val streamProvider: () -> InputStream?,
    private val contentLength: Long? = null,
    private val contentType: MediaType? = null,
    private val onProgress: ((Int) -> Unit)? = null
) : RequestBody() {

    override fun contentType(): MediaType? = contentType

    override fun contentLength(): Long = contentLength ?: -1L

    override fun writeTo(sink: BufferedSink) {
        val totalBytes = contentLength()

        // Пустой файл — сразу 100%
        if (totalBytes == 0L) {
            onProgress?.invoke(100)
        }

        var bytesWritten = 0L
        var lastReportedPercent = -1

        val inputStream = streamProvider() ?: throw FileReadException("Can't open file")
        inputStream.source().use { source ->
            val buffer = Buffer()
            while (true) {
                val read = try {
                    source.read(buffer, 8192)
                } catch (e: IOException) {
                    throw FileReadException(
                        message = "Error reading file",
                        cause = e
                    )
                }
                if (read == -1L) break

                try {
                    sink.write(buffer, read)
                } catch (e: IOException) {
                    if (e is UnknownHostException || e is SocketTimeoutException) throw e
                    else {
                        throw NetworkWriteException(
                            message = "Error writing to network",
                            cause = e
                        )
                    }
                }
                bytesWritten += read

                // Считаем процент только если есть подписчик — экономим CPU
                if (onProgress != null) {
                    val currentPercent = ((bytesWritten * 100) / totalBytes).toInt()

                    if (currentPercent != lastReportedPercent) {
                        lastReportedPercent = currentPercent
                        onProgress.invoke(currentPercent)
                    }
                }
            }
        }

        // Гарантируем финальный 100%
        if (lastReportedPercent != 100) {
            onProgress?.invoke(100)
        }
    }
}
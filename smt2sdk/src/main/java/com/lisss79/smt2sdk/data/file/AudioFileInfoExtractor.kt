package com.lisss79.smt2sdk.data.file

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.lisss79.smt2sdk.domain.model.info.AudioFileInfo
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.time.Duration.Companion.seconds

fun getAudioFileInfo(context: Context, uri: Uri): AudioFileInfo {
    val contentResolver = context.contentResolver
    val mimeType = contentResolver.getType(uri)
    var displayName: String? = null
    var size: Long? = null
    var createdAtSeconds: Long? = null

    // Получаем имя и размер
    try {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                val createdIndex =
                    cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                if (nameIndex != -1 && !cursor.isNull(nameIndex)) {
                    displayName = cursor.getString(nameIndex)
                }

                if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                    size = cursor.getLong(sizeIndex)
                }

                if (createdIndex != -1 && !cursor.isNull(createdIndex)) {
                    createdAtSeconds = cursor.getLong(createdIndex)
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    // Получаем длительность (только для аудио/видео)
    val duration = if (mimeType?.startsWith("audio/") == true ||
        mimeType?.startsWith("video/") == true
    ) {
        getDurationSeconds(context, uri)?.seconds
    } else {
        null
    }

    return AudioFileInfo(
        uri = uri,
        displayName = displayName,
        mimeType = mimeType,
        size = size,
        createdAt = createdAtSeconds?.let {
            LocalDateTime.ofInstant(
                Instant.ofEpochMilli(it),
                ZoneId.systemDefault()
            )
        },
        duration = duration
    )
}

private fun getDurationSeconds(context: Context, uri: Uri): Long? {
    return try {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull()
            durationMs?.let { it / 1000 } // конвертируем миллисекунды в секунды
        } finally {
            retriever.release()
        }
    } catch (e: Exception) {
        null // Не удалось получить длительность
    }
}
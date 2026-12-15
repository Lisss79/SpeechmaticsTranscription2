package com.lisss79.smt2sdk.domain.model.info

import android.net.Uri
import java.time.LocalDateTime
import kotlin.time.Duration

data class AudioFileInfo(
    val uri: Uri,
    val displayName: String?,
    val mimeType: String?,
    val size: Long?,
    val createdAt: LocalDateTime?,
    val duration: Duration?,
) {
    companion object {
        val empty = AudioFileInfo(Uri.EMPTY, null, null, null, null, null)
    }
}
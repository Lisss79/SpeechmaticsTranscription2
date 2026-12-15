package com.lisss79.smt2.presentation.models

import com.lisss79.smt2sdk.domain.model.info.AudioFileInfo

sealed class FileStatus {
    abstract val info: AudioFileInfo

    data object Unknown : FileStatus() {
        override val info: AudioFileInfo = AudioFileInfo.empty
    }

    data class Selected(override val info: AudioFileInfo) : FileStatus()
    data class Sending(val percent: Int, override val info: AudioFileInfo) : FileStatus()
    data class ErrorSending(override val info: AudioFileInfo) : FileStatus()
    data class Sent(override val info: AudioFileInfo) : FileStatus()
    data class ErrorReading(override val info: AudioFileInfo) : FileStatus()
    data class NotFound(override val info: AudioFileInfo) : FileStatus()
    data class WrongFormat(override val info: AudioFileInfo) : FileStatus()

    data object Processing : FileStatus() {
        override val info: AudioFileInfo = AudioFileInfo.empty
    }
}
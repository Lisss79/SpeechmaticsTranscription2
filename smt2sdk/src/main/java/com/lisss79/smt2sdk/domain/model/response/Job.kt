package com.lisss79.smt2sdk.domain.model.response

import com.lisss79.smt2sdk.domain.model.common.JobConfig
import java.time.LocalDateTime
import kotlin.time.Duration

data class Job(
    val id: String,
    val status: JobStatus,
    val createdAt: LocalDateTime,
    val dataName: String,
    val duration: Duration,
    val config: JobConfig
)

enum class JobStatus {
    RUNNING, DONE, REJECTED, DELETED, EXPIRED, UNKNOWN;

    fun toText() = this.name.lowercase()

    companion object {
        fun fromText(text: String) = entries.find { it.toText() == text } ?: UNKNOWN
    }
}

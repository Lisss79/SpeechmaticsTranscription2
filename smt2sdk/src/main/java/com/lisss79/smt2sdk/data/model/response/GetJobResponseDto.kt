package com.lisss79.smt2sdk.data.model.response

import androidx.annotation.Keep
import com.lisss79.smt2sdk.data.mappers.toJob
import com.lisss79.smt2sdk.data.model.common.JobConfigDto
import com.lisss79.smt2sdk.domain.model.response.Job
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Keep
data class GetJobResponseDto(
    val job: JobDto
) : Domainable<Job> {
    override fun toDomain(): Job = this.toJob()
}

@Serializable
data class JobDto(
    val id: String,
    val status: String,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("data_name")
    val dataName: String,
    val duration: Int,
    val config: JobConfigDto
)
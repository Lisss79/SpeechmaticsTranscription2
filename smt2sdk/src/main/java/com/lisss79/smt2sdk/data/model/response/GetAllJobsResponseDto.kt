package com.lisss79.smt2sdk.data.model.response

import androidx.annotation.Keep
import com.lisss79.smt2sdk.data.mappers.toJobs
import com.lisss79.smt2sdk.domain.model.response.Job
import kotlinx.serialization.Serializable

@Serializable
@Keep
data class GetAllJobsResponseDto(
    val jobs: List<JobDto>
) : Domainable<List<Job>> {
    override fun toDomain(): List<Job> = this.toJobs()
}

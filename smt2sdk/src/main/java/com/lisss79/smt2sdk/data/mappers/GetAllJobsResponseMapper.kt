package com.lisss79.smt2sdk.data.mappers

import com.lisss79.smt2sdk.data.model.response.GetAllJobsResponseDto
import com.lisss79.smt2sdk.domain.model.response.Job

fun GetAllJobsResponseDto.toJobs(): List<Job> = this.jobs.map { it.toJob() }

fun List<Job>.toGetAllJobsResponseDto(): GetAllJobsResponseDto =
    GetAllJobsResponseDto(jobs = this.map { it.toJobDto() })
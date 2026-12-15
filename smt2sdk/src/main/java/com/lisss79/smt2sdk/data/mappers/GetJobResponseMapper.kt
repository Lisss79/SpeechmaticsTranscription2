package com.lisss79.smt2sdk.data.mappers

import com.lisss79.smt2sdk.data.model.response.GetJobResponseDto
import com.lisss79.smt2sdk.domain.model.response.Job

fun GetJobResponseDto.toJob(): Job = this.job.toJob()

fun Job.toGetJobResponseDto(): GetJobResponseDto = GetJobResponseDto(job = this.toJobDto())
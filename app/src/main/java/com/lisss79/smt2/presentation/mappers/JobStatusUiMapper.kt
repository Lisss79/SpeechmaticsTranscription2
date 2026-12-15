package com.lisss79.smt2.presentation.mappers

import com.lisss79.smt2sdk.domain.model.response.JobStatus

fun JobStatus.toUi() = when (this) {
    JobStatus.RUNNING -> "в обработке"
    JobStatus.DONE -> "выполнена"
    JobStatus.REJECTED -> "отклонена"
    JobStatus.DELETED -> "удалена"
    JobStatus.EXPIRED -> "удалена"
    JobStatus.UNKNOWN -> "неизвестно"
}
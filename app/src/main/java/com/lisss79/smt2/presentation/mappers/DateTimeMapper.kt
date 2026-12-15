package com.lisss79.smt2.presentation.mappers

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Duration

fun LocalDateTime.toUi(): String {
    val formatter = DateTimeFormatter
        .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
    val formatted = this.format(formatter)
    return formatted
}

fun Duration.toUi(): String {
    val formatted = this.toComponents { hours, minutes, seconds, _ ->
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
    return formatted
}
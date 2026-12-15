package com.lisss79.smt2sdk.data.mappers

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

fun String.toLocalDateTime(): LocalDateTime =
    Instant.parse(this)
        .atZone(ZoneOffset.UTC)
        .toLocalDateTime()

fun LocalDateTime.toIsoString(): String =
    this.atZone(ZoneOffset.UTC)
        .toInstant()
        .toString()
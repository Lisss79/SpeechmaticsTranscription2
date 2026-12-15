package com.lisss79.smt2.presentation.mappers

import com.lisss79.smt2.presentation.models.FileStatus

fun FileStatus.toUi() = when (this) {
    is FileStatus.ErrorReading -> "ошибка чтения"
    is FileStatus.NotFound -> "не найден"
    is FileStatus.Selected -> "выбран"
    is FileStatus.Sending -> "отправка"
    is FileStatus.Sent -> "отправлен"
    is FileStatus.Unknown -> "неизвестно"
    is FileStatus.WrongFormat -> "ошибка формата"
    is FileStatus.ErrorSending -> "ошибка отправки"
    is FileStatus.Processing -> "в обработке"
}
package com.lisss79.smt2.presentation.mappers

import android.content.Context
import com.lisss79.smt2.R
import com.lisss79.smt2sdk.domain.model.common.Diarization
import com.lisss79.smt2sdk.domain.model.common.LanguageType
import com.lisss79.smt2sdk.domain.model.common.Model

fun LanguageType.toDisplayName(context: Context) = context.getString(
    when (this) {
        LanguageType.RU -> R.string.language_ru
        LanguageType.EN -> R.string.language_en
    }
)

fun Model.toDisplayName(context: Context) = context.getString(
    when (this) {
        Model.STANDARD -> R.string.model_standard
        Model.ENHANCED -> R.string.model_enhanced
        Model.MELIA_1 -> R.string.model_melia_1
    }
)

fun Diarization.toDisplayName(context: Context) = context.getString(
    when (this) {
        Diarization.NONE -> R.string.diarization_none
        Diarization.SPEAKER -> R.string.diarization_speaker
        Diarization.CHANNEL -> R.string.diarization_channel
    }
)
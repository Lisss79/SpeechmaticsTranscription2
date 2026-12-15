package com.lisss79.smt2sdk.domain.model.common

data class JobConfig(
    val type: JobConfigType,
    val transcriptionConfig: TranscriptionConfig,
) {
    companion object {
        fun default() = Builder().build()
    }

    class Builder {
        private var jobConfigType = JobConfigType.TRANSCRIPTION
        private var language = LanguageType.RU
        private var model = Model.STANDARD
        private var diarization = Diarization.NONE

        fun build() = JobConfig(
            type = jobConfigType,
            transcriptionConfig = TranscriptionConfig(
                language = language,
                model = model,
                diarization = diarization,
            )
        )

        fun language(language: LanguageType): Builder {
            this.language = language
            return this
        }

        fun model(model: Model): Builder {
            this.model = model
            return this
        }

        fun diarization(diarization: Diarization): Builder {
            this.diarization = diarization
            return this
        }
    }
}

enum class JobConfigType {
    TRANSCRIPTION;

    fun toText() = this.name.lowercase()

    companion object {
        fun fromText(text: String) = entries.find { it.toText() == text } ?: TRANSCRIPTION
    }
}

data class TranscriptionConfig(
    val language: LanguageType,
    val model: Model,
    val diarization: Diarization,
)

enum class LanguageType {
    RU, EN;

    fun toText() = this.name.lowercase()

    companion object {
        fun fromText(text: String?) = LanguageType.entries.find { it.toText() == text } ?: RU
    }
}

enum class Model {
    STANDARD, ENHANCED, MELIA_1;

    fun toText() = this.name.lowercase().replace('_', '-')

    companion object {
        fun fromText(text: String?) = Model.entries.find { it.toText() == text } ?: STANDARD
    }
}

enum class Diarization {
    NONE, SPEAKER, CHANNEL;

    fun toText() = this.name.lowercase()

    companion object {
        fun fromText(text: String?) = Diarization.entries.find { it.toText() == text } ?: NONE
    }
}
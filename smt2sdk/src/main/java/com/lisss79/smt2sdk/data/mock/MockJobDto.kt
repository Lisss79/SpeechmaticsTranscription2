package com.lisss79.smt2sdk.data.mock

import com.lisss79.smt2sdk.data.model.common.JobConfigDto
import com.lisss79.smt2sdk.data.model.common.TranscriptionConfigDto
import com.lisss79.smt2sdk.data.model.response.JobDto

val mockJobs: List<JobDto> = listOf(
    JobDto(
        id = "job0",
        status = "running",
        createdAt = "2026-09-18T09:15:30Z",
        dataName = "meeting_audio_q3.wav",
        duration = 3600,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "en",
                model = "standard",
            ),
        )
    ),
    JobDto(
        id = "job1",
        status = "done",
        createdAt = "2026-09-17T14:20:00Z",
        dataName = "podcast_interview_ru.mp3",
        duration = 5400,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "ru",
                model = "standard",
            )
        )
    ),
    JobDto(
        id = "job2",
        status = "running",
        createdAt = "2026-09-18T10:30:00Z",
        dataName = "conference_call.wav",
        duration = 4800,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "en",
                model = "standard",
            )
        )
    ),
    JobDto(
        id = "job3",
        status = "rejected",
        createdAt = "2026-09-16T11:05:12Z",
        dataName = "corrupted_file.mp4",
        duration = 0,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "es",
                model = "melia-1",
            )
        )
    ),
    JobDto(
        id = "job4",
        status = "done",
        createdAt = "2026-09-15T09:00:00Z",
        dataName = "webinar_recording.mp3",
        duration = 6000,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "ru",
                model = "enhanced",
            )
        )
    ),
    JobDto(
        id = "job5",
        status = "running",
        createdAt = "2026-09-18T11:45:20Z",
        dataName = "live_stream_audio.wav",
        duration = 2400,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "en",
                model = "standard",
            )
        )
    ),
    JobDto(
        id = "job6",
        status = "expired",
        createdAt = "2026-07-20T08:45:00Z",
        dataName = "old_meeting.mp3",
        duration = 9000,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "fr",
                model = "standard",
            )
        )
    ),
    JobDto(
        id = "job7",
        status = "done",
        createdAt = "2026-09-14T17:30:00Z",
        dataName = "client_call_recording.ogg",
        duration = 1800,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "de",
                model = "standard",
            )
        )
    ),
    JobDto(
        id = "job8",
        status = "deleted",
        createdAt = "2026-09-05T13:10:30Z",
        dataName = "temp_recording.wav",
        duration = 300,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "de",
                model = "melia-1",
            )
        )
    ),
    JobDto(
        id = "job9",
        status = "running",
        createdAt = "2026-09-18T12:05:00Z",
        dataName = "team_brainstorm.wav",
        duration = 4200,
        config = JobConfigDto(
            type = "transcription",
            transcriptionConfig = TranscriptionConfigDto(
                language = "ru",
                model = "enhanced",
            )
        )
    )
)
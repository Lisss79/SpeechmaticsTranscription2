package com.lisss79.smt2sdk.data.api

import com.lisss79.smt2sdk.data.mappers.toDto
import com.lisss79.smt2sdk.data.mock.MockSink
import com.lisss79.smt2sdk.data.mock.mockJobs
import com.lisss79.smt2sdk.data.mock.toMockTranscriptDto
import com.lisss79.smt2sdk.data.model.response.CreateTranscriptionJobResponseDto
import com.lisss79.smt2sdk.data.model.response.GetAllJobsResponseDto
import com.lisss79.smt2sdk.data.model.response.GetJobResponseDto
import com.lisss79.smt2sdk.data.model.response.GetTranscriptDto
import com.lisss79.smt2sdk.data.model.response.JobDto
import com.lisss79.smt2sdk.data.network.ApiProvider
import com.lisss79.smt2sdk.domain.model.common.JobConfig
import com.lisss79.smt2sdk.domain.model.response.JobStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.buffer
import retrofit2.HttpException
import retrofit2.mock.BehaviorDelegate
import java.time.Instant
import java.util.UUID
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

private const val INITIAL_UPDATE_DELAY = 30_000
private const val DELAY_BEFORE_NEXT = 5_000
private const val GET_TRANSCRIPT_DELAY = 2_000


class MockSmt2Api(
    val delegate: BehaviorDelegate<Smt2Api>,
) : Smt2Api {
    private val currentMockJobs = mockJobs.toMutableList()

    fun updateStatuses(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            delay(INITIAL_UPDATE_DELAY.milliseconds)
            while (true) {
                val runningJobs = currentMockJobs.filter { it.status == JobStatus.RUNNING.toText() }
                if (runningJobs.isNotEmpty()) {
                    val randomJob = runningJobs.random()
                    val index = currentMockJobs.indexOf(randomJob)
                    currentMockJobs[index] = randomJob.copy(status = JobStatus.DONE.toText())
                }
                delay(DELAY_BEFORE_NEXT.milliseconds)
            }
        }
    }

    override suspend fun getJob(id: String): GetJobResponseDto {
        val mockData = currentMockJobs.find { it.id == id }
        if (mockData != null) {
            return delegate.returningResponse(GetJobResponseDto(mockData)).getJob(id)
        } else {
            val errorResponse = ApiProvider.createErrorResponse<GetJobResponseDto>(
                code = 404,
                error = "Job not found"
            )
            throw HttpException(errorResponse)
        }
    }

    override suspend fun deleteJob(id: String): GetJobResponseDto {
        val mockData = currentMockJobs.find { it.id == id }
        if (mockData != null) {
            val newMockData = mockData.copy(status = JobStatus.DELETED.toText())
            val index = currentMockJobs.indexOf(mockData)
            currentMockJobs[index] = newMockData
            return delegate.returningResponse(GetJobResponseDto(newMockData)).deleteJob(id)
        } else {
            val errorResponse = ApiProvider.createErrorResponse<GetJobResponseDto>(
                code = 404,
                error = "Job not found"
            )
            throw HttpException(errorResponse)
        }
    }

    override suspend fun getAllJobs(): GetAllJobsResponseDto {
        val mockData = GetAllJobsResponseDto(currentMockJobs)
        return delegate.returningResponse(mockData).getAllJobs()
    }

    override suspend fun createTranscriptionJob(
        config: RequestBody,
        dataFile: MultipartBody.Part
    ): CreateTranscriptionJobResponseDto {
        // Логируем конфиг работы
        val buffer = okio.Buffer()
        config.writeTo(buffer)
        val jobConfig = buffer.readUtf8()
        println(jobConfig)

        // Создаем мок-ответ
        val jobId = UUID.randomUUID().toString().take(8)
        val mockData = CreateTranscriptionJobResponseDto(jobId)

        // Имитируем длительную отправку
        val mockBufferedSink = MockSink().buffer()
        dataFile.body.writeTo(mockBufferedSink)

        // Создаем экземпляр новой мок-работы на сервере
        val dataName = dataFile.headers?.value(0)
            ?.substringAfter("filename=\"")?.substringBefore('\"').orEmpty()
        val newJob = JobDto(
            id = jobId,
            status = JobStatus.RUNNING.toText(),
            createdAt = Instant.now().toString(),
            dataName = dataName,
            duration = Random.nextInt(10, 5000),
            config = JobConfig.default().toDto(),
        )
        currentMockJobs.add(0, newJob)
        val errorResponse = ApiProvider.createErrorResponse<GetTranscriptDto>(
            code = 500,
            error = "TestError"
        )
        //throw HttpException(errorResponse)
        return delegate.returningResponse(mockData).createTranscriptionJob(config, dataFile)
    }

    override suspend fun getTranscript(id: String): GetTranscriptDto {
        val mockJob = currentMockJobs.find { it.id == id }
        delay(GET_TRANSCRIPT_DELAY.milliseconds)
        if (mockJob != null) {
            val text = "Привет! Это тестовая расшифровка для работы " +
                    "№${currentMockJobs.indexOf(mockJob)} c id=${mockJob.id}\n" +
                    "Имя файла - ${mockJob.dataName}"
            val mockData = text.toMockTranscriptDto(
                jobId = mockJob.id,
                dataName = mockJob.dataName,
            )
            return delegate.returningResponse(mockData).getTranscript(id)
        } else {
            val errorResponse = ApiProvider.createErrorResponse<GetTranscriptDto>(
                code = 404,
                error = "Job not found"
            )
            throw HttpException(errorResponse)
        }
    }
}
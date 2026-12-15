package com.lisss79.smt2sdk.main

import com.lisss79.smt2sdk.domain.model.response.Job
import com.lisss79.smt2sdk.domain.model.response.JobStatus
import com.lisss79.smt2sdk.domain.result.Smt2Result
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.milliseconds

private const val INITIAL_POLL_INTERVAL = 2_000L
private const val MAX_POLL_INTERVAL = 30_000L
private const val EMPTY_POLL_INTERVAL = 2_000L
private const val LOG = false

class Smt2StatusesPollClient(
    val baseClient: Smt2Client
) {
    private val jobsStatuses = ConcurrentHashMap<String, JobStatusWithInterval>()
    private val activeJobsList = ConcurrentHashMap.newKeySet<String>()

    fun addToList(id: String) {
        if (!jobsStatuses.contains(id)) {
            jobsStatuses[id] = JobStatusWithInterval()
        }
    }

    fun addToList(ids: List<String>) {
        ids.forEach { addToList(it) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun startPoll(): Flow<Pair<String, Job>> {
        val semaphore = Semaphore(5)
        var index = 0
        var entriesList = jobsStatuses.entries.toList()
        return channelFlow {
            while (true) {
                if (entriesList.isEmpty()) {
                    if (LOG) println("================== empty list ================")
                    delay(EMPTY_POLL_INTERVAL.milliseconds)
                }
                val currentValue = entriesList.getOrNull(index)
                if (currentValue != null) {
                    if (activeJobsList.add(currentValue.key)) {
                        if (LOG) println("================== enqueue: ${currentValue.key} ================")
                        launch {
                            this@channelFlow.processJob(
                                id = currentValue.key,
                                jobData = currentValue.value,
                                semaphore = semaphore,
                            )
                        }
                    }
                    index++
                } else {
                    entriesList = jobsStatuses.entries.toList().filter {
                        !activeJobsList.contains(it.key)
                    }
                    index = 0
                }
            }
        }
    }

    private suspend fun ProducerScope<Pair<String, Job>>.processJob(
        id: String,
        jobData: JobStatusWithInterval,
        semaphore: Semaphore,
    ) {
        val interval = jobData.interval
        val newJobState = semaphore.withPermit {
            if (LOG) println("start job: $id")
            (baseClient.getJob(id) as? Smt2Result.Success)?.data
        }
        val newStatus = newJobState?.status
        if (newStatus == null) if (LOG) println("job not found")
        if (newStatus == null || newStatus == JobStatus.RUNNING) {
            val newInterval = (interval * 2).coerceAtMost(MAX_POLL_INTERVAL)
            jobsStatuses.replace(
                id, JobStatusWithInterval(
                    status = newStatus ?: jobData.status,
                    interval = newInterval
                )
            )
            if (LOG) println("job hasn't finished: $id")
        } else {
            jobsStatuses.remove(id)
            if (LOG) println("end job: $id")
        }
        if (newStatus != null) this.send(id to newJobState)
        delay(interval.milliseconds)
        activeJobsList.remove(id)
    }

    private data class JobStatusWithInterval(
        val status: JobStatus = JobStatus.RUNNING,
        val interval: Long = INITIAL_POLL_INTERVAL,
    )
}
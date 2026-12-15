package com.lisss79.smt2sdk.data.network

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.time.Duration.Companion.milliseconds

interface ServerAvailabilityChecker {
    /**
     * Холодный Flow, который эмитит true/false при изменении доступности сервера.
     * Проверки идут только пока Flow собирается (есть подписчик).
     */
    fun checkAvailability(): Flow<Boolean>
    suspend fun onceCheckAvailability(): Boolean
}

class ServerAvailabilityCheckerImpl(
    private val serverUrl: String,
    private val checkIntervalMs: Long = 10_000L,
    private val timeoutMs: Int = 3_000,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ServerAvailabilityChecker {

    override fun checkAvailability(): Flow<Boolean> = flow {
        var lastStatus: Boolean? = null

        while (currentCoroutineContext().isActive) {
            val currentStatus = performCheck()

            // Эмитим только при изменении — не дёргаем UI лишний раз
            if (currentStatus != lastStatus) {
                lastStatus = currentStatus
                emit(currentStatus)
            }

            delay(checkIntervalMs.milliseconds)
        }
    }

    override suspend fun onceCheckAvailability() = performCheck()

    private suspend fun performCheck(): Boolean = try {
        val connection = withContext(ioDispatcher) {
            URL(serverUrl).openConnection()
        } as HttpURLConnection
        connection.connectTimeout = timeoutMs
        connection.readTimeout = timeoutMs
        connection.requestMethod = "HEAD"
        connection.responseCode == 200
    } catch (e: Exception) {
        false
    }
}
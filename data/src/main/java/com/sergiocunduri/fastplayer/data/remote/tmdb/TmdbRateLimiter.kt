package com.sergiocunduri.fastplayer.data.remote.tmdb

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.Response

private const val MIN_REQUEST_INTERVAL_MS = 35L
private const val DEFAULT_RETRY_AFTER_MS = 2_000L
private const val MAX_RETRY_AFTER_MS = 30_000L

/**
 * Enforces TMDB request pacing (~28 req/s) and handles HTTP 429 Retry-After backoff
 * so catalog/detail enrichment never exhausts TMDB rate limits.
 */
@Singleton
class TmdbRateLimiter @Inject constructor() {
    private val mutex = Mutex()
    private var nextAllowedAtMs = 0L

    suspend fun <T> execute(call: suspend () -> Response<T>): Response<T>? {
        repeat(2) { attempt ->
            awaitSlot()
            val response = call()
            if (response.code() != 429) {
                return response
            }
            val retryAfterSeconds = response.headers()["Retry-After"]?.toLongOrNull()
            val waitMs = ((retryAfterSeconds ?: 0L) * 1_000L)
                .coerceAtLeast(DEFAULT_RETRY_AFTER_MS shl attempt)
                .coerceAtMost(MAX_RETRY_AFTER_MS)
            markCooldown(waitMs)
        }
        return null
    }

    private suspend fun awaitSlot() {
        val delayMs = mutex.withLock {
            val now = System.currentTimeMillis()
            val wait = (nextAllowedAtMs - now).coerceAtLeast(0L)
            nextAllowedAtMs = maxOf(now, nextAllowedAtMs) + MIN_REQUEST_INTERVAL_MS
            wait
        }
        if (delayMs > 0L) delay(delayMs)
    }

    private suspend fun markCooldown(waitMs: Long) {
        mutex.withLock {
            val target = System.currentTimeMillis() + waitMs
            if (target > nextAllowedAtMs) {
                nextAllowedAtMs = target
            }
        }
    }
}

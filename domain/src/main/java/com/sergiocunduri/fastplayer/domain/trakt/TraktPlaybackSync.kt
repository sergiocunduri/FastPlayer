package com.sergiocunduri.fastplayer.domain.trakt

data class TraktPlaybackProgressEntry(
    val media: TraktMediaIdentity,
    val progressPercent: Double,
    val pausedAtMs: Long,
    val playbackId: Long = 0L,
)

sealed interface TraktPlaybackProgressResult {
    data class Success(val entries: List<TraktPlaybackProgressEntry>) : TraktPlaybackProgressResult
    data object Disconnected : TraktPlaybackProgressResult
    data object Failed : TraktPlaybackProgressResult
}

interface TraktPlaybackProgressSource {
    suspend fun playbackProgress(): TraktPlaybackProgressResult
    suspend fun removePlayback(media: TraktMediaIdentity): Boolean = false
}

interface TraktPlaybackSync {
    /** Pulls remote /sync/playback progress and merges newer positions locally. Returns updated item count. */
    suspend fun sync(): Int
    suspend fun removePlayback(history: com.sergiocunduri.fastplayer.domain.model.PlaybackHistory) {}
}

interface TraktOfflineMutationScheduler {
    suspend fun enqueueScrobble(event: TraktScrobbleEvent)
}

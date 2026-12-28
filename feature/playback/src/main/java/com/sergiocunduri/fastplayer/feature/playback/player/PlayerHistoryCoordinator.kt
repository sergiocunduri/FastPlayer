package com.sergiocunduri.fastplayer.feature.playback.player

import com.sergiocunduri.fastplayer.feature.playback.api.PlaybackSurfaceRefreshPort
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.PlaybackHistory
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.model.stremio.StremioPlaybackHistory
import com.sergiocunduri.fastplayer.domain.repository.PlaybackHistoryRepository
import com.sergiocunduri.fastplayer.domain.repository.StremioPlaybackHistoryRepository
import com.sergiocunduri.fastplayer.domain.usecase.MarkAsWatched
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Keeps player history reads and writes behind one feature-scoped boundary. */
class PlayerHistoryCoordinator @Inject constructor(
    private val repository: PlaybackHistoryRepository,
    private val stremioRepository: StremioPlaybackHistoryRepository,
    private val playbackSurfaceRefreshPort: PlaybackSurfaceRefreshPort,
    private val markAsWatched: MarkAsWatched
) {
    internal fun sampleLiveUsage(sample: com.sergiocunduri.fastplayer.domain.model.LiveWatchSample) = repository.sampleLiveUsage(sample)

    internal fun recentlyWatchedByProvider(providerId: Long, limit: Int): Flow<List<PlaybackHistory>> =
        repository.getRecentlyWatchedByProvider(providerId, limit)

    internal suspend fun getPlaybackHistory(
        contentId: Long,
        contentType: ContentType,
        providerId: Long,
        seriesId: Long?,
        seasonNumber: Int?,
        episodeNumber: Int?
    ): PlaybackHistory? = repository.getPlaybackHistory(
        contentId = contentId,
        contentType = contentType,
        providerId = providerId,
        seriesId = seriesId,
        seasonNumber = seasonNumber,
        episodeNumber = episodeNumber
    )

    internal suspend fun recordPlayback(history: PlaybackHistory): Result<Unit> =
        repository.recordPlayback(history)

    internal suspend fun markAsWatched(history: PlaybackHistory): Result<Unit> =
        markAsWatched.invoke(history)

    internal suspend fun updateResumePosition(history: PlaybackHistory): Result<Unit> =
        repository.updateResumePosition(history)

    internal suspend fun updateWatchNextProgress(history: PlaybackHistory) {
        playbackSurfaceRefreshPort.updateWatchNextProgress(history)
    }

    internal suspend fun flushPendingProgress(): Result<Unit> =
        repository.flushPendingProgress()

    internal suspend fun getStremioPlaybackHistory(contentKey: String): StremioPlaybackHistory? =
        stremioRepository.get(contentKey)

    internal suspend fun saveStremioPlaybackHistory(history: StremioPlaybackHistory): Result<Unit> =
        stremioRepository.save(history)

    internal suspend fun refreshPlaybackSurfaces() {
        playbackSurfaceRefreshPort.refreshWatchNext()
        playbackSurfaceRefreshPort.refreshRecommendations()
    }
}

package com.sergiocunduri.fastplayer.domain.usecase

import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.PlaybackHistory
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.repository.PlaybackHistoryRepository
import com.sergiocunduri.fastplayer.domain.util.isPlaybackComplete
import javax.inject.Inject

class MarkAsWatched @Inject constructor(
    private val playbackHistoryRepository: PlaybackHistoryRepository
) {
    suspend operator fun invoke(history: PlaybackHistory): Result<Unit> {
        val normalizedHistory = if (
            history.contentType != ContentType.LIVE &&
            isPlaybackComplete(history.resumePositionMs, history.totalDurationMs)
        ) {
            history.copy(
                resumePositionMs = history.totalDurationMs.coerceAtLeast(history.resumePositionMs),
                lastWatchedAt = System.currentTimeMillis()
            )
        } else {
            history
        }
        return playbackHistoryRepository.markAsWatched(normalizedHistory)
    }
}
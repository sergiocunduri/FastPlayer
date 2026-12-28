package com.sergiocunduri.fastplayer.data.trakt

import com.sergiocunduri.fastplayer.data.local.dao.EpisodeDao
import com.sergiocunduri.fastplayer.data.local.dao.MovieDao
import com.sergiocunduri.fastplayer.data.local.dao.SeriesDao
import com.sergiocunduri.fastplayer.data.mapper.toDomain
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.PlaybackHistory
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.model.titleOrCode
import com.sergiocunduri.fastplayer.domain.repository.PlaybackHistoryRepository
import com.sergiocunduri.fastplayer.domain.trakt.TraktAccount
import com.sergiocunduri.fastplayer.domain.trakt.TraktMediaIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktMediaIdentityResolver
import com.sergiocunduri.fastplayer.domain.trakt.TraktPlaybackProgressResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktPlaybackProgressSource
import com.sergiocunduri.fastplayer.domain.trakt.TraktPlaybackSync
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class TraktPlaybackSyncService @Inject constructor(
    private val account: TraktAccount,
    private val source: TraktPlaybackProgressSource,
    private val movies: MovieDao,
    private val series: SeriesDao,
    private val episodes: EpisodeDao,
    private val history: PlaybackHistoryRepository,
) : TraktPlaybackSync {
    private val mutex = Mutex()

    override suspend fun sync(): Int = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                if (history.isIncognitoModeEnabled()) return@withLock 0
                if (!account.state.value.connected) return@withLock 0

                val result = source.playbackProgress()
                val entries = (result as? TraktPlaybackProgressResult.Success)?.entries ?: return@withLock 0
                if (entries.isEmpty()) return@withLock 0

                val movieIds = entries.mapNotNull { (it.media as? TraktMediaIdentity.MovieId)?.tmdbId }.distinct()
                val showIds = entries.mapNotNull { (it.media as? TraktMediaIdentity.EpisodeId)?.showTmdbId }.distinct()
                val movieRows = movieIds.chunked(400).flatMap { movies.getByTmdbIdsSync(it) }.groupBy { it.tmdbId }
                val showRows = showIds.chunked(400).flatMap { series.getByTmdbIdsSync(it) }.map { it.toDomain() }.groupBy { it.tmdbId }
                val episodeCache = mutableMapOf<Long, List<com.sergiocunduri.fastplayer.domain.model.Episode>>()

                var updated = 0
                for (entry in entries) {
                    if (entry.progressPercent !in 1.0..95.0) continue
                    when (val media = entry.media) {
                        is TraktMediaIdentity.MovieId -> {
                            for (row in movieRows[media.tmdbId].orEmpty()) {
                                val movie = row.toDomain()
                                val totalMs = movie.durationSeconds.toLong() * 1_000L
                                if (totalMs <= 0L) continue
                                if (entry.pausedAtMs > 0L && entry.pausedAtMs <= movie.lastWatchedAt) continue
                                val resumeMs = (totalMs * (entry.progressPercent / 100.0)).toLong().coerceIn(5_000L, totalMs - 1_000L)
                                val snapshot = PlaybackHistory(
                                    contentId = movie.id,
                                    contentType = ContentType.MOVIE,
                                    providerId = movie.providerId,
                                    title = movie.name,
                                    posterUrl = movie.posterUrl,
                                    streamUrl = movie.streamUrl,
                                    totalDurationMs = totalMs,
                                    resumePositionMs = resumeMs,
                                    lastWatchedAt = entry.pausedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis(),
                                )
                                if (history.updateResumePosition(snapshot) is Result.Success) updated++
                            }
                        }

                        is TraktMediaIdentity.EpisodeId -> {
                            for (show in showRows[media.showTmdbId].orEmpty()) {
                                val localEpisodes = episodeCache[show.id] ?: episodes.getEntitiesBySeriesSync(show.id)
                                    .map { it.toDomain() }.also { episodeCache[show.id] = it }
                                val matched = localEpisodes.filter { TraktMediaIdentityResolver.episode(show, it) == media }
                                for (ep in matched) {
                                    val totalMs = ep.durationSeconds.toLong() * 1_000L
                                    if (totalMs <= 0L) continue
                                    if (entry.pausedAtMs > 0L && entry.pausedAtMs <= ep.lastWatchedAt) continue
                                    val resumeMs = (totalMs * (entry.progressPercent / 100.0)).toLong().coerceIn(5_000L, totalMs - 1_000L)
                                    val snapshot = PlaybackHistory(
                                        contentId = ep.id,
                                        contentType = ContentType.SERIES_EPISODE,
                                        providerId = ep.providerId,
                                        title = "${show.name} - ${ep.titleOrCode()}",
                                        posterUrl = ep.coverUrl ?: show.posterUrl,
                                        streamUrl = ep.streamUrl,
                                        totalDurationMs = totalMs,
                                        seriesId = show.id,
                                        seasonNumber = ep.seasonNumber,
                                        episodeNumber = ep.episodeNumber,
                                        resumePositionMs = resumeMs,
                                        lastWatchedAt = entry.pausedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis(),
                                    )
                                    if (history.updateResumePosition(snapshot) is Result.Success) updated++
                                }
                            }
                        }
                    }
                }
                updated
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                0
            }
        }
    }

    override suspend fun removePlayback(history: PlaybackHistory) = withContext(Dispatchers.IO) {
        if (!account.state.value.connected) return@withContext
        try {
            val identity: TraktMediaIdentity = when (history.contentType) {
                ContentType.MOVIE -> {
                    val row = movies.getByIdsSync(listOf(history.contentId)).firstOrNull() ?: return@withContext
                    val tmdbId = row.tmdbId?.takeIf { it > 0L } ?: return@withContext
                    TraktMediaIdentity.MovieId(tmdbId)
                }
                ContentType.SERIES_EPISODE -> {
                    val seriesId = history.seriesId?.takeIf { it > 0L } ?: return@withContext
                    val season = history.seasonNumber ?: return@withContext
                    val number = history.episodeNumber ?: return@withContext
                    val showRow = series.getByIdsSync(listOf(seriesId)).firstOrNull() ?: return@withContext
                    val showTmdbId = showRow.tmdbId?.takeIf { it > 0L } ?: return@withContext
                    TraktMediaIdentity.EpisodeId(showTmdbId, season, number)
                }
                else -> return@withContext
            }
            source.removePlayback(identity)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
        }
        Unit
    }
}

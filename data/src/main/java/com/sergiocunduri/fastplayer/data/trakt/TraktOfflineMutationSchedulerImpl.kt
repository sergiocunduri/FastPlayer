package com.sergiocunduri.fastplayer.data.trakt

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.sergiocunduri.fastplayer.data.local.dao.TraktPendingMutationDao
import com.sergiocunduri.fastplayer.data.local.entity.TraktPendingMutationEntity
import com.sergiocunduri.fastplayer.domain.trakt.TraktMediaIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktOfflineMutationScheduler
import com.sergiocunduri.fastplayer.domain.trakt.TraktScrobbleEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TRAKT_MUTATION_WORK_NAME = "trakt_pending_mutations_sync"

@Singleton
class TraktOfflineMutationSchedulerImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dao: TraktPendingMutationDao,
) : TraktOfflineMutationScheduler {

    override suspend fun enqueueScrobble(event: TraktScrobbleEvent) = withContext(Dispatchers.IO) {
        val (mediaType, tmdbId, season, episode) = when (val media = event.media) {
            is TraktMediaIdentity.MovieId -> Quad("MOVIE", media.tmdbId, 0, 0)
            is TraktMediaIdentity.EpisodeId -> Quad("EPISODE", media.showTmdbId, media.season, media.number)
        }
        // Keep only the latest pending progress for the same media item so offline replays are clean.
        dao.deleteForMedia(mediaType, tmdbId, season, episode)
        dao.insert(
            TraktPendingMutationEntity(
                mediaType = mediaType,
                tmdbId = tmdbId,
                season = season,
                episode = episode,
                action = event.action.name,
                progress = event.progress,
                createdAtMs = System.currentTimeMillis(),
            )
        )
        val request = OneTimeWorkRequestBuilder<TraktMutationWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            TRAKT_MUTATION_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
        Unit
    }

    private data class Quad(val mediaType: String, val tmdbId: Long, val season: Int, val episode: Int)
}

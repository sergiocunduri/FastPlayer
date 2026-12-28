package com.sergiocunduri.fastplayer.data.trakt

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sergiocunduri.fastplayer.data.local.dao.TraktPendingMutationDao
import com.sergiocunduri.fastplayer.domain.trakt.TraktMediaIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktScrobbleAction
import com.sergiocunduri.fastplayer.domain.trakt.TraktScrobbleEvent
import com.sergiocunduri.fastplayer.domain.trakt.TraktScrobbleOutcome
import com.sergiocunduri.fastplayer.domain.trakt.TraktScrobbler
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

private const val MAX_ATTEMPTS = 10
private const val STALE_MUTATION_MAX_AGE_MS = 14L * 24 * 60 * 60 * 1_000L

@HiltWorker
class TraktMutationWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val dao: TraktPendingMutationDao,
    private val scrobbler: TraktScrobbler,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val now = System.currentTimeMillis()
        dao.deleteOlderThan(now - STALE_MUTATION_MAX_AGE_MS)
        val pending = dao.getPending()
        if (pending.isEmpty()) return Result.success()

        var shouldRetry = false
        for (item in pending) {
            if (item.attemptCount >= MAX_ATTEMPTS) {
                dao.deleteById(item.id)
                continue
            }
            val identity = when (item.mediaType) {
                "MOVIE" -> TraktMediaIdentity.MovieId(item.tmdbId)
                "EPISODE" -> TraktMediaIdentity.EpisodeId(item.tmdbId, item.season, item.episode)
                else -> {
                    dao.deleteById(item.id)
                    continue
                }
            }
            val action = runCatching { TraktScrobbleAction.valueOf(item.action) }.getOrNull()
            if (action == null) {
                dao.deleteById(item.id)
                continue
            }
            val outcome = scrobbler.send(
                TraktScrobbleEvent(
                    media = identity,
                    action = action,
                    progress = item.progress.coerceIn(0.0, 100.0),
                )
            )
            when (outcome) {
                TraktScrobbleOutcome.SENT,
                TraktScrobbleOutcome.UNMATCHED,
                TraktScrobbleOutcome.DUPLICATE -> dao.deleteById(item.id)

                TraktScrobbleOutcome.DISCONNECTED -> return Result.success()

                TraktScrobbleOutcome.FAILED -> {
                    dao.markFailed(item.id, "Trakt scrobble failed")
                    shouldRetry = true
                }
            }
        }
        return if (shouldRetry) Result.retry() else Result.success()
    }
}

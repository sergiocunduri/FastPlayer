package com.sergiocunduri.fastplayer.data.trakt

import com.sergiocunduri.fastplayer.domain.repository.PlaybackHistoryRepository
import com.sergiocunduri.fastplayer.domain.trakt.TraktAccount
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteActionResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteFailure
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteWriteResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavorites
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoritesSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps Trakt favorites writes scoped to the account that initiated the action. */
@Singleton
class TraktFavoritesService @Inject constructor(
    private val account: TraktAccount,
    private val source: TraktFavoritesSource,
    private val history: PlaybackHistoryRepository,
) : TraktFavorites {
    private val mutex = Mutex()

    override suspend fun setFavorited(
        identity: TraktFavoriteIdentity,
        favorited: Boolean,
    ): TraktFavoriteActionResult = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                if (history.isIncognitoModeEnabled()) return@withLock failure(TraktFavoriteFailure.INCOGNITO)
                if (!account.state.value.connected) account.load()
                val owner = account.state.value.username?.takeIf { account.state.value.connected }
                    ?: return@withLock failure(TraktFavoriteFailure.DISCONNECTED)

                when (source.setFavorited(identity, favorited)) {
                    TraktFavoriteWriteResult.Success -> {
                        if (!account.state.value.connected || account.state.value.username != owner) {
                            failure(TraktFavoriteFailure.ACCOUNT_CHANGED)
                        } else if (history.isIncognitoModeEnabled()) {
                            failure(TraktFavoriteFailure.INCOGNITO)
                        } else {
                            TraktFavoriteActionResult.Success
                        }
                    }
                    TraktFavoriteWriteResult.Disconnected -> failure(TraktFavoriteFailure.DISCONNECTED)
                    TraktFavoriteWriteResult.Failed -> failure(TraktFavoriteFailure.REQUEST_FAILED)
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                failure(TraktFavoriteFailure.REQUEST_FAILED)
            }
        }
    }

    private fun failure(reason: TraktFavoriteFailure) = TraktFavoriteActionResult.Failure(reason)
}

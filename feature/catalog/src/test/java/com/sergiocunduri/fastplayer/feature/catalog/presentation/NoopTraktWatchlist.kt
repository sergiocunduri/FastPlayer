package com.sergiocunduri.fastplayer.feature.catalog.presentation

import com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlist
import com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistActionResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistFailure
import com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistRefreshResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class NoopTraktWatchlist : TraktWatchlist {
    private val mutableState = MutableStateFlow(TraktWatchlistState())
    override val state = mutableState.asStateFlow()
    override suspend fun refresh(force: Boolean) =
        TraktWatchlistRefreshResult.Failure(TraktWatchlistFailure.DISCONNECTED)
    override suspend fun setWatchlisted(identity: TraktWatchlistIdentity, watchlisted: Boolean) =
        TraktWatchlistActionResult.Failure(TraktWatchlistFailure.DISCONNECTED)
}

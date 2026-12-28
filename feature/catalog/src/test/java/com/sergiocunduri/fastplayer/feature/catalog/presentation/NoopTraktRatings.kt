package com.sergiocunduri.fastplayer.feature.catalog.presentation

import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingActionResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingRefreshResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatings
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingsState
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingType
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class NoopTraktRatings : TraktRatings {
    private val mutableState = MutableStateFlow(TraktRatingsState())
    override val state = mutableState.asStateFlow()
    override suspend fun refresh(type: TraktRatingType, force: Boolean) =
        TraktRatingRefreshResult.Failure(TraktRatingFailure.DISCONNECTED)
    override suspend fun setRating(identity: TraktRatingIdentity, rating: Int) = TraktRatingActionResult.Success
}

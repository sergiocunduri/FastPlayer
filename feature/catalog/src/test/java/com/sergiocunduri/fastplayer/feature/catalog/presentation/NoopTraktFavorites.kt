package com.sergiocunduri.fastplayer.feature.catalog.presentation

import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteActionResult
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteIdentity
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavorites

internal class NoopTraktFavorites : TraktFavorites {
    override suspend fun setFavorited(
        identity: TraktFavoriteIdentity,
        favorited: Boolean,
    ) = TraktFavoriteActionResult.Success
}

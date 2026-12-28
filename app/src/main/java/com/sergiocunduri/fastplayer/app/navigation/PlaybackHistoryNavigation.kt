package com.sergiocunduri.fastplayer.app.navigation

import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.core.navigation.PlayerNavigationRequest
import com.sergiocunduri.fastplayer.domain.model.PlaybackHistory

internal fun PlaybackHistory.toPlayerNavigationRequest(
    returnDestination: AppDestination? = null
): PlayerNavigationRequest = playerNavigationRequest(
    streamUrl = streamUrl,
    title = title,
    internalId = contentId,
    providerId = providerId,
    contentType = contentType.name,
    artworkUrl = posterUrl,
    returnDestination = returnDestination,
    seriesId = seriesId,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
    remoteContentId = remoteContentId,
    remoteSeriesId = remoteSeriesId
)

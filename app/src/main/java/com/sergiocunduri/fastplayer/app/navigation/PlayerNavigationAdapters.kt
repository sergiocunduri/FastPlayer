package com.sergiocunduri.fastplayer.app.navigation

import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.core.navigation.PlayerNavigationRequest
import com.sergiocunduri.fastplayer.core.navigation.StremioPlaybackReference
import com.sergiocunduri.fastplayer.core.navigation.StremioSubtitlePlaybackSource
import com.sergiocunduri.fastplayer.domain.model.Channel
import com.sergiocunduri.fastplayer.domain.model.Episode
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.repository.ChannelRepository

internal fun playerNavigationRequest(
    streamUrl: String,
    title: String,
    channelId: String? = null,
    internalId: Long = -1L,
    categoryId: Long? = null,
    providerId: Long? = null,
    isVirtual: Boolean = false,
    combinedProfileId: Long? = null,
    combinedSourceFilterProviderId: Long? = null,
    contentType: String = "LIVE",
    artworkUrl: String? = null,
    archiveStartMs: Long? = null,
    archiveEndMs: Long? = null,
    archiveTitle: String? = null,
    returnDestination: AppDestination? = null,
    seriesId: Long? = null,
    seasonNumber: Int? = null,
    episodeNumber: Int? = null,
    episodeId: Long? = null,
    remoteContentId: String? = null,
    remoteSeriesId: String? = null,
    stremioPlaybackReference: StremioPlaybackReference? = null,
    stremioInlineSubtitles: List<StremioSubtitlePlaybackSource> = emptyList()
): PlayerNavigationRequest = PlayerNavigationRequest(
    streamUrl = streamUrl,
    title = title,
    channelId = channelId,
    internalId = internalId,
    categoryId = categoryId,
    providerId = providerId,
    isVirtual = isVirtual,
    combinedProfileId = combinedProfileId,
    combinedSourceFilterProviderId = combinedSourceFilterProviderId,
    contentType = contentType,
    artworkUrl = artworkUrl,
    archiveStartMs = archiveStartMs,
    archiveEndMs = archiveEndMs,
    archiveTitle = archiveTitle,
    returnDestination = returnDestination,
    seriesId = seriesId,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
    episodeId = episodeId,
    remoteContentId = remoteContentId,
    remoteSeriesId = remoteSeriesId,
    stremioPlaybackReference = stremioPlaybackReference,
    stremioInlineSubtitles = stremioInlineSubtitles
)

internal fun Channel.toLivePlayerRequest(
    categoryId: Long? = this.categoryId,
    providerId: Long? = this.providerId,
    isVirtual: Boolean = false,
    combinedProfileId: Long? = null,
    combinedSourceFilterProviderId: Long? = null,
    returnDestination: AppDestination? = null
): PlayerNavigationRequest = playerNavigationRequest(
    streamUrl = streamUrl,
    title = name,
    channelId = epgChannelId,
    internalId = id,
    categoryId = categoryId ?: ChannelRepository.ALL_CHANNELS_ID,
    providerId = providerId,
    isVirtual = isVirtual,
    combinedProfileId = combinedProfileId,
    combinedSourceFilterProviderId = combinedSourceFilterProviderId,
    contentType = "LIVE",
    remoteContentId = streamId.takeIf { it > 0L }?.toString(),
    returnDestination = returnDestination
)

internal fun Movie.toPlayerNavigationRequest(
    returnDestination: AppDestination? = null
): PlayerNavigationRequest = playerNavigationRequest(
    streamUrl = streamUrl,
    title = name,
    internalId = id,
    categoryId = categoryId,
    providerId = providerId,
    contentType = "MOVIE",
    remoteContentId = streamId.takeIf { it > 0L }?.toString(),
    artworkUrl = posterUrl ?: backdropUrl,
    returnDestination = returnDestination
)

internal fun Episode.toPlayerNavigationRequest(
    returnDestination: AppDestination? = null,
    remoteSeriesId: String? = null,
): PlayerNavigationRequest = playerNavigationRequest(
    streamUrl = streamUrl,
    title = "$title - S${seasonNumber}E${episodeNumber}",
    internalId = id,
    providerId = providerId,
    contentType = "SERIES_EPISODE",
    artworkUrl = coverUrl,
    returnDestination = returnDestination,
    seriesId = seriesId.takeIf { it > 0L },
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
    episodeId = episodeId.takeIf { it > 0L },
    remoteContentId = episodeId.takeIf { it > 0L }?.toString(),
    remoteSeriesId = remoteSeriesId?.trim()?.takeIf(String::isNotBlank)
)

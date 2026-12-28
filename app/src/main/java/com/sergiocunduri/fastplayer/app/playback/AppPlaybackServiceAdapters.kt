package com.sergiocunduri.fastplayer.app.playback

import com.sergiocunduri.fastplayer.app.plugins.FastPlayerPluginManager
import com.sergiocunduri.fastplayer.app.tv.LauncherRecommendationsManager
import com.sergiocunduri.fastplayer.app.tv.WatchNextManager
import com.sergiocunduri.fastplayer.domain.model.PlaybackHistory
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.model.StreamInfo
import com.sergiocunduri.fastplayer.feature.playback.api.CastMediaRequest
import com.sergiocunduri.fastplayer.feature.playback.api.CastUrlRewriter
import com.sergiocunduri.fastplayer.feature.playback.api.PlaybackStreamPreparer
import com.sergiocunduri.fastplayer.feature.playback.api.PlaybackSurfaceRefreshPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FastPlayerPluginPlaybackServiceAdapter internal constructor(
    private val operations: FastPlayerPluginPlaybackOperations
) : PlaybackStreamPreparer, CastUrlRewriter {
    @Inject
    constructor(pluginManager: FastPlayerPluginManager) : this(
        FastPlayerPluginPlaybackManager(pluginManager)
    )

    override suspend fun prepare(streamInfo: StreamInfo): Result<StreamInfo> =
        operations.preparePlaybackStreamInfo(streamInfo)

    override fun stop(streamInfo: StreamInfo) = operations.stopPlayback(streamInfo)

    override suspend fun rewrite(request: CastMediaRequest): String? = operations.rewriteCastUrl(request)
}

@Singleton
class AppPlaybackSurfaceRefreshAdapter internal constructor(
    private val watchNext: WatchNextOperations,
    private val launcherRecommendations: LauncherRecommendationsOperations
) : PlaybackSurfaceRefreshPort {
    @Inject
    constructor(
        watchNextManager: WatchNextManager,
        launcherRecommendationsManager: LauncherRecommendationsManager
    ) : this(
        WatchNextManagerOperations(watchNextManager),
        LauncherRecommendationsManagerOperations(launcherRecommendationsManager)
    )

    override suspend fun updateWatchNextProgress(history: PlaybackHistory) {
        watchNext.updateWatchNextProgress(history)
    }

    override suspend fun refreshWatchNext() {
        watchNext.refreshWatchNext()
    }

    override suspend fun refreshRecommendations() {
        launcherRecommendations.refreshRecommendations()
    }
}

internal interface FastPlayerPluginPlaybackOperations {
    suspend fun preparePlaybackStreamInfo(streamInfo: StreamInfo): Result<StreamInfo>

    fun stopPlayback(streamInfo: StreamInfo) = Unit

    suspend fun rewriteCastUrl(request: CastMediaRequest): String?
}

internal interface WatchNextOperations {
    suspend fun updateWatchNextProgress(history: PlaybackHistory)

    suspend fun refreshWatchNext()
}

internal interface LauncherRecommendationsOperations {
    suspend fun refreshRecommendations()
}

private class FastPlayerPluginPlaybackManager(
    private val pluginManager: FastPlayerPluginManager
) : FastPlayerPluginPlaybackOperations {
    override suspend fun preparePlaybackStreamInfo(streamInfo: StreamInfo): Result<StreamInfo> =
        pluginManager.preparePlaybackStreamInfo(streamInfo)

    override fun stopPlayback(streamInfo: StreamInfo) =
        pluginManager.stopPreparedPlayback(streamInfo)

    override suspend fun rewriteCastUrl(request: CastMediaRequest): String? =
        pluginManager.rewriteCastUrl(request)
}

private class WatchNextManagerOperations(
    private val watchNextManager: WatchNextManager
) : WatchNextOperations {
    override suspend fun updateWatchNextProgress(history: PlaybackHistory) {
        watchNextManager.updateWatchNextProgress(history)
    }

    override suspend fun refreshWatchNext() {
        watchNextManager.refreshWatchNext()
    }
}

private class LauncherRecommendationsManagerOperations(
    private val launcherRecommendationsManager: LauncherRecommendationsManager
) : LauncherRecommendationsOperations {
    override suspend fun refreshRecommendations() {
        launcherRecommendationsManager.refreshRecommendations()
    }
}

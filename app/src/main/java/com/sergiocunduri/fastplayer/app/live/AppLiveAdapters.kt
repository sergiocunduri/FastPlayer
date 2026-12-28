package com.sergiocunduri.fastplayer.app.live

import com.sergiocunduri.fastplayer.app.plugins.FastPlayerPluginManager
import com.sergiocunduri.fastplayer.app.tvinput.TvInputChannelSyncManager
import com.sergiocunduri.fastplayer.data.preferences.PreferencesRepository
import com.sergiocunduri.fastplayer.domain.model.Channel
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.model.StreamInfo
import com.sergiocunduri.fastplayer.feature.live.api.LiveMultiViewStatus
import com.sergiocunduri.fastplayer.feature.live.api.LiveMultiViewStatusPort
import com.sergiocunduri.fastplayer.feature.live.api.LivePreviewHandoffPort
import com.sergiocunduri.fastplayer.feature.live.api.LivePreviewOrigin
import com.sergiocunduri.fastplayer.feature.live.api.LivePreviewSession
import com.sergiocunduri.fastplayer.feature.live.api.LivePreviewStreamPreparer
import com.sergiocunduri.fastplayer.feature.live.api.LiveSurfaceRefreshPort
import com.sergiocunduri.fastplayer.feature.playback.multiview.MultiViewManager
import com.sergiocunduri.fastplayer.feature.playback.preview.LivePreviewHandoffManager
import com.sergiocunduri.fastplayer.feature.playback.preview.PreviewHandoffSource
import com.sergiocunduri.fastplayer.player.PlayerEngine
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Singleton
class AppLivePreviewStreamPreparer internal constructor(
    private val delegate: LivePreviewStreamPreparationDelegate,
) : LivePreviewStreamPreparer {
    @Inject
    constructor(pluginManager: FastPlayerPluginManager) : this(
        LivePreviewStreamPreparationDelegate(pluginManager::preparePlaybackStreamInfo),
    )

    override suspend fun prepare(streamInfo: StreamInfo): Result<StreamInfo> =
        delegate.prepare(streamInfo)
}

@Singleton
class AppLiveSurfaceRefreshAdapter internal constructor(
    private val delegate: LiveSurfaceRefreshDelegate,
) : LiveSurfaceRefreshPort {
    @Inject
    constructor(syncManager: TvInputChannelSyncManager) : this(
        LiveSurfaceRefreshDelegate(syncManager::refreshTvInputCatalog),
    )

    override suspend fun refreshTvInputCatalog() {
        delegate.refresh()
    }
}

@Singleton
class AppLiveMultiViewStatusAdapter internal constructor(
    slots: Flow<List<Channel?>>,
    centeredCompactLayoutEnabled: Flow<Boolean>,
) : LiveMultiViewStatusPort {
    @Inject
    constructor(
        multiViewManager: MultiViewManager,
        preferencesRepository: PreferencesRepository,
    ) : this(
        slots = multiViewManager.slots,
        centeredCompactLayoutEnabled = preferencesRepository.multiViewCenterTwoSlotLayout,
    )

    override val status: Flow<LiveMultiViewStatus> = combine(
        slots,
        centeredCompactLayoutEnabled,
    ) { slots, centeredCompactLayoutEnabled ->
        LiveMultiViewStatus(
            channelCount = slots.count { it != null },
            slotCapacity = if (centeredCompactLayoutEnabled) 2 else MultiViewManager.MAX_SLOTS,
        )
    }
}

internal fun interface LivePreviewStreamPreparationDelegate {
    suspend fun prepare(streamInfo: StreamInfo): Result<StreamInfo>
}

internal fun interface LiveSurfaceRefreshDelegate {
    suspend fun refresh()
}

@Singleton
class AppLivePreviewHandoffAdapter @Inject constructor(
    private val manager: LivePreviewHandoffManager,
) : LivePreviewHandoffPort {
    override val reverseHandoffOrigin: Flow<LivePreviewOrigin?> = manager.reverseSessionFlow
        .map { session -> session?.source?.toLivePreviewOrigin() }

    override fun registerPreviewSession(
        channel: Channel,
        streamInfo: StreamInfo,
        engine: PlayerEngine,
        origin: LivePreviewOrigin,
    ) {
        manager.registerPreviewSession(
            channel = channel,
            streamInfo = streamInfo,
            engine = engine,
            source = origin.toPreviewHandoffSource(),
        )
    }

    override fun registerPreviewSession(
        channelId: Long,
        providerId: Long,
        streamInfo: StreamInfo,
        engine: PlayerEngine,
        origin: LivePreviewOrigin,
    ) {
        manager.registerPreviewSession(
            channelId = channelId,
            providerId = providerId,
            streamInfo = streamInfo,
            engine = engine,
            source = origin.toPreviewHandoffSource(),
        )
    }

    override fun beginFullscreenHandoff(channelId: Long, engine: PlayerEngine?): Boolean =
        manager.beginFullscreenHandoff(channelId, engine)

    override fun consumeReverseHandoff(origin: LivePreviewOrigin): LivePreviewSession? =
        manager.consumeReverseHandoff(origin.toPreviewHandoffSource())?.let { session ->
            LivePreviewSession(
                engine = session.engine,
                channelId = session.channelId,
                providerId = session.providerId,
                streamInfo = session.streamInfo,
            )
        }

    override fun clear(engine: PlayerEngine?) {
        manager.clear(engine)
    }
}

internal fun LivePreviewOrigin.toPreviewHandoffSource(): PreviewHandoffSource = when (this) {
    LivePreviewOrigin.HOME -> PreviewHandoffSource.HOME
    LivePreviewOrigin.GUIDE -> PreviewHandoffSource.GUIDE
}

internal fun PreviewHandoffSource.toLivePreviewOrigin(): LivePreviewOrigin = when (this) {
    PreviewHandoffSource.HOME -> LivePreviewOrigin.HOME
    PreviewHandoffSource.GUIDE -> LivePreviewOrigin.GUIDE
}

package com.sergiocunduri.fastplayer.app.catalog

import com.sergiocunduri.fastplayer.app.plugins.FastPlayerPluginManager
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.model.StreamInfo
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogStreamPreparer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppCatalogStreamPreparer internal constructor(
    private val preparePlayback: suspend (StreamInfo) -> Result<StreamInfo>,
) : CatalogStreamPreparer {
    @Inject
    constructor(pluginManager: FastPlayerPluginManager) : this(
        pluginManager::preparePlaybackStreamInfo
    )

    override suspend fun prepare(streamInfo: StreamInfo): Result<StreamInfo> =
        preparePlayback(streamInfo)
}

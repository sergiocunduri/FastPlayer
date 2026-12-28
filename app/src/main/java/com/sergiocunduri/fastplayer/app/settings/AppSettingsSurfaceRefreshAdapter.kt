package com.sergiocunduri.fastplayer.app.settings

import android.content.Context
import com.sergiocunduri.fastplayer.app.tv.LauncherRecommendationsManager
import com.sergiocunduri.fastplayer.app.tv.WatchNextManager
import com.sergiocunduri.fastplayer.app.tvinput.TvInputCatalogRefreshWorker
import com.sergiocunduri.fastplayer.app.tvinput.TvInputChannelSyncManager
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsSurfaceRefreshPort
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSettingsSurfaceRefreshAdapter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val watchNextManager: WatchNextManager,
    private val launcherRecommendationsManager: LauncherRecommendationsManager,
    private val tvInputChannelSyncManager: TvInputChannelSyncManager,
) : SettingsSurfaceRefreshPort {
    override suspend fun refreshWatchNext() {
        watchNextManager.refreshWatchNext()
    }

    override suspend fun refreshRecommendations() {
        launcherRecommendationsManager.refreshRecommendations(force = true)
    }

    override suspend fun refreshTvInputCatalog() {
        tvInputChannelSyncManager.refreshTvInputCatalog()
    }

    override fun enqueueTvInputCatalogRefresh() {
        TvInputCatalogRefreshWorker.enqueue(context)
    }
}

package com.sergiocunduri.fastplayer.app.live

import com.sergiocunduri.fastplayer.feature.live.api.LiveMultiViewStatusPort
import com.sergiocunduri.fastplayer.feature.live.api.LivePreviewHandoffPort
import com.sergiocunduri.fastplayer.feature.live.api.LivePreviewStreamPreparer
import com.sergiocunduri.fastplayer.feature.live.api.LiveSurfaceRefreshPort
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppLiveBindings {
    @Binds
    @Singleton
    abstract fun bindLivePreviewStreamPreparer(
        adapter: AppLivePreviewStreamPreparer,
    ): LivePreviewStreamPreparer

    @Binds
    @Singleton
    abstract fun bindLiveSurfaceRefreshPort(
        adapter: AppLiveSurfaceRefreshAdapter,
    ): LiveSurfaceRefreshPort

    @Binds
    @Singleton
    abstract fun bindLiveMultiViewStatusPort(
        adapter: AppLiveMultiViewStatusAdapter,
    ): LiveMultiViewStatusPort

    @Binds
    @Singleton
    abstract fun bindLivePreviewHandoffPort(
        adapter: AppLivePreviewHandoffAdapter,
    ): LivePreviewHandoffPort
}

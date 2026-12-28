package com.sergiocunduri.fastplayer.app.benchmark

import com.sergiocunduri.fastplayer.data.local.FastPlayerDatabase
import com.sergiocunduri.fastplayer.data.sync.ProviderSyncCommands
import com.sergiocunduri.fastplayer.domain.repository.SyncMetadataRepository
import com.sergiocunduri.fastplayer.domain.settings.SettingsPreferences
import com.sergiocunduri.fastplayer.domain.repository.ProviderRepository
import com.sergiocunduri.fastplayer.domain.usecase.ValidateAndAddProvider
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Typed access to the production graph for the opt-in, isolated sync probe. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface XtreamSyncBenchmarkEntryPoint {
    @com.sergiocunduri.fastplayer.player.di.MainPlayerEngine
    fun launcherPlayerEngine(): com.sergiocunduri.fastplayer.player.PlayerEngine
    fun launcherHistory(): com.sergiocunduri.fastplayer.domain.repository.PlaybackHistoryRepository
    fun launcherWatchNext(): com.sergiocunduri.fastplayer.app.tv.WatchNextManager
    fun launcherRecommendations(): com.sergiocunduri.fastplayer.app.tv.LauncherRecommendationsManager
    fun launcherFavorites(): com.sergiocunduri.fastplayer.domain.repository.FavoriteRepository
    fun launcherCategories(): com.sergiocunduri.fastplayer.domain.repository.CategoryRepository
    fun webhooks(): com.sergiocunduri.fastplayer.domain.playback.events.PlaybackWebhooks
    fun setup(): ValidateAndAddProvider
    fun providers(): ProviderRepository
    fun sync(): ProviderSyncCommands
    fun database(): FastPlayerDatabase
    fun preferences(): SettingsPreferences
    fun syncMetadata(): SyncMetadataRepository
}

package com.sergiocunduri.fastplayer.app.di

import com.sergiocunduri.fastplayer.data.local.DatabaseTransactionRunner
import com.sergiocunduri.fastplayer.data.local.RoomDatabaseTransactionRunner
import com.sergiocunduri.fastplayer.data.manager.DownloadManagerImpl
import com.sergiocunduri.fastplayer.data.preferences.PreferencesRepository
import com.sergiocunduri.fastplayer.data.security.AndroidKeystoreCredentialCrypto
import com.sergiocunduri.fastplayer.data.security.CredentialCrypto
import com.sergiocunduri.fastplayer.data.sync.ProviderSyncStateReaderImpl
import com.sergiocunduri.fastplayer.data.sync.CatalogHydrationCommands
import com.sergiocunduri.fastplayer.data.sync.ProviderSyncCommands
import com.sergiocunduri.fastplayer.data.sync.ProviderSyncLifecycle
import com.sergiocunduri.fastplayer.data.sync.ProviderSyncStateSource
import com.sergiocunduri.fastplayer.data.sync.SyncManager
import com.sergiocunduri.fastplayer.data.provider.RoomProviderSnapshotRepository
import com.sergiocunduri.fastplayer.data.provider.DefaultProviderCapabilityRegistry
import com.sergiocunduri.fastplayer.data.provider.JellyfinCapabilityFactory
import com.sergiocunduri.fastplayer.data.provider.M3uCapabilityFactory
import com.sergiocunduri.fastplayer.data.provider.StalkerCapabilityFactory
import com.sergiocunduri.fastplayer.data.provider.XtreamCapabilityFactory
import com.sergiocunduri.fastplayer.data.remote.xtream.PlaybackObservationCoordinator
import com.sergiocunduri.fastplayer.data.remote.xtream.PlaybackObservationSink
import com.sergiocunduri.fastplayer.data.validation.ProviderSetupInputValidatorImpl
import com.sergiocunduri.fastplayer.domain.manager.ParentalPinVerifier
import com.sergiocunduri.fastplayer.domain.manager.OpenSubtitlesAccountManager
import com.sergiocunduri.fastplayer.domain.manager.ProviderSetupInputValidator
import com.sergiocunduri.fastplayer.domain.manager.ProviderSyncStateReader
import com.sergiocunduri.fastplayer.data.repository.*
import com.sergiocunduri.fastplayer.domain.manager.ParentalControlSessionStore
import com.sergiocunduri.fastplayer.domain.repository.*
import com.sergiocunduri.fastplayer.domain.manager.BackupRestoreStatusStore
import com.sergiocunduri.fastplayer.data.manager.BackupRestoreStatusStoreImpl
import com.sergiocunduri.fastplayer.domain.provider.ProviderCapabilityRegistry
import com.sergiocunduri.fastplayer.domain.provider.ProviderSourceRegistry
import com.sergiocunduri.fastplayer.domain.provider.PlayerPlaybackResolver
import com.sergiocunduri.fastplayer.domain.settings.PlayerPreferences
import com.sergiocunduri.fastplayer.domain.settings.SettingsPreferences
import com.sergiocunduri.fastplayer.domain.trakt.TraktFeaturePreferences
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsEventSourceSettings
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsScoreSourceSettings
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsStandingsSourceSettings
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsMetadataSourceSettings
import com.sergiocunduri.fastplayer.app.playback.AppPlayerPlaybackResolver
import com.sergiocunduri.fastplayer.app.plugins.FastPlayerPluginManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindBackupRestoreStatusStore(impl: BackupRestoreStatusStoreImpl): BackupRestoreStatusStore

    @Binds @Singleton
    abstract fun bindProviderRepository(impl: ProviderRepositoryImpl): ProviderRepository

    @Binds @Singleton
    abstract fun bindProviderSnapshotRepository(impl: RoomProviderSnapshotRepository): ProviderSnapshotRepository

    @Binds @Singleton
    abstract fun bindChannelRepository(impl: ChannelRepositoryImpl): ChannelRepository

    @Binds @Singleton
    abstract fun bindCombinedM3uRepository(impl: CombinedM3uRepositoryImpl): CombinedM3uRepository

    @Binds @Singleton
    abstract fun bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository

    @Binds @Singleton
    abstract fun bindSeriesRepository(impl: SeriesRepositoryImpl): SeriesRepository

    @Binds @Singleton
    abstract fun bindVodRepository(impl: VodRepositoryImpl): VodRepository

    @Binds @Singleton
    abstract fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository

    @Binds @Singleton
    abstract fun bindEpgRepository(impl: EpgRepositoryImpl): EpgRepository

    @Binds @Singleton
    abstract fun bindEpgSourceRepository(impl: EpgSourceRepositoryImpl): EpgSourceRepository

    @Binds @Singleton
    abstract fun bindFavoriteRepository(impl: FavoriteRepositoryImpl): FavoriteRepository

    @Binds @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds @Singleton
    abstract fun bindPlaybackHistoryRepository(impl: PlaybackHistoryRepositoryImpl): PlaybackHistoryRepository

    @Binds @Singleton
    abstract fun bindM3uClassificationRepository(impl: M3uClassificationRepositoryImpl): M3uClassificationRepository

    @Binds @Singleton
    abstract fun bindStremioAddonRepository(impl: StremioAddonRepositoryImpl): StremioAddonRepository

    @Binds @Singleton
    abstract fun bindStremioPlaybackHistoryRepository(impl: StremioPlaybackHistoryRepositoryImpl): StremioPlaybackHistoryRepository

    @Binds @Singleton
    abstract fun bindExternalRatingsRepository(impl: ExternalRatingsRepositoryImpl): ExternalRatingsRepository

    @Binds @Singleton
    abstract fun bindExternalSubtitleRepository(impl: OpenSubtitlesRepositoryImpl): ExternalSubtitleRepository

    @Binds @Singleton
    abstract fun bindOpenSubtitlesAccountManager(impl: OpenSubtitlesRepositoryImpl): OpenSubtitlesAccountManager

    @Binds @Singleton
    abstract fun bindSyncMetadataRepository(impl: SyncMetadataRepositoryImpl): SyncMetadataRepository

    @Binds @Singleton
    abstract fun bindTmdbMetadataRepository(impl: TmdbMetadataRepositoryImpl): TmdbMetadataRepository

    @Binds @Singleton
    abstract fun bindPlaybackCompatibilityRepository(impl: PlaybackCompatibilityRepositoryImpl): PlaybackCompatibilityRepository

    @Binds @Singleton
    abstract fun bindDatabaseTransactionRunner(impl: RoomDatabaseTransactionRunner): DatabaseTransactionRunner

    @Binds @Singleton
    abstract fun bindVodGroupIndex(impl: com.sergiocunduri.fastplayer.data.repository.RoomVodGroupIndex): com.sergiocunduri.fastplayer.data.repository.VodGroupIndex

    @Binds @Singleton
    abstract fun bindBackupManager(impl: com.sergiocunduri.fastplayer.data.manager.BackupManagerImpl): com.sergiocunduri.fastplayer.domain.manager.BackupManager

    @Binds @Singleton
    abstract fun bindDriveBackupSyncManager(impl: com.sergiocunduri.fastplayer.data.manager.GoogleDriveBackupSyncManager): com.sergiocunduri.fastplayer.domain.manager.DriveBackupSyncManager

    @Binds @Singleton
    abstract fun bindRecordingManager(impl: com.sergiocunduri.fastplayer.data.manager.RecordingManagerImpl): com.sergiocunduri.fastplayer.domain.manager.RecordingManager

    @Binds @Singleton
    abstract fun bindDownloadManager(impl: DownloadManagerImpl): DownloadManager

    @Binds @Singleton
    abstract fun bindProgramReminderManager(impl: com.sergiocunduri.fastplayer.data.manager.ProgramReminderManagerImpl): com.sergiocunduri.fastplayer.domain.manager.ProgramReminderManager

    @Binds @Singleton
    abstract fun bindParentalControlSessionStore(impl: PreferencesRepository): ParentalControlSessionStore

    @Binds @Singleton
    abstract fun bindParentalPinVerifier(impl: PreferencesRepository): ParentalPinVerifier

    @Binds @Singleton
    abstract fun bindSettingsPreferences(impl: PreferencesRepository): SettingsPreferences

    @Binds @Singleton
    abstract fun bindTraktFeaturePreferences(impl: PreferencesRepository): TraktFeaturePreferences

    @Binds @Singleton
    abstract fun bindPlayerPreferences(impl: PreferencesRepository): PlayerPreferences

    @Binds @Singleton
    abstract fun bindSportsEventSourceSettings(impl: PreferencesRepository): SportsEventSourceSettings

    @Binds @Singleton
    abstract fun bindSportsScoreSourceSettings(impl: PreferencesRepository): SportsScoreSourceSettings

    @Binds @Singleton
    abstract fun bindSportsStandingsSourceSettings(impl: PreferencesRepository): SportsStandingsSourceSettings

    @Binds @Singleton
    abstract fun bindSportsMetadataSourceSettings(impl: PreferencesRepository): SportsMetadataSourceSettings

    @Binds @Singleton
    abstract fun bindPlayerPlaybackResolver(impl: AppPlayerPlaybackResolver): PlayerPlaybackResolver

    @Binds @Singleton
    abstract fun bindProviderSetupInputValidator(impl: ProviderSetupInputValidatorImpl): ProviderSetupInputValidator

    @Binds @Singleton
    abstract fun bindProviderSyncStateReader(impl: ProviderSyncStateReaderImpl): ProviderSyncStateReader

    @Binds @Singleton
    abstract fun bindProviderSyncCommands(impl: SyncManager): ProviderSyncCommands

    @Binds @Singleton
    abstract fun bindCatalogHydrationCommands(impl: SyncManager): CatalogHydrationCommands

    @Binds @Singleton
    abstract fun bindProviderSyncStateSource(impl: SyncManager): ProviderSyncStateSource

    @Binds @Singleton
    abstract fun bindProviderSyncLifecycle(impl: SyncManager): ProviderSyncLifecycle

    @Binds @Singleton
    abstract fun bindCredentialCrypto(impl: AndroidKeystoreCredentialCrypto): CredentialCrypto

    @Binds @Singleton
    abstract fun bindProviderSourceRegistry(impl: FastPlayerPluginManager): ProviderSourceRegistry

    @Binds @Singleton
    abstract fun bindPlaybackObservationSink(impl: PlaybackObservationCoordinator): PlaybackObservationSink

    companion object {
        @Provides
        @Singleton
        fun provideRepositoryCoroutineScope(): CoroutineScope {
            return CoroutineScope(SupervisorJob() + Dispatchers.Default)
        }

        @Provides
        @Singleton
        fun provideM3uParser(): com.sergiocunduri.fastplayer.data.parser.M3uParser {
            return com.sergiocunduri.fastplayer.data.parser.M3uParser()
        }

        @Provides
        @Singleton
        fun provideProviderCapabilityRegistry(
            xtream: XtreamCapabilityFactory,
            stalker: StalkerCapabilityFactory,
            m3u: M3uCapabilityFactory,
            jellyfin: JellyfinCapabilityFactory
        ): ProviderCapabilityRegistry = DefaultProviderCapabilityRegistry(
            listOf(xtream, stalker, m3u, jellyfin)
        )
    }
}

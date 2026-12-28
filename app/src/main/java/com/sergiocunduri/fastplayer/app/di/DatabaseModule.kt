package com.sergiocunduri.fastplayer.app.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.sergiocunduri.fastplayer.app.BuildConfig
import com.sergiocunduri.fastplayer.data.local.FastPlayerDatabase
import com.sergiocunduri.fastplayer.data.local.FastPlayerDatabaseMigrationRegistry
import com.sergiocunduri.fastplayer.data.local.dao.*
import com.sergiocunduri.fastplayer.data.remote.jellyfin.JellyfinProvider
import com.google.gson.Gson
import okhttp3.OkHttpClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private const val DEBUG_SLOW_QUERY_THRESHOLD_MS = 100L

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FastPlayerDatabase =
        Room.databaseBuilder(
            context,
            FastPlayerDatabase::class.java,
            "fastplayer.db"
        )
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .openHelperFactory(
                if (BuildConfig.DEBUG) {
                    SlowQueryLoggingOpenHelperFactory(
                        delegate = FrameworkSQLiteOpenHelperFactory(),
                        slowQueryThresholdMs = DEBUG_SLOW_QUERY_THRESHOLD_MS
                    )
                } else {
                    FrameworkSQLiteOpenHelperFactory()
                }
            )
            .addMigrations(*FastPlayerDatabaseMigrationRegistry.all.toTypedArray())
            // NOTE: fallbackToDestructiveMigration() intentionally removed.
            // All future schema changes MUST add a corresponding Migration in FastPlayerDatabase.
            .build()

    @Provides @Singleton
    fun provideJellyfinProvider(okHttpClient: OkHttpClient, gson: Gson): JellyfinProvider = JellyfinProvider(okHttpClient, gson)

    @Provides fun provideProviderDao(db: FastPlayerDatabase): ProviderDao = db.providerDao()
    @Provides fun provideProviderSnapshotDao(db: FastPlayerDatabase): ProviderSnapshotDao = db.providerSnapshotDao()
    @Provides fun provideChannelDao(db: FastPlayerDatabase): ChannelDao = db.channelDao()
    @Provides fun provideChannelPreferenceDao(db: FastPlayerDatabase): ChannelPreferenceDao = db.channelPreferenceDao()
    @Provides fun providePlaybackQualityPreferenceDao(db: FastPlayerDatabase): PlaybackQualityPreferenceDao = db.playbackQualityPreferenceDao()
    @Provides fun provideMovieDao(db: FastPlayerDatabase): MovieDao = db.movieDao()
    @Provides fun provideSeriesDao(db: FastPlayerDatabase): SeriesDao = db.seriesDao()
    @Provides fun provideEpisodeDao(db: FastPlayerDatabase): EpisodeDao = db.episodeDao()
    @Provides fun provideCategoryDao(db: FastPlayerDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideCatalogSyncDao(db: FastPlayerDatabase): CatalogSyncDao = db.catalogSyncDao()
    @Provides fun provideProgramDao(db: FastPlayerDatabase): ProgramDao = db.programDao()
    @Provides fun provideFavoriteDao(db: FastPlayerDatabase): FavoriteDao = db.favoriteDao()
    @Provides fun provideUserContentBindingDao(db: FastPlayerDatabase): UserContentBindingDao = db.userContentBindingDao()
    @Provides fun provideVirtualGroupDao(db: FastPlayerDatabase): VirtualGroupDao = db.virtualGroupDao()
    @Provides fun providePlaybackHistoryDao(db: FastPlayerDatabase): PlaybackHistoryDao = db.playbackHistoryDao()
    @Provides fun provideTmdbIdentityDao(db: FastPlayerDatabase): TmdbIdentityDao = db.tmdbIdentityDao()
    @Provides fun provideSearchHistoryDao(db: FastPlayerDatabase): SearchHistoryDao = db.searchHistoryDao()
    @Provides fun provideSearchDao(db: FastPlayerDatabase): SearchDao = db.searchDao()
    @Provides fun provideSyncMetadataDao(db: FastPlayerDatabase): SyncMetadataDao = db.syncMetadataDao()
    @Provides fun provideMovieCategoryHydrationDao(db: FastPlayerDatabase): MovieCategoryHydrationDao = db.movieCategoryHydrationDao()
    @Provides fun provideSeriesCategoryHydrationDao(db: FastPlayerDatabase): SeriesCategoryHydrationDao = db.seriesCategoryHydrationDao()
    @Provides fun provideVodCategoryHydrationDao(db: FastPlayerDatabase): VodCategoryHydrationDao = db.vodCategoryHydrationDao()
    @Provides fun provideVodCatalogEntryDao(db: FastPlayerDatabase): VodCatalogEntryDao = db.vodCatalogEntryDao()
    @Provides fun provideEpgSourceDao(db: FastPlayerDatabase): EpgSourceDao = db.epgSourceDao()
    @Provides fun provideProviderEpgSourceDao(db: FastPlayerDatabase): ProviderEpgSourceDao = db.providerEpgSourceDao()
    @Provides fun provideEpgChannelDao(db: FastPlayerDatabase): EpgChannelDao = db.epgChannelDao()
    @Provides fun provideEpgProgrammeDao(db: FastPlayerDatabase): EpgProgrammeDao = db.epgProgrammeDao()
    @Provides fun provideChannelEpgMappingDao(db: FastPlayerDatabase): ChannelEpgMappingDao = db.channelEpgMappingDao()
    @Provides fun provideCombinedM3uProfileDao(db: FastPlayerDatabase): CombinedM3uProfileDao = db.combinedM3uProfileDao()
    @Provides fun provideCombinedM3uProfileMemberDao(db: FastPlayerDatabase): CombinedM3uProfileMemberDao = db.combinedM3uProfileMemberDao()
    @Provides fun provideRecordingScheduleDao(db: FastPlayerDatabase): RecordingScheduleDao = db.recordingScheduleDao()
    @Provides fun provideRecordingRunDao(db: FastPlayerDatabase): RecordingRunDao = db.recordingRunDao()
    @Provides fun provideProgramReminderDao(db: FastPlayerDatabase): ProgramReminderDao = db.programReminderDao()
    @Provides fun provideRecordingStorageDao(db: FastPlayerDatabase): RecordingStorageDao = db.recordingStorageDao()
    @Provides fun providePlaybackCompatibilityDao(db: FastPlayerDatabase): PlaybackCompatibilityDao = db.playbackCompatibilityDao()
    @Provides fun provideXtreamContentIndexDao(db: FastPlayerDatabase): XtreamContentIndexDao = db.xtreamContentIndexDao()
    @Provides fun provideXtreamIndexJobDao(db: FastPlayerDatabase): XtreamIndexJobDao = db.xtreamIndexJobDao()
    @Provides fun provideXtreamLiveOnboardingDao(db: FastPlayerDatabase): XtreamLiveOnboardingDao = db.xtreamLiveOnboardingDao()
    @Provides fun provideStalkerIndexJobDao(db: FastPlayerDatabase): StalkerIndexJobDao = db.stalkerIndexJobDao()
    @Provides fun provideStalkerLiveCategoryRetryDao(db: FastPlayerDatabase): StalkerLiveCategoryRetryDao = db.stalkerLiveCategoryRetryDao()
    @Provides fun provideStalkerPortalStateDao(db: FastPlayerDatabase): StalkerPortalStateDao = db.stalkerPortalStateDao()
    @Provides fun provideStalkerRemoteIdentityDao(db: FastPlayerDatabase): StalkerRemoteIdentityDao = db.stalkerRemoteIdentityDao()
    @Provides fun provideStalkerDiscoveryStageDao(db: FastPlayerDatabase): StalkerDiscoveryStageDao = db.stalkerDiscoveryStageDao()
    @Provides fun provideDownloadDao(db: FastPlayerDatabase): DownloadDao = db.downloadDao()
    @Provides fun provideProviderDeletionCleanupDao(db: FastPlayerDatabase): ProviderDeletionCleanupDao = db.providerDeletionCleanupDao()
    @Provides fun provideProviderConfigRevisionDao(db: FastPlayerDatabase): ProviderConfigRevisionDao = db.providerConfigRevisionDao()
    @Provides fun provideBackupRestoreCheckpointDao(db: FastPlayerDatabase): BackupRestoreCheckpointDao = db.backupRestoreCheckpointDao()
    @Provides fun provideBackupRestoreLedgerDao(db: FastPlayerDatabase): BackupRestoreLedgerDao = db.backupRestoreLedgerDao()
    @Provides fun provideProviderWorkflowDao(db: FastPlayerDatabase): ProviderWorkflowDao = db.providerWorkflowDao()
    @Provides fun provideM3uClassificationDao(db: FastPlayerDatabase): M3uClassificationDao = db.m3uClassificationDao()
    @Provides fun providePluginProviderOwnershipDao(db: FastPlayerDatabase): PluginProviderOwnershipDao = db.pluginProviderOwnershipDao()
    @Provides fun provideStremioAddonDao(db: FastPlayerDatabase): StremioAddonDao = db.stremioAddonDao()
    @Provides fun provideStremioPlaybackHistoryDao(db: FastPlayerDatabase): StremioPlaybackHistoryDao = db.stremioPlaybackHistoryDao()
    @Provides fun provideTmdbMetadataCacheDao(db: FastPlayerDatabase): TmdbMetadataCacheDao = db.tmdbMetadataCacheDao()
    @Provides fun provideTraktPendingMutationDao(db: FastPlayerDatabase): TraktPendingMutationDao = db.traktPendingMutationDao()
}

package com.sergiocunduri.fastplayer.feature.settings.presentation

import com.sergiocunduri.fastplayer.domain.model.LiveTvChannelMode
import com.sergiocunduri.fastplayer.domain.model.LiveTvQuickFilterVisibilityMode
import com.sergiocunduri.fastplayer.domain.model.VodViewMode
import com.sergiocunduri.fastplayer.domain.manager.BackupImportPlan
import com.sergiocunduri.fastplayer.domain.manager.BackupPreview
import com.sergiocunduri.fastplayer.domain.manager.BackupProviderReference
import com.sergiocunduri.fastplayer.domain.manager.BackupRestoreJobStatus
import com.sergiocunduri.fastplayer.domain.manager.DriveAuthState
import com.sergiocunduri.fastplayer.domain.manager.DriveBackupSnapshot
import com.sergiocunduri.fastplayer.domain.manager.DriveSignInRequest
import com.sergiocunduri.fastplayer.domain.manager.DriveSyncStatus
import com.sergiocunduri.fastplayer.domain.manager.OpenSubtitlesAccount
import com.sergiocunduri.fastplayer.domain.manager.ProviderCredentials
import com.sergiocunduri.fastplayer.domain.model.ActiveLiveSource
import com.sergiocunduri.fastplayer.domain.model.VodCategoryLoadMode
import com.sergiocunduri.fastplayer.domain.model.AppHomeDashboardShelf
import com.sergiocunduri.fastplayer.domain.model.AppLandingDestination
import com.sergiocunduri.fastplayer.domain.model.AppTopLevelDestination
import com.sergiocunduri.fastplayer.domain.model.AppTimeFormat
import com.sergiocunduri.fastplayer.domain.model.AppTheme
import com.sergiocunduri.fastplayer.domain.model.AudioOutputPreference
import com.sergiocunduri.fastplayer.domain.model.Category
import com.sergiocunduri.fastplayer.domain.model.CategorySortMode
import com.sergiocunduri.fastplayer.domain.model.ChannelNumberingMode
import com.sergiocunduri.fastplayer.domain.model.CombinedM3uProfile
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.DecoderMode
import com.sergiocunduri.fastplayer.domain.model.EpgResolutionSummary
import com.sergiocunduri.fastplayer.domain.model.GroupedChannelLabelMode
import com.sergiocunduri.fastplayer.domain.model.LiveChannelGroupingMode
import com.sergiocunduri.fastplayer.domain.model.LiveVariantPreferenceMode
import com.sergiocunduri.fastplayer.domain.model.LiveClockFont
import com.sergiocunduri.fastplayer.domain.model.LiveClockPosition
import com.sergiocunduri.fastplayer.domain.model.LiveClockSize
import com.sergiocunduri.fastplayer.domain.model.PlaybackBufferMode
import com.sergiocunduri.fastplayer.domain.model.VodDuplicateHandlingMode
import com.sergiocunduri.fastplayer.domain.model.VodHttpProtocolMode
import com.sergiocunduri.fastplayer.domain.model.ExternalPlaybackMode
import com.sergiocunduri.fastplayer.domain.model.PlayerSurfaceMode
import com.sergiocunduri.fastplayer.domain.model.PlayerBackButtonVisibility
import com.sergiocunduri.fastplayer.domain.model.LegacyProvider as Provider
import com.sergiocunduri.fastplayer.domain.model.ProviderAvailabilityStatus
import com.sergiocunduri.fastplayer.domain.model.RecordingItem
import com.sergiocunduri.fastplayer.domain.model.RecordingStorageState
import com.sergiocunduri.fastplayer.domain.model.RemoteShortcutPreferences
import com.sergiocunduri.fastplayer.domain.model.TimeshiftBackendPreference
import com.sergiocunduri.fastplayer.domain.model.VodVariantPreferenceMode
import com.sergiocunduri.fastplayer.domain.settings.PlaybackQualityPreferences

data class CrashReportUiModel(
    val timestamp: String = "",
    val exception: String = "",
    val fileName: String = "",
    val content: String = ""
) {
    val hasReport: Boolean
        get() = content.isNotBlank()
}

data class ProviderAvailabilityUiState(
    val status: ProviderAvailabilityStatus = ProviderAvailabilityStatus.UNKNOWN,
    val checkedAt: Long = 0L,
    val isChecking: Boolean = false
)

data class SettingsUiState(
    val providers: List<Provider> = emptyList(),
    val providerAvailabilityById: Map<Long, ProviderAvailabilityUiState> = emptyMap(),
    val combinedProfiles: List<CombinedM3uProfile> = emptyList(),
    val availableM3uProviders: List<Provider> = emptyList(),
    val activeProviderId: Long? = null,
    val activeLiveSource: ActiveLiveSource? = null,
    val isSyncing: Boolean = false,
    val syncProgress: String? = null,
    val syncingProviderName: String? = null,
    val syncStartedAt: Long = 0L,
    val syncSectionLabel: String? = null,
    val syncCanCancel: Boolean = false,
    val userMessage: String? = null,
    val syncWarningsByProvider: Map<Long, List<String>> = emptyMap(),
    val xtreamLiveOnboardingPhaseByProvider: Map<Long, String> = emptyMap(),
    val xtreamLiveOnboardingByProvider: Map<Long, XtreamLiveOnboardingUiModel> = emptyMap(),
    val xtreamIndexSectionStatusByProvider: Map<Long, Map<String, ProviderCatalogCountStatus>> = emptyMap(),
    val diagnosticsByProvider: Map<Long, ProviderDiagnosticsUiModel> = emptyMap(),
    val databaseMaintenance: DatabaseMaintenanceUiModel? = null,
    val parentalControlLevel: Int = 0,
    val hasParentalPin: Boolean = false,
    val appLanguage: String = "system",
    val appLandingDestination: AppLandingDestination = AppLandingDestination.HOME,
    val appTopLevelDestinations: List<AppTopLevelDestination> = AppTopLevelDestination.defaultOrder,
    val appHomeDashboardShelves: List<AppHomeDashboardShelf> = AppHomeDashboardShelf.defaultOrder,
    val appTimeFormat: AppTimeFormat = AppTimeFormat.SYSTEM,
    val appTheme: AppTheme = AppTheme.DEFAULT,
    val preferredAudioLanguage: String = "auto",
    val playerMediaSessionEnabled: Boolean = true,
    val playerBackButtonVisibility: PlayerBackButtonVisibility = PlayerBackButtonVisibility.DEFAULT,
    val playerConfirmClosePlayback: Boolean = false,
    val playerFastRetryOnTransientFailures: Boolean = false,
    val playerAudioDecoderMode: DecoderMode = DecoderMode.AUTO,
    val playerVideoDecoderMode: DecoderMode = DecoderMode.AUTO,
    val playerPlaybackBufferMode: PlaybackBufferMode = PlaybackBufferMode.AUTO,
    val playerAudioOutputPreference: AudioOutputPreference = AudioOutputPreference.AUTO,
    val playerCompatibilityMemoryEnabled: Boolean = true,
    val playerSurfaceMode: PlayerSurfaceMode = PlayerSurfaceMode.AUTO,
    val playerVodHttpProtocolMode: VodHttpProtocolMode = VodHttpProtocolMode.COMPATIBILITY_HTTP1,
    val playerPlaybackSpeed: Float = 1f,
    val playerExternalPlaybackMode: ExternalPlaybackMode = ExternalPlaybackMode.INTERNAL_PLAYER,
    val playerAudioVideoSyncEnabled: Boolean = false,
    val playerAudioVideoOffsetMs: Int = 0,
    val centerTwoSlotMultiviewLayout: Boolean = false,
    val multiViewRespectProviderConnectionLimit: Boolean = true,
    val playerControlsTimeoutSeconds: Int = 5,
    val playerLiveOverlayTimeoutSeconds: Int = 6,
    val playerLiveClockEnabled: Boolean = false,
    val playerLiveClockPosition: LiveClockPosition = LiveClockPosition.TOP_END,
    val playerLiveClockSize: LiveClockSize = LiveClockSize.MEDIUM,
    val playerLiveClockFont: LiveClockFont = LiveClockFont.DIGITAL_MONO,
    val playerNoticeTimeoutSeconds: Int = 6,
    val playerDiagnosticsTimeoutSeconds: Int = 15,
    val subtitleTextScale: Float = 1f,
    val subtitleTextColor: Int = 0xFFFFFFFF.toInt(),
    val subtitleBackgroundColor: Int = 0x80000000.toInt(),
    val pinnedSubtitleLanguages: List<String> = emptyList(),
    val playerLiveTranslationEnabled: Boolean = false,
    val playerLiveTranslationEndpoint: String = "http://10.0.2.2:8765",
    val openSubtitlesAccount: OpenSubtitlesAccount? = null,
    val isOpenSubtitlesBusy: Boolean = false,
    val openSubtitlesError: String? = null,
    val wifiMaxVideoHeight: Int? = null,
    val ethernetMaxVideoHeight: Int? = null,
    val playbackQualityPreferences: PlaybackQualityPreferences = PlaybackQualityPreferences(),
    val playerTimeshiftEnabled: Boolean = false,
    val playerTimeshiftDepthMinutes: Int = 30,
    val playerTimeshiftBackend: TimeshiftBackendPreference = TimeshiftBackendPreference.AUTOMATIC,
    val defaultStopPlaybackTimerMinutes: Int = 0,
    val defaultIdleStandbyTimerMinutes: Int = 0,
    val lastSpeedTest: InternetSpeedTestUiModel? = null,
    val isRunningInternetSpeedTest: Boolean = false,
    val isDeletingProvider: Boolean = false,
    val deleteProviderProgressMessage: String? = null,
    val deleteProviderProgressFraction: Float? = null,
    val isImportingBackup: Boolean = false,
    val backupPreview: BackupPreview? = null,
    val pendingBackupUri: String? = null,
    val backupImportPlan: BackupImportPlan = BackupImportPlan(),
    val pendingRestoreJobId: String? = null,
    val pendingRestoreProviders: List<BackupProviderReference> = emptyList(),
    val selectedRestoreProviderIndices: Set<Int> = emptySet(),
    val backupRestoreJobs: List<BackupRestoreJobStatus> = emptyList(),
    // --- Drive sync (M2) ---
    val driveAuthState: DriveAuthState = DriveAuthState.SignedOut,
    val driveSyncStatus: DriveSyncStatus = DriveSyncStatus(),
    val driveLastPushAt: Long? = null,
    val driveLastPullAt: Long? = null,
    val drivePendingSignIn: DriveSignInRequest? = null,
    val driveIsBusy: Boolean = false,
    /** Drive snapshots waiting for the user to choose one before preview/import. */
    val driveBackupOptions: List<DriveBackupSnapshot> = emptyList(),
    /** Drive snapshots shown in the explicit manage/delete screen. */
    val driveBackupManagementOptions: List<DriveBackupSnapshot> = emptyList(),
    // M3 — credentials downloaded by pullBackup, waiting to be applied
    // to providers once the import confirm completes.
    val pendingDriveCredentials: List<ProviderCredentials>? = null,
    val recordingItems: List<RecordingItem> = emptyList(),
    val recordingStorageState: RecordingStorageState = RecordingStorageState(),
    val wifiOnlyRecording: Boolean = false,
    val pauseDownloadsDuringPlayback: Boolean = false,
    val recordingPaddingBeforeMinutes: Int = 0,
    val recordingPaddingAfterMinutes: Int = 0,
    val hideStremioAddons: Boolean = false,
    val tmdbCustomApiKey: String = "",
    val tmdbLanguage: String = "es-ES",
    val tmdbConnectionStatus: TmdbConnectionStatus = TmdbConnectionStatus.IDLE,
    val isIncognitoMode: Boolean = false,
    val useXtreamTextClassification: Boolean = true,
    val xtreamBase64TextCompatibility: Boolean = false,
    val liveTvChannelMode: LiveTvChannelMode = LiveTvChannelMode.PRO,
    val liveTvAutoHideCategories: Boolean = false,
    val showLiveSourceSwitcher: Boolean = false,
    val showFavoritesCategory: Boolean = true,
    val showAllChannelsCategory: Boolean = true,
    val showRecentChannelsCategory: Boolean = true,
    val remoteShortcutPreferences: RemoteShortcutPreferences = RemoteShortcutPreferences(),
    val liveTvCategoryFilters: List<String> = emptyList(),
    val liveTvQuickFilterVisibilityMode: LiveTvQuickFilterVisibilityMode = LiveTvQuickFilterVisibilityMode.ALWAYS_VISIBLE,
    val hideDecorativeLiveRows: Boolean = true,
    val liveChannelNumberingMode: ChannelNumberingMode = ChannelNumberingMode.GROUP,
    val liveChannelGroupingMode: LiveChannelGroupingMode = LiveChannelGroupingMode.RAW_VARIANTS,
    val groupedChannelLabelMode: GroupedChannelLabelMode = GroupedChannelLabelMode.HYBRID,
    val liveVariantPreferenceMode: LiveVariantPreferenceMode = LiveVariantPreferenceMode.BALANCED,
    val movieFeaturedMode: String? = null,
    val seriesFeaturedMode: String? = null,
    val vodViewMode: VodViewMode = VodViewMode.MODERN,
    val showTraktTrendingMovies: Boolean = true,
    val showTraktPopularMovies: Boolean = true,
    val showTraktTrendingSeries: Boolean = true,
    val showTraktPopularSeries: Boolean = true,
    val vodTypeBadgeAsIcon: Boolean = false,
    val vodCategoryLoadMode: VodCategoryLoadMode = VodCategoryLoadMode.PAGED,
    val vodInfiniteScroll: Boolean = true,
    val vodPortalSearch: Boolean = true,
    val vodDuplicateHandlingMode: VodDuplicateHandlingMode = VodDuplicateHandlingMode.SHOW_ALL,
    val vodVariantPreferenceMode: VodVariantPreferenceMode = VodVariantPreferenceMode.BALANCED,
    val guideDefaultCategoryId: Long = com.sergiocunduri.fastplayer.domain.model.VirtualCategoryIds.FAVORITES,
    val guideDefaultCategoryOptions: List<Category> = emptyList(),
    val playerRefreshRateMatchingEnabled: Boolean = true,
    val preventStandbyDuringPlayback: Boolean = true,
    val zapAutoRevert: Boolean = true,
    val invertLiveZapDirection: Boolean = false,
    val autoPlayNextEpisode: Boolean = true,
    val categorySortModes: Map<ContentType, CategorySortMode> = emptyMap(),
    val hiddenCategories: List<Category> = emptyList(),
    val epgSources: List<com.sergiocunduri.fastplayer.domain.model.EpgSource> = emptyList(),
    val epgSourceAssignments: Map<Long, List<com.sergiocunduri.fastplayer.domain.model.ProviderEpgSourceAssignment>> = emptyMap(),
    val epgResolutionSummaries: Map<Long, EpgResolutionSummary> = emptyMap(),
    val refreshingEpgSourceIds: Set<Long> = emptySet(),
    val epgPendingDeleteSourceId: Long? = null,
    val epgTimeShiftMinutesByProvider: Map<Long, Int> = emptyMap(),
    val autoCheckAppUpdates: Boolean = true,
    val autoDownloadAppUpdates: Boolean = false,
    val isCheckingForUpdates: Boolean = false,
    val appUpdate: AppUpdateUiModel = AppUpdateUiModel(),
    val crashReport: CrashReportUiModel = CrashReportUiModel(),
    val viewedCrashReport: CrashReportUiModel? = null
)

enum class TmdbConnectionStatus {
    IDLE,
    TESTING,
    SUCCESS,
    MISSING_KEY,
    INVALID_KEY,
    NETWORK_ERROR,
}

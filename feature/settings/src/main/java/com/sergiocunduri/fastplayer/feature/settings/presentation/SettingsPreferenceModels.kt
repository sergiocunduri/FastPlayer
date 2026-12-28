package com.sergiocunduri.fastplayer.feature.settings.presentation

import android.content.Context
import com.sergiocunduri.fastplayer.feature.settings.R
import com.sergiocunduri.fastplayer.domain.model.LiveTvChannelMode
import com.sergiocunduri.fastplayer.domain.model.LiveTvQuickFilterVisibilityMode
import com.sergiocunduri.fastplayer.domain.model.VodViewMode
import com.sergiocunduri.fastplayer.domain.model.AppTimeFormat
import com.sergiocunduri.fastplayer.domain.model.AppTheme
import com.sergiocunduri.fastplayer.domain.model.AppHomeDashboardShelf
import com.sergiocunduri.fastplayer.domain.model.AppLandingDestination
import com.sergiocunduri.fastplayer.domain.model.AppTopLevelDestination
import com.sergiocunduri.fastplayer.domain.model.AudioOutputPreference
import com.sergiocunduri.fastplayer.domain.model.Category
import com.sergiocunduri.fastplayer.domain.model.VodCategoryLoadMode
import com.sergiocunduri.fastplayer.domain.model.ExternalPlaybackMode
import com.sergiocunduri.fastplayer.domain.model.ChannelNumberingMode
import com.sergiocunduri.fastplayer.domain.model.DecoderMode
import com.sergiocunduri.fastplayer.domain.model.GroupedChannelLabelMode
import com.sergiocunduri.fastplayer.domain.model.LiveChannelGroupingMode
import com.sergiocunduri.fastplayer.domain.model.LiveVariantPreferenceMode
import com.sergiocunduri.fastplayer.domain.model.LiveClockFont
import com.sergiocunduri.fastplayer.domain.model.LiveClockPosition
import com.sergiocunduri.fastplayer.domain.model.LiveClockSize
import com.sergiocunduri.fastplayer.domain.model.PlaybackBufferMode
import com.sergiocunduri.fastplayer.domain.model.VodDuplicateHandlingMode
import com.sergiocunduri.fastplayer.domain.model.VodHttpProtocolMode
import com.sergiocunduri.fastplayer.domain.model.VodVariantPreferenceMode
import com.sergiocunduri.fastplayer.domain.model.PlayerSurfaceMode
import com.sergiocunduri.fastplayer.domain.model.PlayerBackButtonVisibility
import com.sergiocunduri.fastplayer.domain.model.LegacyProvider as Provider
import com.sergiocunduri.fastplayer.domain.model.RemoteShortcutPreferences
import com.sergiocunduri.fastplayer.domain.model.TimeshiftBackendPreference
import com.sergiocunduri.fastplayer.domain.settings.PlaybackQualityPreferences

enum class ProviderWarningAction {
    EPG,
    MOVIES,
    SERIES
}

enum class ProviderSyncSelection {
    SYNC_NOW,
    REBUILD_INDEX,
    TV,
    MOVIES,
    SERIES,
    EPG
}

data class SettingsPreferenceSnapshot(
    val providers: List<Provider>,
    val activeProviderId: Long?,
    val parentalControlLevel: Int,
    val hasParentalPin: Boolean,
    val appLanguage: String,
    val appLandingDestination: AppLandingDestination,
    val appTopLevelDestinations: List<AppTopLevelDestination>,
    val appHomeDashboardShelves: List<AppHomeDashboardShelf>,
    val appTimeFormat: AppTimeFormat,
    val appTheme: AppTheme,
    val preferredAudioLanguage: String,
    val playerMediaSessionEnabled: Boolean,
    val playerBackButtonVisibility: PlayerBackButtonVisibility,
    val playerConfirmClosePlayback: Boolean,
    val playerFastRetryOnTransientFailures: Boolean,
    val playerAudioDecoderMode: DecoderMode,
    val playerVideoDecoderMode: DecoderMode,
    val playerPlaybackBufferMode: PlaybackBufferMode,
    val playerAudioOutputPreference: AudioOutputPreference,
    val playerCompatibilityMemoryEnabled: Boolean,
    val playerSurfaceMode: PlayerSurfaceMode,
    val playerVodHttpProtocolMode: VodHttpProtocolMode,
    val playerPlaybackSpeed: Float,
    val playerExternalPlaybackMode: ExternalPlaybackMode,
    val playerAudioVideoSyncEnabled: Boolean,
    val playerAudioVideoOffsetMs: Int,
    val centerTwoSlotMultiviewLayout: Boolean,
    val multiViewRespectProviderConnectionLimit: Boolean,
    val playerControlsTimeoutSeconds: Int,
    val playerLiveOverlayTimeoutSeconds: Int,
    val playerLiveClockEnabled: Boolean = false,
    val playerLiveClockPosition: LiveClockPosition = LiveClockPosition.TOP_END,
    val playerLiveClockSize: LiveClockSize = LiveClockSize.MEDIUM,
    val playerLiveClockFont: LiveClockFont = LiveClockFont.DIGITAL_MONO,
    val playerNoticeTimeoutSeconds: Int,
    val playerDiagnosticsTimeoutSeconds: Int,
    val subtitleTextScale: Float,
    val subtitleTextColor: Int,
    val subtitleBackgroundColor: Int,
    val pinnedSubtitleLanguages: List<String> = emptyList(),
    val playerLiveTranslationEnabled: Boolean,
    val playerLiveTranslationEndpoint: String,
    val wifiMaxVideoHeight: Int?,
    val ethernetMaxVideoHeight: Int?,
    val playbackQualityPreferences: PlaybackQualityPreferences = PlaybackQualityPreferences(),
    val playerTimeshiftEnabled: Boolean,
    val playerTimeshiftDepthMinutes: Int,
    val playerTimeshiftBackend: TimeshiftBackendPreference,
    val defaultStopPlaybackTimerMinutes: Int,
    val defaultIdleStandbyTimerMinutes: Int,
    val lastSpeedTestMegabits: Double?,
    val lastSpeedTestTimestamp: Long?,
    val lastSpeedTestTransport: String?,
    val lastSpeedTestRecommendedHeight: Int?,
    val lastSpeedTestEstimated: Boolean,
    val hideStremioAddons: Boolean = false,
    val tmdbCustomApiKey: String = "",
    val tmdbLanguage: String = "es-ES",
    val isIncognitoMode: Boolean,
    val useXtreamTextClassification: Boolean,
    val xtreamBase64TextCompatibility: Boolean,
    val liveTvChannelMode: LiveTvChannelMode,
    val liveTvAutoHideCategories: Boolean,
    val showLiveSourceSwitcher: Boolean,
    val showFavoritesCategory: Boolean,
    val showAllChannelsCategory: Boolean,
    val showRecentChannelsCategory: Boolean,
    val remoteShortcutPreferences: RemoteShortcutPreferences,
    val liveTvCategoryFilters: List<String>,
    val liveTvQuickFilterVisibilityMode: LiveTvQuickFilterVisibilityMode,
    val hideDecorativeLiveRows: Boolean,
    val liveChannelNumberingMode: ChannelNumberingMode,
    val liveChannelGroupingMode: LiveChannelGroupingMode,
    val groupedChannelLabelMode: GroupedChannelLabelMode,
    val liveVariantPreferenceMode: LiveVariantPreferenceMode,
    val movieFeaturedMode: String? = null,
    val seriesFeaturedMode: String? = null,
    val vodViewMode: VodViewMode,
    val showTraktTrendingMovies: Boolean = true,
    val showTraktPopularMovies: Boolean = true,
    val showTraktTrendingSeries: Boolean = true,
    val showTraktPopularSeries: Boolean = true,
    val vodTypeBadgeAsIcon: Boolean,
    val vodCategoryLoadMode: VodCategoryLoadMode,
    val vodInfiniteScroll: Boolean,
    val vodPortalSearch: Boolean = true,
    val vodDuplicateHandlingMode: VodDuplicateHandlingMode,
    val vodVariantPreferenceMode: VodVariantPreferenceMode,
    val guideDefaultCategoryId: Long,
    val guideDefaultCategoryOptions: List<Category>,
    val playerRefreshRateMatchingEnabled: Boolean = true,
    val preventStandbyDuringPlayback: Boolean,
    val zapAutoRevert: Boolean,
    val invertLiveZapDirection: Boolean = false,
    val autoPlayNextEpisode: Boolean,
    val autoCheckAppUpdates: Boolean,
    val autoDownloadAppUpdates: Boolean,
    val lastAppUpdateCheckAt: Long?,
    val cachedAppUpdateVersionName: String?,
    val cachedAppUpdateVersionCode: Int?,
    val cachedAppUpdateReleaseUrl: String?,
    val cachedAppUpdateDownloadUrl: String?,
    val cachedAppUpdateDownloadSha256: String?,
    val cachedAppUpdateReleaseNotes: String,
    val cachedAppUpdatePublishedAt: String?
)

fun ProviderSyncSelection.label(context: Context): String = when (this) {
    ProviderSyncSelection.SYNC_NOW -> context.getString(R.string.settings_sync_option_sync_now)
    ProviderSyncSelection.REBUILD_INDEX -> context.getString(R.string.settings_sync_option_rebuild_index)
    ProviderSyncSelection.TV -> context.getString(R.string.settings_sync_option_tv)
    ProviderSyncSelection.MOVIES -> context.getString(R.string.settings_sync_option_movies)
    ProviderSyncSelection.SERIES -> context.getString(R.string.settings_sync_option_series)
    ProviderSyncSelection.EPG -> context.getString(R.string.settings_sync_option_epg)
}

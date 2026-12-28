package com.sergiocunduri.fastplayer.feature.settings.presentation

import com.google.common.truth.Truth.assertThat
import com.sergiocunduri.fastplayer.domain.model.AppHomeDashboardShelf
import com.sergiocunduri.fastplayer.domain.model.AppLandingDestination
import com.sergiocunduri.fastplayer.domain.model.AppTimeFormat
import com.sergiocunduri.fastplayer.domain.model.AppTheme
import com.sergiocunduri.fastplayer.domain.model.AppTopLevelDestination
import com.sergiocunduri.fastplayer.domain.model.AudioOutputPreference
import com.sergiocunduri.fastplayer.domain.model.ChannelNumberingMode
import com.sergiocunduri.fastplayer.domain.model.DecoderMode
import com.sergiocunduri.fastplayer.domain.model.ExternalPlaybackMode
import com.sergiocunduri.fastplayer.domain.model.GroupedChannelLabelMode
import com.sergiocunduri.fastplayer.domain.model.LiveChannelGroupingMode
import com.sergiocunduri.fastplayer.domain.model.LiveTvChannelMode
import com.sergiocunduri.fastplayer.domain.model.LiveTvQuickFilterVisibilityMode
import com.sergiocunduri.fastplayer.domain.model.LiveVariantPreferenceMode
import com.sergiocunduri.fastplayer.domain.model.PlaybackBufferMode
import com.sergiocunduri.fastplayer.domain.model.PlayerSurfaceMode
import com.sergiocunduri.fastplayer.domain.model.PlayerBackButtonVisibility
import com.sergiocunduri.fastplayer.domain.model.RemoteShortcutPreferences
import com.sergiocunduri.fastplayer.domain.model.TimeshiftBackendPreference
import com.sergiocunduri.fastplayer.domain.model.VodCategoryLoadMode
import com.sergiocunduri.fastplayer.domain.model.VodDuplicateHandlingMode
import com.sergiocunduri.fastplayer.domain.model.VodHttpProtocolMode
import com.sergiocunduri.fastplayer.domain.model.VodVariantPreferenceMode
import com.sergiocunduri.fastplayer.domain.model.VodViewMode
import org.junit.Test

class SettingsPreferenceSnapshotMapperTest {
    @Test
    fun `applying snapshot marks cached newer release as available`() {
        val snapshot = cachedReleaseSnapshot()

        val mappedState = SettingsUiState().applyPreferenceSnapshot(
            snapshot = snapshot,
            isRemoteVersionNewer = { versionCode, versionName, publishedAt ->
                versionCode == 42 &&
                    versionName == "9.9.9" &&
                    publishedAt == "2026-08-30T00:00:00Z"
            }
        )

        assertThat(mappedState.appUpdate.isUpdateAvailable).isTrue()
        assertThat(mappedState.liveTvAutoHideCategories).isFalse()
        assertThat(mappedState.invertLiveZapDirection).isTrue()
        assertThat(mappedState.appTheme).isEqualTo(AppTheme.M3_PURPLE)
        assertThat(mappedState.vodTypeBadgeAsIcon).isTrue()
        assertThat(mappedState.playerBackButtonVisibility)
            .isEqualTo(PlayerBackButtonVisibility.ALWAYS)
    }

    private fun cachedReleaseSnapshot() = SettingsPreferenceSnapshot(
        providers = emptyList(),
        activeProviderId = null,
        parentalControlLevel = 0,
        hasParentalPin = false,
        appLanguage = "system",
        appLandingDestination = AppLandingDestination.HOME,
        appTopLevelDestinations = AppTopLevelDestination.defaultOrder,
        appHomeDashboardShelves = AppHomeDashboardShelf.defaultOrder,
        appTimeFormat = AppTimeFormat.SYSTEM,
        appTheme = AppTheme.M3_PURPLE,
        preferredAudioLanguage = "auto",
        playerMediaSessionEnabled = true,
        playerBackButtonVisibility = PlayerBackButtonVisibility.ALWAYS,
        playerConfirmClosePlayback = false,
        playerFastRetryOnTransientFailures = false,
        playerAudioDecoderMode = DecoderMode.AUTO,
        playerVideoDecoderMode = DecoderMode.AUTO,
        playerPlaybackBufferMode = PlaybackBufferMode.AUTO,
        playerAudioOutputPreference = AudioOutputPreference.AUTO,
        playerCompatibilityMemoryEnabled = true,
        playerSurfaceMode = PlayerSurfaceMode.AUTO,
        playerVodHttpProtocolMode = VodHttpProtocolMode.COMPATIBILITY_HTTP1,
        playerPlaybackSpeed = 1f,
        playerExternalPlaybackMode = ExternalPlaybackMode.INTERNAL_PLAYER,
        playerAudioVideoSyncEnabled = false,
        playerAudioVideoOffsetMs = 0,
        centerTwoSlotMultiviewLayout = false,
        multiViewRespectProviderConnectionLimit = true,
        playerControlsTimeoutSeconds = 5,
        playerLiveOverlayTimeoutSeconds = 4,
        playerNoticeTimeoutSeconds = 6,
        playerDiagnosticsTimeoutSeconds = 15,
        subtitleTextScale = 1f,
        subtitleTextColor = 0xFFFFFFFF.toInt(),
        subtitleBackgroundColor = 0x80000000.toInt(),
        playerLiveTranslationEnabled = false,
        playerLiveTranslationEndpoint = "http://10.0.2.2:8765",
        wifiMaxVideoHeight = null,
        ethernetMaxVideoHeight = null,
        playerTimeshiftEnabled = false,
        playerTimeshiftDepthMinutes = 30,
        playerTimeshiftBackend = TimeshiftBackendPreference.AUTOMATIC,
        defaultStopPlaybackTimerMinutes = 0,
        defaultIdleStandbyTimerMinutes = 0,
        lastSpeedTestMegabits = null,
        lastSpeedTestTimestamp = null,
        lastSpeedTestTransport = null,
        lastSpeedTestRecommendedHeight = null,
        lastSpeedTestEstimated = false,
        isIncognitoMode = false,
        useXtreamTextClassification = true,
        xtreamBase64TextCompatibility = false,
        liveTvChannelMode = LiveTvChannelMode.PRO,
        liveTvAutoHideCategories = false,
        showLiveSourceSwitcher = false,
        showFavoritesCategory = true,
        showAllChannelsCategory = true,
        showRecentChannelsCategory = true,
        remoteShortcutPreferences = RemoteShortcutPreferences(),
        liveTvCategoryFilters = emptyList(),
        liveTvQuickFilterVisibilityMode = LiveTvQuickFilterVisibilityMode.ALWAYS_VISIBLE,
        hideDecorativeLiveRows = true,
        liveChannelNumberingMode = ChannelNumberingMode.GROUP,
        liveChannelGroupingMode = LiveChannelGroupingMode.RAW_VARIANTS,
        groupedChannelLabelMode = GroupedChannelLabelMode.HYBRID,
        liveVariantPreferenceMode = LiveVariantPreferenceMode.BALANCED,
        vodViewMode = VodViewMode.MODERN,
        vodTypeBadgeAsIcon = true,
        vodCategoryLoadMode = VodCategoryLoadMode.PAGED,
        vodInfiniteScroll = true,
        vodDuplicateHandlingMode = VodDuplicateHandlingMode.SHOW_ALL,
        vodVariantPreferenceMode = VodVariantPreferenceMode.BALANCED,
        guideDefaultCategoryId = -1L,
        guideDefaultCategoryOptions = emptyList(),
        preventStandbyDuringPlayback = true,
        zapAutoRevert = true,
        invertLiveZapDirection = true,
        autoPlayNextEpisode = true,
        autoCheckAppUpdates = true,
        autoDownloadAppUpdates = false,
        lastAppUpdateCheckAt = 1_777_777_777_000L,
        cachedAppUpdateVersionName = "9.9.9",
        cachedAppUpdateVersionCode = 42,
        cachedAppUpdateReleaseUrl = "https://example.test/releases/9.9.9",
        cachedAppUpdateDownloadUrl = "https://example.test/downloads/9.9.9.apk",
        cachedAppUpdateDownloadSha256 = "abc123",
        cachedAppUpdateReleaseNotes = "Cached release notes",
        cachedAppUpdatePublishedAt = "2026-08-30T00:00:00Z"
    )
}

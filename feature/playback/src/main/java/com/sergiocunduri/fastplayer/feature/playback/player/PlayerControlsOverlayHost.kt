package com.sergiocunduri.fastplayer.feature.playback.player

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.sergiocunduri.fastplayer.feature.playback.R
import com.sergiocunduri.fastplayer.feature.playback.cast.CastConnectionState
import com.sergiocunduri.fastplayer.feature.playback.player.overlay.PlayerControlsOverlay
import com.sergiocunduri.fastplayer.feature.playback.player.overlay.PlayerResolutionBadge
import com.sergiocunduri.fastplayer.feature.playback.player.overlay.PlayerSleepTimerWarningOverlay
import com.sergiocunduri.fastplayer.domain.model.Channel
import com.sergiocunduri.fastplayer.domain.model.RecordingStatus
import com.sergiocunduri.fastplayer.domain.model.VideoFormat
import com.sergiocunduri.fastplayer.player.PLAYER_TRACK_AUTO_ID
import com.sergiocunduri.fastplayer.player.PlayerEngine
import com.sergiocunduri.fastplayer.player.PlayerTrack

/**
 * Owns the player controls' high-frequency transport state at the overlay boundary.
 *
 * Keeping position and duration collection here prevents the screen coordinator from
 * also owning the controls' realtime state while we continue decomposing PlayerScreen.
 */
@Composable
internal fun PlayerControlsOverlayHost(
    playerEngine: PlayerEngine,
    viewModel: PlayerViewModel,
    visible: Boolean,
    title: String,
    contentType: String,
    modifier: Modifier = Modifier,
    isCatchUpPlayback: Boolean = false,
    onlineSubtitleSearchAvailable: Boolean = false,
    isPlaying: Boolean,
    currentChannel: Channel?,
    currentChannelName: String?,
    displayChannelNumber: Int,
    aspectRatioLabel: String,
    playButtonFocusRequester: FocusRequester,
    vodPanelOpenerFocus: VodPanelOpenerFocus,
    quickActionsFocusRequester: FocusRequester,
    onOpenArchive: () -> Unit,
    onOpenSubtitleTracks: () -> Unit,
    onOpenAudioTracks: () -> Unit,
    onOpenVideoTracks: () -> Unit,
    onOpenPlaybackSpeed: () -> Unit,
    onOpenStopPlaybackTimer: () -> Unit,
    onOpenIdleStandbyTimer: () -> Unit,
    onOpenAudioVideoSync: () -> Unit,
    onOpenEpisodes: () -> Unit,
    onOpenChapters: () -> Unit = {},
    onOpenPlaybackSettings: () -> Unit = {},
    modalVisible: Boolean = false,
    showChapterSheet: Boolean = false,
    showPlaybackSettingsSheet: Boolean = false,
    onDismissVodSheet: () -> Unit = {},
    onOpenSplitScreen: () -> Unit,
    onEnterPictureInPicture: () -> Unit,
    onRunRecordingAction: (() -> Unit) -> Unit,
    onOpenCastRouteChooser: () -> Unit,
    onScheduleByTime: () -> Unit = {},
    showBackButton: Boolean = false,
    onBackToMenu: () -> Unit = {}
) {
    val observeControls = visible || showChapterSheet || showPlaybackSettingsSheet
    val currentPosition by playerEngine.currentPosition.collectAsControlsState(observeControls)
    val duration by playerEngine.duration.collectAsControlsState(observeControls)
    val chapters by playerEngine.chapters.collectAsControlsState(observeControls)
    val currentProgram by viewModel.currentProgram.collectAsControlsState(observeControls)
    val playbackTitle by viewModel.playbackTitle.collectAsControlsState(observeControls)
    val currentSeries by viewModel.currentSeries.collectAsControlsState(observeControls)
    val currentEpisode by viewModel.currentEpisode.collectAsControlsState(observeControls)
    val nextEpisode by viewModel.nextEpisode.collectAsControlsState(observeControls)
    val availableAudioTracks by viewModel.availableAudioTracks.collectAsControlsState(observeControls)
    val availableSubtitleTracks by viewModel.availableSubtitleTracks.collectAsControlsState(observeControls)
    val stremioSubtitlePickerState by viewModel.stremioSubtitlePickerState.collectAsControlsState(observeControls)
    val availableVideoQualities by viewModel.availableVideoQualities.collectAsControlsState(observeControls)
    val liveTranslationAvailable by viewModel.liveTranslationAvailable.collectAsControlsState(observeControls)
    val currentChannelRecording by viewModel.currentChannelRecording.collectAsControlsState(observeControls)
    val isMuted by viewModel.isMuted.collectAsControlsState(observeControls)
    val mediaTitle by viewModel.mediaTitle.collectAsControlsState(observeControls)
    val playbackSpeed by viewModel.playbackSpeed.collectAsControlsState(observeControls)
    val aspectRatio by viewModel.aspectRatio.collectAsControlsState(observeControls)
    val audioVideoSyncEnabled by viewModel.audioVideoSyncEnabled.collectAsControlsState(observeControls)
    val castConnectionState by viewModel.castConnectionState.collectAsControlsState(observeControls)
    val seekPreview by viewModel.seekPreview.collectAsControlsState(observeControls)
    val tmdbOverlayMetadata by viewModel.tmdbOverlayMetadata.collectAsControlsState(observeControls)
    val relatedMovies by viewModel.relatedMovies.collectAsControlsState(observeControls)
    val timeshiftUiState by viewModel.timeshiftUiState.collectAsControlsState(observeControls)
    val sleepTimerUiState by viewModel.sleepTimerUiState.collectAsControlsState(observeControls)
    val currentSeriesSeasons = remember(currentSeries) {
        currentSeries?.seasons.sanitizedForPlayer()
    }
    val activeSeason = remember(currentSeriesSeasons, currentEpisode) {
        val seasonNum = currentEpisode?.seasonNumber
        currentSeriesSeasons?.firstOrNull { it.seasonNumber == seasonNum }
            ?: currentSeriesSeasons?.firstOrNull { it.episodes.isNotEmpty() }
    }
    val previousEpisode = remember(currentSeries, currentEpisode) {
        val series = currentSeries
        val episode = currentEpisode
        if (series != null && episode != null) findPreviousEpisode(series, episode) else null
    }
    val canOpenEpisodePicker = contentType == "SERIES_EPISODE" &&
        currentSeriesSeasons?.any { it.episodes.isNotEmpty() } == true

    val videoFormat by viewModel.videoFormat.collectAsControlsState(observeControls)
    val vodBadges = remember(videoFormat) { vodStreamBadges(videoFormat) }
    val vodTitle = playbackTitle.ifBlank { title }
    val vodEpisodeHeader = remember(currentEpisode, contentType, vodTitle) {
        currentEpisode?.takeIf { contentType == "SERIES_EPISODE" }?.let { buildVodEpisodeHeader(it, vodTitle) }
    }
    // The chips already say season and episode, so the "S01E01" marker is dropped from the title.
    val vodDisplayTitle = remember(vodTitle, vodEpisodeHeader) {
        val header = vodEpisodeHeader
        if (header != null && header.seasonNumber > 0 && header.episodeNumber > 0) {
            stripEpisodeMarker(vodTitle, header.seasonNumber, header.episodeNumber)
        } else {
            vodTitle
        }
    }

    val isCastConnected = castConnectionState == CastConnectionState.CONNECTED
    val vodOverlayState = buildVodOverlayState(
        contentType = contentType,
        isCatchUpPlayback = isCatchUpPlayback,
        chapters = chapters,
        currentPositionMs = currentPosition,
        showEpisodesAction = canOpenEpisodePicker,
        hasPreviousEpisode = previousEpisode != null,
        hasNextEpisode = nextEpisode != null,
        subtitleTrackCount = availableSubtitleTracks.size,
        showStremioSubtitleAction = stremioSubtitlePickerState.enabled,
        audioTrackCount = availableAudioTracks.size,
        videoQualityCount = availableVideoQualities.size,
        audioVideoSyncEnabled = audioVideoSyncEnabled,
        onlineSubtitleSearchAvailable = onlineSubtitleSearchAvailable,
        showExternalPlayerAction = false,
        isCastConnected = isCastConnected
    )

    if (vodOverlayState.isVod) {
        CompositionLocalProvider(LocalVodTooltipsSuppressed provides modalVisible) {
        VodPlayerControlsOverlay(
            visible = visible,
            title = vodDisplayTitle,
            overlayState = vodOverlayState,
            episodeHeader = vodEpisodeHeader,
            tmdbMetadata = tmdbOverlayMetadata,
            fallbackPlot = currentEpisode?.plot,
            badges = vodBadges,
            isPlaying = isPlaying,
            currentPositionMs = currentPosition,
            durationMs = duration,
            playbackSpeed = playbackSpeed,
            seekPreview = seekPreview,
            playButtonFocusRequester = playButtonFocusRequester,
            panelOpenerFocus = vodPanelOpenerFocus,
            onTogglePlayPause = { if (isPlaying) viewModel.pause() else viewModel.play() },
            onSeekBackward = viewModel::seekBackward,
            onSeekForward = viewModel::seekForward,
            onPreviousChapter = {
                previousChapterTarget(vodOverlayState.chapters, currentPosition)?.let(viewModel::seekTo)
            },
            onNextChapter = {
                nextChapterTarget(vodOverlayState.chapters, currentPosition)?.let(viewModel::seekTo)
            },
            onOpenChapters = onOpenChapters,
            onOpenEpisodes = onOpenEpisodes,
            onPlayPreviousEpisode = {
                previousEpisode?.let(viewModel::playEpisodeFromNavigation)
            },
            onPlayNextEpisode = {
                nextEpisode?.let(viewModel::playEpisodeFromNavigation)
            },
            seasonNumber = activeSeason?.seasonNumber ?: currentEpisode?.seasonNumber ?: 0,
            seasonEpisodes = activeSeason?.episodes.orEmpty(),
            currentEpisodeId = currentEpisode?.id,
            seriesPosterUrl = currentSeries?.posterUrl ?: currentSeries?.backdropUrl,
            onPlayEpisode = viewModel::playEpisodeFromNavigation,
            relatedMovies = relatedMovies,
            onPlayRelatedMovie = viewModel::playRelatedMovie,
            onOpenSubtitleTracks = onOpenSubtitleTracks,
            onOpenAudioTracks = onOpenAudioTracks,
            onOpenSettings = onOpenPlaybackSettings,
            onSeekToPosition = viewModel::seekTo,
            onSetScrubbingMode = viewModel::setScrubbingMode,
            onSeekPreviewPositionChanged = viewModel::updateSeekPreview,
            onUserInteraction = {
                viewModel.notifyUserActivity()
                viewModel.refreshControlsAutoHide()
            },
            modifier = modifier
        )
        }

        if (showChapterSheet) {
            VodChapterSheet(
                chapters = vodOverlayState.chapters,
                selectedChapterIndex = vodOverlayState.currentChapter?.index,
                onSelectChapter = { chapter ->
                    viewModel.seekTo(chapter.startTimeMs)
                    onDismissVodSheet()
                },
                onDismiss = onDismissVodSheet,
            )
        }
        if (showPlaybackSettingsSheet) {
            val hostContext = androidx.compose.ui.platform.LocalContext.current
            VodPlaybackSettingsSheet(
                state = vodOverlayState,
                playbackSpeed = playbackSpeed,
                aspectRatio = aspectRatio,
                stopTimerMinutes = sleepTimerUiState.stopTimerMinutes,
                idleTimerMinutes = sleepTimerUiState.idleTimerMinutes,
                isMuted = isMuted,
                isCastConnected = isCastConnected,
                onOpenVideoTracks = onOpenVideoTracks,
                onOpenAudioVideoSync = onOpenAudioVideoSync,
                onSelectSpeed = viewModel::setPlaybackSpeed,
                onSelectStopTimer = { minutes ->
                    viewModel.notifyUserActivity()
                    viewModel.setStopPlaybackTimer(minutes)
                },
                onSelectIdleTimer = { minutes ->
                    viewModel.notifyUserActivity()
                    viewModel.setIdleStandbyTimer(minutes)
                },
                onSelectAspectRatio = viewModel::setAspectRatio,
                onToggleMute = viewModel::toggleMute,
                onEnterPictureInPicture = onEnterPictureInPicture,
                onOpenExternalPlayer = { viewModel.openCurrentStreamInExternalPlayer(hostContext) },
                onOpenSplitScreen = onOpenSplitScreen,
                onCast = { viewModel.castCurrentMedia(onOpenCastRouteChooser) },
                onStopCasting = viewModel::stopCasting,
                onDismiss = onDismissVodSheet,
            )
        }
    } else {
        PlayerControlsOverlay(
            visible = visible,
            title = playbackTitle.ifBlank { title },
            contentType = contentType,
            isCatchUpPlayback = isCatchUpPlayback,
            isPlaying = isPlaying,
            currentProgram = currentProgram,
            currentChannel = currentChannel,
            currentChannelName = currentChannelName,
            displayChannelNumber = displayChannelNumber,
            currentPosition = currentPosition,
            duration = duration,
            aspectRatioLabel = aspectRatioLabel,
            subtitleTrackCount = availableSubtitleTracks.size,
            liveTranslationAvailable = liveTranslationAvailable,
            audioTrackCount = availableAudioTracks.size,
            videoQualityCount = availableVideoQualities.size,
            currentRecordingStatus = currentChannelRecording?.status,
            isMuted = isMuted,
            playbackSpeed = playbackSpeed,
            mediaTitle = mediaTitle,
            sleepTimerUiState = sleepTimerUiState,
            timeshiftUiState = timeshiftUiState,
            playButtonFocusRequester = playButtonFocusRequester,
            quickActionsFocusRequester = quickActionsFocusRequester,
            modifier = modifier,
            onClose = viewModel::toggleControls,
            onTogglePlayPause = { if (isPlaying) viewModel.pause() else viewModel.play() },
            onSeekBackward = viewModel::seekBackward,
            onSeekForward = viewModel::seekForward,
            onRestartProgram = viewModel::restartCurrentProgram,
            onOpenArchive = onOpenArchive,
            onStartRecording = { onRunRecordingAction(viewModel::startManualRecording) },
            onStopRecording = viewModel::stopCurrentRecording,
            onScheduleRecording = { onRunRecordingAction(viewModel::scheduleRecording) },
            onScheduleDailyRecording = { onRunRecordingAction(viewModel::scheduleDailyRecording) },
            onScheduleWeeklyRecording = { onRunRecordingAction(viewModel::scheduleWeeklyRecording) },
            onScheduleByTime = onScheduleByTime,
            onToggleAspectRatio = viewModel::toggleAspectRatio,
            onOpenSubtitleTracks = onOpenSubtitleTracks,
            onOpenAudioTracks = onOpenAudioTracks,
            onOpenVideoTracks = onOpenVideoTracks,
            onOpenPlaybackSpeed = onOpenPlaybackSpeed,
            onOpenStopPlaybackTimer = onOpenStopPlaybackTimer,
            onOpenIdleStandbyTimer = onOpenIdleStandbyTimer,
            onOpenAudioVideoSync = onOpenAudioVideoSync,
            audioVideoSyncEnabled = audioVideoSyncEnabled,
            showEpisodesAction = canOpenEpisodePicker,
            onOpenEpisodes = onOpenEpisodes,
            onOpenSplitScreen = onOpenSplitScreen,
            onEnterPictureInPicture = onEnterPictureInPicture,
            onToggleMute = viewModel::toggleMute,
            isCastConnected = isCastConnected,
            onCast = { viewModel.castCurrentMedia(onOpenCastRouteChooser) },
            onStopCasting = viewModel::stopCasting,
            onSeekToLiveEdge = viewModel::seekToLiveEdge,
            onSeekToPosition = viewModel::seekTo,
            onSetScrubbingMode = viewModel::setScrubbingMode,
            seekPreview = seekPreview,
            onSeekPreviewPositionChanged = viewModel::updateSeekPreview,
            onUserInteraction = {
                viewModel.notifyUserActivity()
                viewModel.refreshControlsAutoHide()
            },
            showBackButton = showBackButton,
            onBackToMenu = onBackToMenu
        )
    }
}

@Composable
internal fun PlayerRecordingIndicatorHost(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier
) {
    val currentChannelRecording by viewModel.currentChannelRecording.collectAsStateWithLifecycle()
    if (currentChannelRecording?.status != RecordingStatus.RECORDING) return

    val recordingPulse = rememberInfiniteTransition(label = "recordingPulse")
    val recordingAlpha by recordingPulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "recordingAlpha"
    )
    Row(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(Color(0xFFFF4D4F).copy(alpha = recordingAlpha), RoundedCornerShape(999.dp))
        )
        Text(
            text = stringResource(R.string.settings_recording_status_recording),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
        )
    }
}

@Composable
internal fun PlayerSleepTimerWarningHost(
    viewModel: PlayerViewModel,
    isInPictureInPictureMode: Boolean,
    modifier: Modifier = Modifier
) {
    if (isInPictureInPictureMode) return
    val sleepTimerUiState by viewModel.sleepTimerUiState.collectAsStateWithLifecycle()
    PlayerSleepTimerWarningOverlay(
        state = sleepTimerUiState,
        modifier = modifier,
        onExtendStopTimer = viewModel::extendStopPlaybackTimer,
        onDisableStopTimer = viewModel::disableStopPlaybackTimer,
        onExtendIdleTimer = viewModel::extendIdleStandbyTimer,
        onDisableIdleTimer = viewModel::disableIdleStandbyTimer
    )
}

@Composable
internal fun PlayerResolutionBadgeHost(
    viewModel: PlayerViewModel,
    streamUrl: String,
    videoFormat: VideoFormat,
    controlsVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val videoTracks by viewModel.availableVideoQualities.collectAsStateWithLifecycle()
    val resolutionBadgeLabel = buildResolutionBadgeLabel(
        videoFormat = videoFormat,
        videoTracks = videoTracks,
        autoResolutionLabel = stringResource(R.string.player_resolution_auto_label, videoFormat.resolutionLabel)
    )
    var showResolution by remember(streamUrl) { mutableStateOf(false) }
    var lastResolutionBadgeLabel by remember(streamUrl) { mutableStateOf<String?>(null) }

    LaunchedEffect(resolutionBadgeLabel) {
        val nextLabel = resolutionBadgeLabel ?: run {
            showResolution = false
            lastResolutionBadgeLabel = null
            return@LaunchedEffect
        }
        if (nextLabel == lastResolutionBadgeLabel) return@LaunchedEffect
        lastResolutionBadgeLabel = nextLabel
        showResolution = true
        kotlinx.coroutines.delay(3000)
        if (lastResolutionBadgeLabel == nextLabel) showResolution = false
    }

    PlayerResolutionBadge(
        visible = showResolution && !controlsVisible && resolutionBadgeLabel != null,
        resolutionLabel = resolutionBadgeLabel.orEmpty(),
        modifier = modifier
    )
}

private fun buildResolutionBadgeLabel(
    videoFormat: VideoFormat,
    videoTracks: List<PlayerTrack>,
    autoResolutionLabel: String
): String? {
    if (videoFormat.isEmpty) return null
    val selectedTrack = videoTracks.firstOrNull(PlayerTrack::isSelected)
    val label = if (selectedTrack == null || selectedTrack.id == PLAYER_TRACK_AUTO_ID) {
        autoResolutionLabel
    } else {
        selectedTrack.name
    }
    val frameRateLabel = videoFormat.frameRateLabel ?: return label
    return "$label · ${frameRateLabel}fps"
}

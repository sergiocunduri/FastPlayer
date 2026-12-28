package com.sergiocunduri.fastplayer.feature.playback.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sergiocunduri.fastplayer.core.ui.design.AppColors
import com.sergiocunduri.fastplayer.core.ui.interaction.TvClickableSurface
import com.sergiocunduri.fastplayer.domain.model.Episode
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.model.titleOrCode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.sergiocunduri.fastplayer.core.ui.design.LocalAppSpacing
import com.sergiocunduri.fastplayer.domain.repository.TmdbEnrichedMetadata
import com.sergiocunduri.fastplayer.feature.playback.R

@Composable
internal fun VodPlayerControlsOverlay(
    visible: Boolean,
    title: String,
    overlayState: VodOverlayState,
    episodeHeader: VodEpisodeHeader?,
    tmdbMetadata: TmdbEnrichedMetadata? = null,
    fallbackPlot: String? = null,
    badges: List<String>,
    isPlaying: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    playbackSpeed: Float,
    seekPreview: SeekPreviewState,
    playButtonFocusRequester: FocusRequester,
    panelOpenerFocus: VodPanelOpenerFocus = remember { VodPanelOpenerFocus() },
    onTogglePlayPause: () -> Unit,
    onSeekBackward: () -> Unit,
    onSeekForward: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onOpenChapters: () -> Unit,
    onOpenEpisodes: () -> Unit,
    onPlayPreviousEpisode: () -> Unit = {},
    onPlayNextEpisode: () -> Unit = {},
    seasonNumber: Int = 0,
    seasonEpisodes: List<Episode> = emptyList(),
    currentEpisodeId: Long? = null,
    seriesPosterUrl: String? = null,
    onPlayEpisode: (Episode) -> Unit = {},
    relatedMovies: List<Movie> = emptyList(),
    onPlayRelatedMovie: (Movie) -> Unit = {},
    onOpenSubtitleTracks: () -> Unit,
    onOpenAudioTracks: () -> Unit,
    onOpenSettings: () -> Unit,
    onSeekToPosition: (Long) -> Unit,
    onSetScrubbingMode: (Boolean) -> Unit,
    onSeekPreviewPositionChanged: (Long?) -> Unit,
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = LocalAppSpacing.current
    val timelineFocusRequester = remember { FocusRequester() }
    val railFocusRequester = remember { FocusRequester() }
    val hasBottomRail = seasonEpisodes.isNotEmpty() || relatedMovies.isNotEmpty()
    val vodControlsLabel = stringResource(R.string.player_vod_controls)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event ->
                    if (event.nativeKeyEvent.action == android.view.KeyEvent.ACTION_DOWN) {
                        onUserInteraction()
                    }
                    false
                }
                .semantics { contentDescription = vodControlsLabel }
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .fillMaxHeight(VOD_SCRIM_TOP_END)
                    .background(VodTopScrimBrush)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .fillMaxHeight(1f - VOD_SCRIM_BOTTOM_START)
                    .background(VodBottomScrimBrush)
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xl),
                verticalAlignment = Alignment.Top
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    VodHeader(
                        title = title,
                        episode = episodeHeader,
                        currentChapter = overlayState.currentChapter,
                        tmdbMetadata = tmdbMetadata,
                        fallbackPlot = fallbackPlot,
                    )
                }
                VodBadges(
                    badges = badges,
                    modifier = Modifier.padding(top = VOD_OVERLAY_VERTICAL_PADDING, end = VOD_OVERLAY_HORIZONTAL_PADDING)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = VOD_OVERLAY_HORIZONTAL_PADDING, vertical = VOD_OVERLAY_VERTICAL_PADDING),
                verticalArrangement = Arrangement.spacedBy(VOD_OVERLAY_ROW_GAP)
            ) {
                VodEndsAtRow(positionMs = currentPositionMs, durationMs = durationMs, playbackSpeed = playbackSpeed)
                VodTimeline(
                    chapters = overlayState.chapters,
                    currentChapter = overlayState.currentChapter,
                    currentPositionMs = currentPositionMs,
                    durationMs = durationMs,
                    timelineFocusRequester = timelineFocusRequester,
                    playButtonFocusRequester = playButtonFocusRequester,
                    onSeekToPosition = onSeekToPosition,
                    onSetScrubbingMode = onSetScrubbingMode,
                    onSeekPreviewPositionChanged = onSeekPreviewPositionChanged,
                    onUserInteraction = onUserInteraction
                )
                VodTimeRow(positionMs = currentPositionMs, durationMs = durationMs)

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(VOD_BUTTON_ROW_HEIGHT)
                        .focusProperties {
                            up = timelineFocusRequester
                            if (hasBottomRail) down = railFocusRequester
                        },
                ) {
                    val transportCount = if (overlayState.showChapterSkipActions) 5 else 3
                    val actionCount = 1 + listOf(
                        overlayState.showPreviousEpisodeAction,
                        overlayState.showNextEpisodeAction,
                        overlayState.showAudioAction,
                        overlayState.showSubtitleAction,
                        overlayState.showChapterAction,
                        overlayState.showEpisodesAction
                    ).count { it }
                    val roundButtonCount = transportCount + actionCount - 1
                    val requiredWidth = VOD_PLAY_BUTTON_SIZE +
                        (VOD_ROUND_BUTTON_SIZE + spacing.sm) * roundButtonCount
                    val scrollControls = requiredWidth > maxWidth
                    val controlsModifier = if (scrollControls) {
                        Modifier.horizontalScroll(rememberScrollState())
                    } else {
                        Modifier.fillMaxWidth()
                    }
                    Row(
                        modifier = controlsModifier,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VodTransportControls(
                            isPlaying = isPlaying,
                            showChapterSkip = overlayState.showChapterSkipActions,
                            playButtonFocusRequester = playButtonFocusRequester,
                            timelineFocusRequester = timelineFocusRequester,
                            onPreviousChapter = onPreviousChapter,
                            onSeekBackward = onSeekBackward,
                            onTogglePlayPause = onTogglePlayPause,
                            onSeekForward = onSeekForward,
                            onNextChapter = onNextChapter
                        )
                        Spacer(modifier = if (scrollControls) Modifier.width(spacing.sm) else Modifier.weight(1f))
                        VodActionButtons(
                            overlayState = overlayState,
                            panelOpenerFocus = panelOpenerFocus,
                            onPlayPreviousEpisode = onPlayPreviousEpisode,
                            onPlayNextEpisode = onPlayNextEpisode,
                            onOpenAudioTracks = onOpenAudioTracks,
                            onOpenSubtitleTracks = onOpenSubtitleTracks,
                            onOpenChapters = onOpenChapters,
                            onOpenEpisodes = onOpenEpisodes,
                            onOpenSettings = onOpenSettings
                        )
                    }
                }

                VodBottomContentRail(
                    seasonNumber = seasonNumber,
                    seasonEpisodes = seasonEpisodes,
                    currentEpisodeId = currentEpisodeId,
                    seriesPosterUrl = seriesPosterUrl,
                    onPlayEpisode = onPlayEpisode,
                    relatedMovies = relatedMovies,
                    onPlayRelatedMovie = onPlayRelatedMovie,
                    railFocusRequester = railFocusRequester,
                    playButtonFocusRequester = playButtonFocusRequester,
                )
            }

            if (seekPreview.visible) {
                Text(
                    text = formatVodDuration(seekPreview.positionMs),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = VOD_TIMELINE_BOTTOM_OFFSET + VOD_TIMELINE_HEIGHT + spacing.xs)
                        .clip(RoundedCornerShape(spacing.sm))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = spacing.md, vertical = spacing.xs),
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/** End-side group: episode skips, audio, subtitles, chapter list, episode list, settings. */
@Composable
private fun VodActionButtons(
    overlayState: VodOverlayState,
    panelOpenerFocus: VodPanelOpenerFocus,
    onPlayPreviousEpisode: () -> Unit,
    onPlayNextEpisode: () -> Unit,
    onOpenAudioTracks: () -> Unit,
    onOpenSubtitleTracks: () -> Unit,
    onOpenChapters: () -> Unit,
    onOpenEpisodes: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(LocalAppSpacing.current.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (overlayState.showPreviousEpisodeAction) {
            VodRoundButton(
                icon = Icons.Default.SkipPrevious,
                label = stringResource(R.string.player_previous_episode),
                onClick = onPlayPreviousEpisode
            )
        }
        if (overlayState.showNextEpisodeAction) {
            VodRoundButton(
                icon = Icons.Default.SkipNext,
                label = stringResource(R.string.player_next_episode),
                onClick = onPlayNextEpisode
            )
        }
        if (overlayState.showAudioAction) {
            VodRoundButton(
                icon = Icons.Default.Audiotrack,
                label = stringResource(R.string.player_audio),
                onClick = { panelOpenerFocus.opened(VodPanelOpener.AUDIO); onOpenAudioTracks() },
                modifier = Modifier.focusRequester(panelOpenerFocus.requesterFor(VodPanelOpener.AUDIO))
            )
        }
        if (overlayState.showSubtitleAction) {
            VodRoundButton(
                icon = Icons.Default.ClosedCaption,
                label = stringResource(R.string.player_subs),
                onClick = { panelOpenerFocus.opened(VodPanelOpener.SUBTITLES); onOpenSubtitleTracks() },
                modifier = Modifier.focusRequester(panelOpenerFocus.requesterFor(VodPanelOpener.SUBTITLES))
            )
        }
        if (overlayState.showChapterAction) {
            VodRoundButton(
                icon = Icons.Default.MenuBook,
                label = stringResource(R.string.player_chapters),
                onClick = { panelOpenerFocus.opened(VodPanelOpener.CHAPTERS); onOpenChapters() },
                modifier = Modifier.focusRequester(panelOpenerFocus.requesterFor(VodPanelOpener.CHAPTERS))
            )
        }
        if (overlayState.showEpisodesAction) {
            VodRoundButton(
                icon = Icons.Default.VideoLibrary,
                label = stringResource(R.string.player_episodes),
                onClick = { panelOpenerFocus.opened(VodPanelOpener.EPISODES); onOpenEpisodes() },
                modifier = Modifier.focusRequester(panelOpenerFocus.requesterFor(VodPanelOpener.EPISODES))
            )
        }
        if (overlayState.showSettingsAction) {
            VodRoundButton(
                icon = Icons.Default.Settings,
                label = stringResource(R.string.player_playback_settings),
                onClick = { panelOpenerFocus.opened(VodPanelOpener.SETTINGS); onOpenSettings() },
                modifier = Modifier.focusRequester(panelOpenerFocus.requesterFor(VodPanelOpener.SETTINGS))
            )
        }
    }
}

@Composable
private fun VodBottomContentRail(
    seasonNumber: Int,
    seasonEpisodes: List<Episode>,
    currentEpisodeId: Long?,
    seriesPosterUrl: String?,
    onPlayEpisode: (Episode) -> Unit,
    relatedMovies: List<Movie>,
    onPlayRelatedMovie: (Movie) -> Unit,
    railFocusRequester: FocusRequester,
    playButtonFocusRequester: FocusRequester,
) {
    val spacing = LocalAppSpacing.current
    val palette = AppColors.current
    if (seasonEpisodes.isEmpty() && relatedMovies.isEmpty()) return

    var isRailFocused by remember { mutableStateOf(false) }
    val railMaxHeight by animateDpAsState(
        targetValue = if (isRailFocused) 142.dp else 56.dp,
        animationSpec = tween(durationMillis = 200),
        label = "vod_bottom_rail_height",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(railMaxHeight)
            .clipToBounds()
            .onFocusChanged { isRailFocused = it.hasFocus }
            .focusProperties { up = playButtonFocusRequester },
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        if (seasonEpisodes.isNotEmpty()) {
            val header = if (seasonNumber > 0) {
                "${stringResource(R.string.player_episodes)} · ${stringResource(R.string.player_season_label, seasonNumber)}"
            } else {
                stringResource(R.string.player_episodes)
            }
            Text(
                text = header,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(seasonEpisodes, key = { "ep_${it.id}_${it.episodeNumber}" }) { ep ->
                    val isCurrent = currentEpisodeId != null && ep.id == currentEpisodeId
                    val isFirst = ep == seasonEpisodes.first()
                    VodBottomRailCard(
                        imageUrl = ep.coverUrl ?: seriesPosterUrl,
                        title = "E${ep.episodeNumber} · ${ep.titleOrCode()}",
                        badgeText = if (isCurrent) stringResource(R.string.player_watching_badge) else null,
                        accentColor = palette.brand,
                        onAccentColor = palette.onPrimary,
                        onClick = { onPlayEpisode(ep) },
                        modifier = if (isFirst) Modifier.focusRequester(railFocusRequester) else Modifier,
                    )
                }
            }
        } else if (relatedMovies.isNotEmpty()) {
            Text(
                text = stringResource(R.string.player_related_movies),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(relatedMovies, key = { "rel_${it.id}" }) { movie ->
                    val isFirst = movie == relatedMovies.first()
                    VodBottomRailCard(
                        imageUrl = movie.backdropUrl ?: movie.posterUrl,
                        title = movie.name,
                        badgeText = movie.year?.takeIf { it.isNotBlank() },
                        accentColor = palette.brand,
                        onAccentColor = palette.onPrimary,
                        onClick = { onPlayRelatedMovie(movie) },
                        modifier = if (isFirst) Modifier.focusRequester(railFocusRequester) else Modifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun VodBottomRailCard(
    imageUrl: String?,
    title: String,
    badgeText: String?,
    accentColor: Color,
    onAccentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalAppSpacing.current
    TvClickableSurface(
        onClick = onClick,
        shape = androidx.tv.material3.ClickableSurfaceDefaults.shape(RoundedCornerShape(spacing.sm)),
        colors = androidx.tv.material3.ClickableSurfaceDefaults.colors(
            containerColor = VodChipContainer,
            focusedContainerColor = Color.White.copy(alpha = 0.22f),
        ),
        scale = androidx.tv.material3.ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
        modifier = modifier.width(156.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .background(Color.Black.copy(alpha = 0.45f)),
            ) {
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (!badgeText.isNullOrBlank()) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = onAccentColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(spacing.xs)
                            .clip(RoundedCornerShape(spacing.xs))
                            .background(accentColor)
                            .padding(horizontal = spacing.xs, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xs),
            )
        }
    }
}

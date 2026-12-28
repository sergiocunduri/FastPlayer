package com.sergiocunduri.fastplayer.feature.playback.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.sergiocunduri.fastplayer.core.ui.design.AppColors
import com.sergiocunduri.fastplayer.core.ui.design.AppSpacing
import com.sergiocunduri.fastplayer.core.ui.design.FocusSafeLazyColumn
import com.sergiocunduri.fastplayer.core.ui.design.requestFocusSafely
import com.sergiocunduri.fastplayer.core.ui.interaction.TvClickableSurface
import com.sergiocunduri.fastplayer.feature.playback.R
import com.sergiocunduri.fastplayer.player.PlayerTrack
import com.sergiocunduri.fastplayer.player.TrackType

@Composable
internal fun VodUnifiedTrackPanel(
    initialFocusColumn: TrackType,
    audioTracks: List<PlayerTrack>,
    subtitleTracks: List<PlayerTrack>,
    videoTracks: List<PlayerTrack>,
    onlineAvailable: Boolean,
    stremioSubtitlePicker: StremioSubtitlePickerState,
    onDismiss: () -> Unit,
    onSelectAudio: (String) -> Unit,
    onSelectSubtitle: (String?) -> Unit,
    onSelectVideo: (String) -> Unit,
    onSearchOnline: () -> Unit,
    onLoadLocal: () -> Unit,
    onSelectStremioSubtitle: (StremioPlayerSubtitleOption) -> Unit,
) {
    val palette = AppColors.current
    val spacing = AppSpacing()
    val audioFocus = remember { FocusRequester() }
    val subtitleFocus = remember { FocusRequester() }

    LaunchedEffect(initialFocusColumn) {
        withFrameNanos { }
        when (initialFocusColumn) {
            TrackType.TEXT -> subtitleFocus.requestFocusSafely("VodUnifiedTrackPanel", "Subtitle column")
            else -> {
                if (audioTracks.isNotEmpty()) {
                    audioFocus.requestFocusSafely("VodUnifiedTrackPanel", "Audio column")
                } else {
                    subtitleFocus.requestFocusSafely("VodUnifiedTrackPanel", "Subtitle column")
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = spacing.xl, vertical = spacing.xl),
            contentAlignment = Alignment.BottomStart,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Column 1: Audio
                TrackColumnCard(
                    title = stringResource(R.string.player_track_audio),
                    modifier = Modifier.weight(1f),
                    focusColor = palette.focus,
                    surfaceColor = palette.surface,
                ) {
                    if (audioTracks.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.vod_tracks_empty),
                                color = palette.textSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(spacing.sm),
                            )
                        }
                    } else {
                        items(audioTracks, key = { "a_${it.id}" }) { track ->
                            val isFirst = track == audioTracks.first()
                            UnifiedTrackRow(
                                label = track.name,
                                subtitle = track.language?.takeIf { it.isNotBlank() && it != track.name },
                                selected = track.isSelected,
                                onClick = { onSelectAudio(track.id) },
                                modifier = if (isFirst) Modifier.focusRequester(audioFocus) else Modifier,
                            )
                        }
                    }
                }

                // Column 2: Subtitles
                TrackColumnCard(
                    title = stringResource(R.string.player_track_subs),
                    modifier = Modifier.weight(1f),
                    focusColor = palette.focus,
                    surfaceColor = palette.surface,
                ) {
                    val noneSelected = subtitleTracks.none { it.isSelected }
                    item(key = "s_off") {
                        UnifiedTrackRow(
                            label = stringResource(R.string.player_track_off),
                            selected = noneSelected,
                            onClick = { onSelectSubtitle(null) },
                            modifier = Modifier.focusRequester(subtitleFocus),
                        )
                    }
                    items(subtitleTracks, key = { "s_${it.id}" }) { track ->
                        UnifiedTrackRow(
                            label = track.name,
                            subtitle = track.language?.takeIf { it.isNotBlank() && it != track.name },
                            selected = track.isSelected,
                            onClick = { onSelectSubtitle(track.id) },
                        )
                    }
                    items(stremioSubtitlePicker.options, key = { "st_${it.key}" }) { option ->
                        UnifiedTrackRow(
                            label = option.label,
                            selected = false,
                            onClick = { onSelectStremioSubtitle(option) },
                        )
                    }
                    if (onlineAvailable) {
                        item(key = "s_online") {
                            UnifiedTrackRow(
                                label = stringResource(R.string.vod_subtitle_online),
                                subtitle = stringResource(R.string.vod_subtitle_online_hint),
                                selected = false,
                                showChevron = true,
                                onClick = onSearchOnline,
                            )
                        }
                    }
                    item(key = "s_local") {
                        UnifiedTrackRow(
                            label = stringResource(R.string.player_subtitle_load_from_device),
                            selected = false,
                            showChevron = true,
                            onClick = onLoadLocal,
                        )
                    }
                }

                // Column 3: Quality
                TrackColumnCard(
                    title = stringResource(R.string.player_quality),
                    modifier = Modifier.weight(1f),
                    focusColor = palette.focus,
                    surfaceColor = palette.surface,
                ) {
                    if (videoTracks.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.vod_tracks_empty),
                                color = palette.textSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(spacing.sm),
                            )
                        }
                    } else {
                        items(videoTracks, key = { "q_${it.id}" }) { track ->
                            UnifiedTrackRow(
                                label = track.name,
                                selected = track.isSelected,
                                onClick = { onSelectVideo(track.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackColumnCard(
    title: String,
    focusColor: Color,
    surfaceColor: Color,
    modifier: Modifier = Modifier,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    val palette = AppColors.current
    val spacing = AppSpacing()
    var hasFocus by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .heightIn(max = 320.dp)
            .clip(shape)
            .background(surfaceColor.copy(alpha = 0.94f), shape)
            .border(
                border = BorderStroke(
                    width = if (hasFocus) 2.dp else 1.dp,
                    color = if (hasFocus) focusColor else palette.outline.copy(alpha = 0.35f),
                ),
                shape = shape,
            )
            .onFocusChanged { hasFocus = it.hasFocus }
            .padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textSecondary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xs / 2),
        )
        FocusSafeLazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.xs / 2),
            content = content,
        )
    }
}

@Composable
private fun UnifiedTrackRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showChevron: Boolean = false,
) {
    val palette = AppColors.current
    val spacing = AppSpacing()
    TvClickableSurface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) palette.surfaceElevated else Color.Transparent,
            focusedContainerColor = palette.surfaceElevated,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.sm, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.width(22.dp), contentAlignment = Alignment.CenterStart) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = palette.brand,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (showChevron) {
                Spacer(modifier = Modifier.width(spacing.xs))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

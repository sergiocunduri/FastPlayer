package com.sergiocunduri.fastplayer.feature.catalog.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Border
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Text
import com.sergiocunduri.fastplayer.core.ui.components.dialogs.AppAlertDialog
import coil3.compose.AsyncImage
import com.sergiocunduri.fastplayer.feature.catalog.R
import com.sergiocunduri.fastplayer.core.ui.image.rememberCrossfadeImageModel
import com.sergiocunduri.fastplayer.core.ui.design.BrowseColors
import com.sergiocunduri.fastplayer.core.ui.design.browse.AccentCyan
import com.sergiocunduri.fastplayer.core.ui.design.browse.GradientOverlayBottom
import com.sergiocunduri.fastplayer.core.ui.design.BrowseShapes
import com.sergiocunduri.fastplayer.core.ui.design.contentOnColor
import com.sergiocunduri.fastplayer.core.ui.design.browse.SurfaceElevated
import com.sergiocunduri.fastplayer.core.ui.design.browse.TextPrimary
import com.sergiocunduri.fastplayer.core.ui.design.browse.TextSecondary
import com.sergiocunduri.fastplayer.core.ui.design.browse.TextTertiary
import com.sergiocunduri.fastplayer.core.ui.interaction.TvButton
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.PlaybackHistory

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ContinueWatchingRow(
    title: String? = null,
    items: List<PlaybackHistory>,
    onItemClick: (PlaybackHistory) -> Unit,
    onRemoveFromContinueWatching: ((PlaybackHistory) -> Unit)? = null,
    onItemFocused: ((PlaybackHistory) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    var pendingRemoval by remember { mutableStateOf<PlaybackHistory?>(null) }

    Column(modifier = modifier.fillMaxWidth().suppressParentVerticalScroll()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title ?: stringResource(R.string.continue_watching_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        LazyRow(
            modifier = Modifier.focusRestorer(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = items,
                key = { it.id },
                contentType = { it.contentType }
            ) { history ->
                ContinueWatchingTile(
                    history = history,
                    onClick = { onItemClick(history) },
                    onLongClick = onRemoveFromContinueWatching?.let { { pendingRemoval = history } },
                    onFocused = onItemFocused?.let { { it(history) } },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }

    pendingRemoval?.let { history ->
        ContinueWatchingRemovalDialog(
            history = history,
            onDismiss = { pendingRemoval = null },
            onConfirm = {
                onRemoveFromContinueWatching?.invoke(history)
                pendingRemoval = null
            }
        )
    }
}

@Composable
fun ContinueWatchingRemovalDialog(
    history: PlaybackHistory,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AppAlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TvButton(
                onClick = onConfirm,
                shape = ButtonDefaults.shape(BrowseShapes.Control),
                colors = ButtonDefaults.colors(
                    containerColor = BrowseColors.Brand,
                    contentColor = BrowseColors.OnPrimary,
                    focusedContainerColor = BrowseColors.Brand,
                    focusedContentColor = BrowseColors.OnPrimary,
                    pressedContainerColor = BrowseColors.Brand,
                    pressedContentColor = BrowseColors.OnPrimary
                ),
                border = ButtonDefaults.border(
                    focusedBorder = Border(
                        border = BorderStroke(2.dp, BrowseColors.Focus),
                        shape = BrowseShapes.Control
                    )
                )
            ) {
                Text(stringResource(R.string.add_group_remove_btn))
            }
        },
        dismissButton = {
            TvButton(
                onClick = onDismiss,
                shape = ButtonDefaults.shape(BrowseShapes.Control),
                colors = ButtonDefaults.colors(
                    containerColor = BrowseColors.SurfaceElevated,
                    contentColor = TextPrimary,
                    focusedContainerColor = BrowseColors.SurfaceAccent,
                    focusedContentColor = TextPrimary,
                    pressedContainerColor = BrowseColors.SurfaceAccent,
                    pressedContentColor = TextPrimary
                ),
                border = ButtonDefaults.border(
                    focusedBorder = Border(
                        border = BorderStroke(2.dp, BrowseColors.Focus),
                        shape = BrowseShapes.Control
                    )
                )
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        title = {
            Text(
                text = stringResource(R.string.continue_watching_remove_action),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Text(
                text = stringResource(R.string.continue_watching_remove_message, history.title),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
        },
        containerColor = SurfaceElevated,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary
    )
}

@Composable
private fun ContinueWatchingTile(
    history: PlaybackHistory,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onFocused: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val progress = if (history.totalDurationMs > 0) {
        (history.resumePositionMs.toFloat() / history.totalDurationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val remainingLabel = rememberRemainingTimeLabel(history)

    FocusableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        width = 208.dp,
        height = 117.dp,
        modifier = modifier.onFocusChanged { if (it.isFocused) onFocused?.invoke() },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            // Fallback always visible; covered by AsyncImage on successful load
            Text(
                text = when (history.contentType) {
                    ContentType.LIVE -> stringResource(R.string.card_live_badge)
                    ContentType.MOVIE,
                    ContentType.VOD -> stringResource(R.string.nav_vod)
                    ContentType.SERIES, ContentType.SERIES_EPISODE -> stringResource(R.string.nav_series)
                },
                style = MaterialTheme.typography.titleLarge,
                color = TextSecondary
            )
            if (!history.posterUrl.isNullOrBlank()) {
                AsyncImage(
                    model = rememberCrossfadeImageModel(history.posterUrl),
                    contentDescription = history.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(Brush.verticalGradient(listOf(Color.Transparent, GradientOverlayBottom)))
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = if (progress > 0f) 10.dp else 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = history.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitleText = when {
                history.contentType == ContentType.SERIES_EPISODE &&
                    history.seasonNumber != null &&
                    history.episodeNumber != null &&
                    remainingLabel != null -> stringResource(
                    R.string.continue_watching_series_remaining,
                    history.seasonNumber!!,
                    history.episodeNumber!!,
                    remainingLabel,
                )
                history.contentType == ContentType.SERIES_EPISODE &&
                    history.seasonNumber != null &&
                    history.episodeNumber != null -> stringResource(
                    R.string.continue_watching_season_episode,
                    history.seasonNumber!!,
                    history.episodeNumber!!,
                )
                else -> remainingLabel
            }
            if (!subtitleText.isNullOrBlank()) {
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (progress > 0f) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp),
                color = AccentCyan,
                trackColor = Color.Transparent
            )
        }
    }
}

@Composable
private fun rememberRemainingTimeLabel(history: PlaybackHistory): String? {
    if (history.totalDurationMs <= 0L || history.resumePositionMs <= 0L) return null
    val remainingMs = (history.totalDurationMs - history.resumePositionMs).coerceAtLeast(0L)
    if (remainingMs <= 0L) return null
    val totalMinutes = ((remainingMs + 59_999L) / 60_000L).toInt().coerceAtLeast(1)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) {
        stringResource(R.string.continue_watching_remaining_hours_minutes, hours, minutes)
    } else {
        stringResource(R.string.continue_watching_remaining_minutes, totalMinutes)
    }
}


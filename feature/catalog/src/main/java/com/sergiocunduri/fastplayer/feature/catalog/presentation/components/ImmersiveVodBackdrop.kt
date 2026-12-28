package com.sergiocunduri.fastplayer.feature.catalog.presentation.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.LruCache
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.sergiocunduri.fastplayer.core.ui.design.BrowseColors
import com.sergiocunduri.fastplayer.core.ui.design.BrowseShapes
import com.sergiocunduri.fastplayer.core.ui.design.LocalAppSpacing
import com.sergiocunduri.fastplayer.core.ui.design.selectableFocusBorder
import com.sergiocunduri.fastplayer.core.ui.interaction.TvClickableSurface
import com.sergiocunduri.fastplayer.core.ui.layout.isPortraitLayout
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.model.PlaybackHistory
import com.sergiocunduri.fastplayer.domain.model.Series
import com.sergiocunduri.fastplayer.feature.catalog.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale

private val BASE_DARK_BG = Color(0xFF0B0E17)
private const val FOCUS_DEBOUNCE_MS = 180L
private const val CROSSFADE_DURATION_MS = 300
private const val KEN_BURNS_DURATION_MS = 14_000

data class ImmersiveBackdropItem(
    val key: String,
    val title: String,
    val backdropUrl: String? = null,
    val posterUrl: String? = null,
    val typeLabel: String? = null,
    val ratingLabel: String? = null,
    val durationOrEpisodeLabel: String? = null,
    val yearLabel: String? = null,
    val genreLabel: String? = null,
    val metadataLine: String? = null,
    val overview: String? = null,
    val progressFraction: Float? = null,
    val progressSummary: String? = null,
    val trailerUrl: String? = null,
    val isFavorite: Boolean = false,
    val isResume: Boolean = false,
    val onResumeOrPlay: (() -> Unit)? = null,
    val onMoreInfo: (() -> Unit)? = null,
    val onPlayTrailer: (() -> Unit)? = null,
    val onToggleFavorite: (() -> Unit)? = null,
)

private object DominantBackdropColorCache {
    private val cache = LruCache<String, Color>(48)

    fun get(url: String): Color? = synchronized(cache) { cache.get(url) }

    fun put(url: String, color: Color) {
        synchronized(cache) { cache.put(url, color) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImmersiveVodBackdrop(
    item: ImmersiveBackdropItem?,
    modifier: Modifier = Modifier,
    fallbackTitle: String? = null,
    fallbackSubtitle: String? = null,
    fallbackActionLabel: String? = null,
    onFallbackAction: (() -> Unit)? = null,
) {
    val spacing = LocalAppSpacing.current
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val isPortrait = isPortraitLayout()
    val heroHeight = if (isPortrait) {
        (screenHeight * 0.48f).coerceIn(300.dp, 420.dp)
    } else {
        (screenHeight * 0.72f).coerceIn(380.dp, 540.dp)
    }

    var settledItem by remember { mutableStateOf(item) }
    LaunchedEffect(item?.key, item?.backdropUrl, item?.posterUrl, item?.isFavorite, item?.progressSummary) {
        if (item == null) {
            settledItem = null
            return@LaunchedEffect
        }
        if (settledItem == null || settledItem?.key == item.key) {
            settledItem = item
            return@LaunchedEffect
        }
        delay(FOCUS_DEBOUNCE_MS)
        settledItem = item
    }

    val active = settledItem
    if (active == null) {
        if (fallbackTitle.isNullOrBlank()) return
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(heroHeight)
                .clipToBounds()
                .background(
                    Brush.verticalGradient(
                        0.0f to BrowseColors.SurfaceAccent,
                        0.65f to BASE_DARK_BG,
                        1.0f to BASE_DARK_BG,
                    )
                ),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(if (isPortrait) 1f else 0.70f)
                    .padding(horizontal = spacing.lg, vertical = spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(
                    text = fallbackTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = BrowseColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                fallbackSubtitle?.takeIf { it.isNotBlank() }?.let { subtitle ->
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = BrowseColors.TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!fallbackActionLabel.isNullOrBlank() && onFallbackAction != null) {
                    Spacer(modifier = Modifier.height(spacing.xs))
                    HeroPrimaryButton(
                        label = fallbackActionLabel,
                        icon = Icons.Filled.PlayArrow,
                        onClick = onFallbackAction,
                    )
                }
            }
        }
        return
    }

    val imageUrl = active.backdropUrl?.takeIf { it.isNotBlank() }
        ?: active.posterUrl?.takeIf { it.isNotBlank() }

    val context = LocalContext.current
    var targetDominantColor by remember { mutableStateOf(BASE_DARK_BG) }
    LaunchedEffect(imageUrl) {
        if (imageUrl == null) {
            targetDominantColor = BASE_DARK_BG
            return@LaunchedEffect
        }
        DominantBackdropColorCache.get(imageUrl)?.let { cached ->
            targetDominantColor = cached
            return@LaunchedEffect
        }
        val extracted = withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .size(64, 36)
                    .allowHardware(false)
                    .build()
                val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult
                val bitmap = result?.image?.toBitmap()
                bitmap?.let(::extractDarkDominantColor)
            }.getOrNull()
        } ?: BASE_DARK_BG
        DominantBackdropColorCache.put(imageUrl, extracted)
        targetDominantColor = extracted
    }

    val animatedDominant by animateColorAsState(
        targetValue = targetDominantColor,
        animationSpec = tween(durationMillis = 450),
        label = "immersive_dominant_color",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "ken_burns")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = KEN_BURNS_DURATION_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ken_burns_scale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroHeight)
            .clipToBounds()
            .background(BASE_DARK_BG),
    ) {
        Crossfade(
            targetState = active.key to imageUrl,
            animationSpec = tween(durationMillis = CROSSFADE_DURATION_MS),
            label = "backdrop_crossfade",
        ) { (_, currentUrl) ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (!currentUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = currentUrl,
                        contentDescription = active.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = kenBurnsScale
                                scaleY = kenBurnsScale
                            },
                    )
                }
            }
        }

        // Lateral dark-dominant gradient for crisp left-aligned metadata contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to BASE_DARK_BG.copy(alpha = 0.96f),
                        0.45f to lerp(BASE_DARK_BG, animatedDominant, 0.35f).copy(alpha = 0.80f),
                        1.0f to Color.Transparent,
                    )
                )
        )

        // Bottom vignette melting into the carousels below
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to animatedDominant.copy(alpha = 0.22f),
                        0.50f to lerp(BASE_DARK_BG, animatedDominant, 0.25f).copy(alpha = 0.62f),
                        1.0f to BASE_DARK_BG,
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(if (isPortrait) 1f else 0.72f)
                .padding(horizontal = spacing.lg, vertical = spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            val tags = buildList {
                active.typeLabel?.takeIf { it.isNotBlank() }?.let { add(it to true) }
                active.ratingLabel?.takeIf { it.isNotBlank() }?.let { add(it to false) }
                active.durationOrEpisodeLabel?.takeIf { it.isNotBlank() }?.let { add(it to false) }
                active.yearLabel?.takeIf { it.isNotBlank() }?.let { add(it to false) }
                active.genreLabel?.takeIf { it.isNotBlank() }?.let { add(it to false) }
            }
            if (tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    tags.forEach { (label, highlighted) ->
                        Surface(
                            shape = BrowseShapes.Control,
                            colors = SurfaceDefaults.colors(
                                containerColor = if (highlighted) {
                                    BrowseColors.Brand.copy(alpha = 0.22f)
                                } else {
                                    BrowseColors.SurfaceElevated.copy(alpha = 0.88f)
                                },
                            ),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (highlighted) BrowseColors.Brand else BrowseColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                            )
                        }
                    }
                }
            } else {
                active.metadataLine?.takeIf { it.isNotBlank() }?.let { meta ->
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrowseColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = active.title,
                style = MaterialTheme.typography.displaySmall,
                color = BrowseColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            active.overview?.takeIf { it.isNotBlank() }?.let { synopsis ->
                Text(
                    text = synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrowseColors.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val progress = active.progressFraction?.coerceIn(0f, 1f)
            if (progress != null && progress > 0f) {
                Column(
                    modifier = Modifier.fillMaxWidth(if (isPortrait) 1f else 0.65f),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(BrowseColors.SurfaceEmphasis.copy(alpha = 0.85f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.coerceAtLeast(0.03f))
                                .clip(RoundedCornerShape(3.dp))
                                .background(BrowseColors.Brand)
                        )
                    }
                    active.progressSummary?.takeIf { it.isNotBlank() }?.let { summary ->
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrowseColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            val hasActions = active.onResumeOrPlay != null ||
                active.onMoreInfo != null ||
                (!active.trailerUrl.isNullOrBlank() && active.onPlayTrailer != null) ||
                active.onToggleFavorite != null
            if (hasActions) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    active.onResumeOrPlay?.let { onPlay ->
                        HeroPrimaryButton(
                            label = stringResource(
                                if (active.isResume) R.string.hero_action_resume else R.string.hero_action_watch_now
                            ),
                            icon = Icons.Filled.PlayArrow,
                            onClick = onPlay,
                        )
                    }
                    active.onMoreInfo?.let { onInfo ->
                        HeroSecondaryButton(
                            label = stringResource(R.string.hero_action_more_info),
                            icon = Icons.Filled.Info,
                            onClick = onInfo,
                        )
                    }
                    if (!active.trailerUrl.isNullOrBlank() && active.onPlayTrailer != null) {
                        HeroSecondaryButton(
                            label = stringResource(R.string.hero_action_trailer),
                            icon = Icons.Filled.Theaters,
                            onClick = active.onPlayTrailer,
                        )
                    }
                    active.onToggleFavorite?.let { onFav ->
                        HeroSecondaryButton(
                            label = stringResource(
                                if (active.isFavorite) R.string.hero_action_favorited else R.string.hero_action_favorite
                            ),
                            icon = if (active.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            onClick = onFav,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPrimaryButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val spacing = LocalAppSpacing.current
    TvClickableSurface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = BrowseColors.Brand,
            contentColor = BrowseColors.OnPrimary,
            focusedContainerColor = BrowseColors.Brand,
            focusedContentColor = BrowseColors.OnPrimary,
        ),
        border = selectableFocusBorder(BrowseShapes.Control),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HeroSecondaryButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val spacing = LocalAppSpacing.current
    TvClickableSurface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = BrowseColors.SurfaceElevated.copy(alpha = 0.90f),
            contentColor = BrowseColors.TextPrimary,
            focusedContainerColor = BrowseColors.SurfaceAccent,
            focusedContentColor = BrowseColors.TextPrimary,
        ),
        border = selectableFocusBorder(BrowseShapes.Control),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun extractDarkDominantColor(bitmap: Bitmap): Color {
    var rSum = 0L
    var gSum = 0L
    var bSum = 0L
    var count = 0L
    val width = bitmap.width
    val height = bitmap.height
    for (y in 0 until height step 2) {
        for (x in 0 until width step 2) {
            val pixel = bitmap.getPixel(x, y)
            val a = (pixel ushr 24) and 0xFF
            if (a < 128) continue
            rSum += (pixel ushr 16) and 0xFF
            gSum += (pixel ushr 8) and 0xFF
            bSum += pixel and 0xFF
            count++
        }
    }
    if (count == 0L) return BASE_DARK_BG
    val avg = Color(
        red = (rSum / count).toInt().coerceIn(0, 255),
        green = (gSum / count).toInt().coerceIn(0, 255),
        blue = (bSum / count).toInt().coerceIn(0, 255),
    )
    return lerp(BASE_DARK_BG, avg, 0.42f)
}

fun resolveHeroTrailerUrl(rawTrailer: String?): String? {
    val trimmed = rawTrailer?.trim()?.takeIf { it.isNotBlank() } ?: return null
    return if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        trimmed
    } else {
        "https://www.youtube.com/watch?v=$trimmed"
    }
}

fun launchHeroTrailer(context: Context, rawTrailer: String?) {
    val url = resolveHeroTrailerUrl(rawTrailer) ?: return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun formatDurationSeconds(secs: Int): String? {
    if (secs <= 0) return null
    val mins = secs / 60
    val h = mins / 60
    val m = mins % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

fun Movie.toImmersiveBackdropItem(
    context: Context? = null,
    onResumeOrPlay: (() -> Unit)? = null,
    onMoreInfo: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onPlayTrailer: (() -> Unit)? = null,
): ImmersiveBackdropItem {
    val trailer = resolveHeroTrailerUrl(youtubeTrailer)
    val ratingText = if (rating > 0f) "★ ${String.format(Locale.US, "%.1f", rating)}" else null
    val durationText = formatDurationSeconds(durationSeconds)
    val progress = computeProgressState(
        context = context,
        positionMs = (watchProgress * durationSeconds * 1000L).toLong(),
        totalMs = durationSeconds * 1000L,
    )
    return ImmersiveBackdropItem(
        key = "movie:$id",
        title = name,
        backdropUrl = backdropUrl,
        posterUrl = posterUrl,
        typeLabel = context?.getString(R.string.hero_type_movie),
        ratingLabel = ratingText,
        durationOrEpisodeLabel = durationText,
        yearLabel = year?.takeIf { it.isNotBlank() },
        genreLabel = genre?.takeIf { it.isNotBlank() },
        overview = plot,
        progressFraction = progress?.first,
        progressSummary = progress?.second,
        trailerUrl = trailer,
        isFavorite = isFavorite,
        isResume = progress != null,
        onResumeOrPlay = onResumeOrPlay ?: onMoreInfo,
        onMoreInfo = onMoreInfo,
        onPlayTrailer = onPlayTrailer ?: if (context != null && trailer != null) {
            { launchHeroTrailer(context, trailer) }
        } else null,
        onToggleFavorite = onToggleFavorite,
    )
}

fun Series.toImmersiveBackdropItem(
    context: Context? = null,
    onResumeOrPlay: (() -> Unit)? = null,
    onMoreInfo: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onPlayTrailer: (() -> Unit)? = null,
): ImmersiveBackdropItem {
    val trailer = resolveHeroTrailerUrl(youtubeTrailer)
    val ratingText = if (rating > 0f) "★ ${String.format(Locale.US, "%.1f", rating)}" else null
    return ImmersiveBackdropItem(
        key = "series:$id",
        title = name,
        backdropUrl = backdropUrl,
        posterUrl = posterUrl,
        typeLabel = context?.getString(R.string.hero_type_series),
        ratingLabel = ratingText,
        yearLabel = releaseDate?.take(4)?.takeIf { it.length == 4 },
        genreLabel = genre?.takeIf { it.isNotBlank() },
        overview = plot,
        trailerUrl = trailer,
        isFavorite = isFavorite,
        isResume = false,
        onResumeOrPlay = onResumeOrPlay ?: onMoreInfo,
        onMoreInfo = onMoreInfo,
        onPlayTrailer = onPlayTrailer ?: if (context != null && trailer != null) {
            { launchHeroTrailer(context, trailer) }
        } else null,
        onToggleFavorite = onToggleFavorite,
    )
}

fun PlaybackHistory.toImmersiveBackdropItem(
    context: Context? = null,
    matchedMovie: Movie? = null,
    matchedSeries: Series? = null,
    onResumeOrPlay: (() -> Unit)? = null,
    onMoreInfo: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onPlayTrailer: (() -> Unit)? = null,
): ImmersiveBackdropItem {
    val isSeries = contentType == ContentType.SERIES || contentType == ContentType.SERIES_EPISODE
    val typeLabel = context?.getString(if (isSeries) R.string.hero_type_series else R.string.hero_type_movie)
    val episodeLabel = if (isSeries && seasonNumber != null && episodeNumber != null) {
        context?.getString(R.string.hero_season_episode, seasonNumber!!, episodeNumber!!)
            ?: "S${seasonNumber} · E${episodeNumber}"
    } else {
        matchedMovie?.let { formatDurationSeconds(it.durationSeconds) }
    }
    val ratingVal = matchedMovie?.rating ?: matchedSeries?.rating ?: 0f
    val ratingText = if (ratingVal > 0f) "★ ${String.format(Locale.US, "%.1f", ratingVal)}" else null
    val trailer = resolveHeroTrailerUrl(matchedMovie?.youtubeTrailer ?: matchedSeries?.youtubeTrailer)
    val progress = computeProgressState(
        context = context,
        positionMs = resumePositionMs,
        totalMs = totalDurationMs,
    )

    return ImmersiveBackdropItem(
        key = "history:$contentType:$contentId",
        title = matchedSeries?.name?.takeIf { isSeries && it.isNotBlank() } ?: matchedMovie?.name ?: title,
        backdropUrl = matchedMovie?.backdropUrl ?: matchedSeries?.backdropUrl ?: posterUrl,
        posterUrl = posterUrl ?: matchedMovie?.posterUrl ?: matchedSeries?.posterUrl,
        typeLabel = typeLabel,
        ratingLabel = ratingText,
        durationOrEpisodeLabel = episodeLabel,
        yearLabel = matchedMovie?.year?.takeIf { it.isNotBlank() }
            ?: matchedSeries?.releaseDate?.take(4)?.takeIf { it.length == 4 },
        genreLabel = matchedMovie?.genre?.takeIf { it.isNotBlank() }
            ?: matchedSeries?.genre?.takeIf { it.isNotBlank() },
        overview = matchedMovie?.plot?.takeIf { it.isNotBlank() } ?: matchedSeries?.plot?.takeIf { it.isNotBlank() },
        progressFraction = progress?.first,
        progressSummary = progress?.second,
        trailerUrl = trailer,
        isFavorite = matchedMovie?.isFavorite ?: matchedSeries?.isFavorite ?: false,
        isResume = resumePositionMs > 0L,
        onResumeOrPlay = onResumeOrPlay,
        onMoreInfo = onMoreInfo,
        onPlayTrailer = onPlayTrailer ?: if (context != null && trailer != null) {
            { launchHeroTrailer(context, trailer) }
        } else null,
        onToggleFavorite = onToggleFavorite,
    )
}

private fun computeProgressState(
    context: Context?,
    positionMs: Long,
    totalMs: Long,
): Pair<Float, String>? {
    if (totalMs <= 0L || positionMs <= 0L) return null
    val fraction = (positionMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    val percent = (fraction * 100f).toInt().coerceIn(1, 99)
    val remainingMins = (((totalMs - positionMs).coerceAtLeast(0L) + 59_999L) / 60_000L).toInt()
    val remainingText = if (context != null) {
        if (remainingMins >= 60) {
            context.getString(R.string.hero_remaining_hours_minutes, remainingMins / 60, remainingMins % 60)
        } else {
            context.getString(R.string.hero_remaining_minutes, remainingMins.coerceAtLeast(1))
        }
    } else {
        if (remainingMins >= 60) "${remainingMins / 60} h ${remainingMins % 60} min" else "${remainingMins.coerceAtLeast(1)} min"
    }
    val summary = context?.getString(R.string.hero_progress_summary, percent, remainingText)
        ?: "$percent% · $remainingText"
    return fraction to summary
}

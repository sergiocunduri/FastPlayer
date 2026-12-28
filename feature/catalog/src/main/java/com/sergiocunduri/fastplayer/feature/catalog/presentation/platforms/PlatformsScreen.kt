package com.sergiocunduri.fastplayer.feature.catalog.presentation.platforms

import androidx.compose.foundation.background
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.core.ui.components.shell.AppMessageState
import com.sergiocunduri.fastplayer.core.ui.design.BrowseColors
import com.sergiocunduri.fastplayer.core.ui.design.BrowseShapes
import com.sergiocunduri.fastplayer.core.ui.design.FocusRestoreHost
import com.sergiocunduri.fastplayer.core.ui.design.LocalAppSpacing
import com.sergiocunduri.fastplayer.core.ui.design.requestFocusSafely
import com.sergiocunduri.fastplayer.core.ui.design.selectableFocusBorder
import com.sergiocunduri.fastplayer.core.ui.interaction.TvClickableSurface
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.model.Series
import com.sergiocunduri.fastplayer.feature.catalog.R
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogNavigationChrome
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogScaffoldContent
import com.sergiocunduri.fastplayer.feature.catalog.presentation.components.CategoryRow
import com.sergiocunduri.fastplayer.feature.catalog.presentation.components.MovieCard
import com.sergiocunduri.fastplayer.feature.catalog.presentation.components.SeriesCard
import kotlinx.coroutines.delay

@Composable
fun PlatformsScreen(
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
    scaffold: CatalogScaffoldContent,
    viewModel: PlatformsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = LocalAppSpacing.current
    val initialFocusRequester = remember { FocusRequester() }
    var isInsideContentRow by remember { mutableStateOf(false) }

    BackHandler(enabled = isInsideContentRow) {
        isInsideContentRow = false
        initialFocusRequester.requestFocusSafely(tag = "PlatformsScreen", target = "PlatformSelectorBack")
    }

    FocusRestoreHost(
        enabled = !uiState.isLoading && uiState.hasProvider,
        onRestore = {
            delay(80)
            initialFocusRequester.requestFocusSafely(tag = "PlatformsScreen", target = "PlatformSelector")
        }
    ) {
        scaffold(
            AppDestination.Platforms,
            stringResource(R.string.nav_platforms),
            null,
            CatalogNavigationChrome.TopBar,
            true,
            true,
            false,
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrowseColors.Brand)
                    }
                }
                !uiState.hasProvider -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        AppMessageState(
                            title = stringResource(R.string.platforms_no_provider_title),
                            subtitle = stringResource(R.string.platforms_no_provider_subtitle),
                        )
                    }
                }
                else -> {
                    val selectedBucket = uiState.selectedBucket
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = spacing.xl),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        item(key = "platforms_header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spacing.lg, vertical = spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(spacing.xs),
                            ) {
                                Text(
                                    text = stringResource(R.string.platforms_eyebrow),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrowseColors.Brand,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                                ) {
                                    Text(
                                        text = stringResource(R.string.platforms_title),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = BrowseColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.platforms_summary_format,
                                            selectedBucket.platform.displayName,
                                            selectedBucket.totalCount,
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BrowseColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                }
                            }
                        }

                        item(key = "platforms_chips") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = spacing.lg),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            ) {
                                itemsIndexed(
                                    items = uiState.buckets,
                                    key = { _, bucket -> bucket.platform.name },
                                ) { index, bucket ->
                                    val isSelected = bucket.platform == uiState.selectedPlatform
                                    PlatformSelectorCard(
                                        bucket = bucket,
                                        isSelected = isSelected,
                                        onClick = { viewModel.selectPlatform(bucket.platform) },
                                        modifier = (if (index == 0) {
                                            Modifier.focusRequester(initialFocusRequester)
                                        } else {
                                            Modifier
                                        }).onFocusChanged { if (it.isFocused) isInsideContentRow = false },
                                    )
                                }
                            }
                        }

                        if (selectedBucket.movies.isEmpty() && selectedBucket.series.isEmpty()) {
                            item(key = "platforms_empty") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = spacing.lg, vertical = spacing.xl),
                                ) {
                                    AppMessageState(
                                        title = stringResource(
                                            R.string.platforms_empty_title,
                                            selectedBucket.platform.displayName,
                                        ),
                                        subtitle = stringResource(R.string.platforms_empty_subtitle),
                                    )
                                }
                            }
                        } else {
                            if (selectedBucket.movies.isNotEmpty()) {
                                item(key = "platforms_movies_row") {
                                    CategoryRow(
                                        title = "${stringResource(R.string.platforms_movies_section)}  ${selectedBucket.movies.size}",
                                        items = selectedBucket.movies,
                                        keySelector = { it.id },
                                    ) { movie ->
                                        MovieCard(
                                            movie = movie,
                                            onClick = { onMovieClick(movie) },
                                            modifier = Modifier.onFocusChanged { if (it.isFocused) isInsideContentRow = true },
                                        )
                                    }
                                }
                            }

                            if (selectedBucket.series.isNotEmpty()) {
                                item(key = "platforms_series_row") {
                                    CategoryRow(
                                        title = "${stringResource(R.string.platforms_series_section)}  ${selectedBucket.series.size}",
                                        items = selectedBucket.series,
                                        keySelector = { it.id },
                                    ) { series ->
                                        SeriesCard(
                                            series = series,
                                            onClick = { onSeriesClick(series) },
                                            modifier = Modifier.onFocusChanged { if (it.isFocused) isInsideContentRow = true },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformSelectorCard(
    bucket: PlatformCatalogBucket,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalAppSpacing.current
    val containerColor = if (isSelected) BrowseColors.Brand else BrowseColors.SurfaceElevated
    val contentColor = if (isSelected) BrowseColors.OnPrimary else BrowseColors.TextPrimary
    val badgeBg = if (isSelected) {
        BrowseColors.OnPrimary.copy(alpha = 0.16f)
    } else {
        BrowseColors.SurfaceAccent
    }
    val countColor = if (isSelected) {
        BrowseColors.OnPrimary.copy(alpha = 0.85f)
    } else if (bucket.totalCount == 0) {
        BrowseColors.TextTertiary
    } else {
        BrowseColors.TextSecondary
    }

    TvClickableSurface(
        onClick = onClick,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            focusedContainerColor = if (isSelected) BrowseColors.Brand else BrowseColors.SurfaceAccent,
            contentColor = contentColor,
            focusedContentColor = contentColor,
        ),
        border = selectableFocusBorder(BrowseShapes.Control),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Surface(
                shape = BrowseShapes.Control,
                colors = SurfaceDefaults.colors(containerColor = badgeBg),
            ) {
                Text(
                    text = bucket.platform.code,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xs),
                )
            }
            Text(
                text = bucket.platform.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = contentColor,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = bucket.totalCount.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = countColor,
                maxLines = 1,
            )
        }
    }
}

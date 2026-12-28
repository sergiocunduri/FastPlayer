package com.sergiocunduri.fastplayer.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.sergiocunduri.fastplayer.feature.settings.R
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.sergiocunduri.fastplayer.core.ui.components.dialogs.PremiumDialog
import com.sergiocunduri.fastplayer.core.ui.components.dialogs.PremiumDialogActionButton
import com.sergiocunduri.fastplayer.core.ui.components.dialogs.PremiumDialogFooterButton
import com.sergiocunduri.fastplayer.core.ui.design.AppColors
import com.sergiocunduri.fastplayer.core.ui.interaction.TvClickableSurface
import com.sergiocunduri.fastplayer.core.ui.theme.AccentAmber
import com.sergiocunduri.fastplayer.core.ui.theme.AccentCyan
import com.sergiocunduri.fastplayer.core.ui.theme.AccentGreen
import com.sergiocunduri.fastplayer.core.ui.theme.AccentRed
import com.sergiocunduri.fastplayer.core.ui.theme.OnSurface
import com.sergiocunduri.fastplayer.core.ui.theme.OnSurfaceDim
import com.sergiocunduri.fastplayer.core.ui.theme.Primary
import com.sergiocunduri.fastplayer.domain.model.CategorySortMode
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.AppTheme
import com.sergiocunduri.fastplayer.domain.model.LiveChannelGroupingMode
import com.sergiocunduri.fastplayer.domain.model.RemoteColorButton
import com.sergiocunduri.fastplayer.domain.model.RemoteShortcutProfile
import com.sergiocunduri.fastplayer.domain.model.VodDuplicateHandlingMode

public fun LazyListScope.settingsBrowsingSection(
    uiState: SettingsUiState,
    page: SettingsPage? = null,
    viewModel: SettingsViewModel,
    context: android.content.Context,
    appLandingDestinationLabel: String,
    topNavigationSummaryLabel: String,
    homeDashboardSummaryLabel: String,
    guideDefaultCategoryLabel: String,
    timeFormatLabel: String,
    appLanguageLabel: String,
    onShowLiveTvModeDialogChange: (Boolean) -> Unit,
    onShowLiveTvFiltersDialogChange: (Boolean) -> Unit,
    onShowLiveTvQuickFilterVisibilityDialogChange: (Boolean) -> Unit,
    onShowLiveChannelNumberingDialogChange: (Boolean) -> Unit,
    onShowLiveChannelGroupingDialogChange: (Boolean) -> Unit,
    onShowGroupedChannelLabelDialogChange: (Boolean) -> Unit,
    onShowLiveVariantPreferenceDialogChange: (Boolean) -> Unit,
    onShowTopNavigationDialogChange: (Boolean) -> Unit,
    onShowHomeDashboardDialogChange: (Boolean) -> Unit,
    onShowLandingScreenDialogChange: (Boolean) -> Unit,
    onShowGuideDefaultCategoryDialogChange: (Boolean) -> Unit,
    onShowTimeFormatDialogChange: (Boolean) -> Unit,
    onShowVodViewModeDialogChange: (Boolean) -> Unit,
    onShowThemeDialogChange: (Boolean) -> Unit,
    onShowVodDuplicateHandlingDialogChange: (Boolean) -> Unit,
    onShowVodVariantPreferenceDialogChange: (Boolean) -> Unit,
    onCategorySortDialogTypeChange: (String?) -> Unit,
    onShowLanguageDialogChange: (Boolean) -> Unit,
    onRemoteShortcutDialogTargetChange: (RemoteShortcutDialogTarget?) -> Unit,
    targetItemId: String? = null,
    targetFocusModifier: Modifier = Modifier,
) {
    item {

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (page == null || page == SettingsPage.LIVE_LAYOUT) {
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_live_tv_channel_mode),
                    value = stringResource(uiState.liveTvChannelMode.labelResId()),
                    onClick = { onShowLiveTvModeDialogChange(true) },
                    modifier = if (targetItemId == "live.mode") targetFocusModifier else Modifier,
                )
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_live_tv_auto_hide_categories),
                    value = stringResource(
                        if (uiState.liveTvAutoHideCategories) {
                            R.string.settings_live_tv_auto_hide_categories_on
                        } else {
                            R.string.settings_live_tv_auto_hide_categories_off
                        }
                    ),
                    checked = uiState.liveTvAutoHideCategories,
                    onCheckedChange = viewModel::setLiveTvAutoHideCategories,
                    indent = 24.dp,
                    modifier = if (targetItemId == "live.auto_hide_categories") targetFocusModifier else Modifier,
                )
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_show_live_source_switcher),
                    value = stringResource(R.string.settings_show_live_source_switcher_subtitle),
                    checked = uiState.showLiveSourceSwitcher,
                    onCheckedChange = viewModel::setShowLiveSourceSwitcher
                ,
                    modifier = if (targetItemId == "live.source_switcher") targetFocusModifier else Modifier,)
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_show_favorites_category),
                    value = stringResource(R.string.settings_show_favorites_category_subtitle),
                    checked = uiState.showFavoritesCategory,
                    onCheckedChange = viewModel::setShowFavoritesCategory
                ,
                    modifier = if (targetItemId == "live.favorites_category") targetFocusModifier else Modifier,)
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_show_all_channels_category),
                    value = stringResource(R.string.settings_show_all_channels_category_subtitle),
                    checked = uiState.showAllChannelsCategory,
                    onCheckedChange = viewModel::setShowAllChannelsCategory
                ,
                    modifier = if (targetItemId == "live.all_category") targetFocusModifier else Modifier,)
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_show_recent_channels_category),
                    value = stringResource(R.string.settings_show_recent_channels_category_subtitle),
                    checked = uiState.showRecentChannelsCategory,
                    onCheckedChange = viewModel::setShowRecentChannelsCategory
                ,
                    modifier = if (targetItemId == "live.recent_category") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_guide_default_category),
                    value = guideDefaultCategoryLabel,
                    onClick = { onShowGuideDefaultCategoryDialogChange(true) },
                    modifier = if (targetItemId == "guide.default_category") targetFocusModifier else Modifier,
                )
            }
            if (page == null || page == SettingsPage.HOME) {
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_top_navigation),
                    value = topNavigationSummaryLabel,
                    onClick = { onShowTopNavigationDialogChange(true) }
                ,
                    modifier = if (targetItemId == "appearance.top_navigation") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_customize_home),
                    value = homeDashboardSummaryLabel,
                    onClick = { onShowHomeDashboardDialogChange(true) }
                ,
                    modifier = if (targetItemId == "appearance.home_shelves") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_default_landing_screen),
                    value = appLandingDestinationLabel,
                    onClick = { onShowLandingScreenDialogChange(true) }
                ,
                    modifier = if (targetItemId == "appearance.landing") targetFocusModifier else Modifier,)
            }
            if (page == null || page == SettingsPage.LIVE_FILTERS) {
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_live_tv_quick_filters),
                    value = formatLiveTvQuickFiltersValue(uiState.liveTvCategoryFilters, context),
                    onClick = { onShowLiveTvFiltersDialogChange(true) }
                ,
                    modifier = if (targetItemId == "live.quick_filters") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_live_tv_quick_filter_visibility),
                    value = stringResource(uiState.liveTvQuickFilterVisibilityMode.labelResId()),
                    onClick = { onShowLiveTvQuickFilterVisibilityDialogChange(true) }
                ,
                    modifier = if (targetItemId == "live.filter_visibility") targetFocusModifier else Modifier,)
            }
            if (page == null || page == SettingsPage.LIVE_CHANNELS) {
                DefaultLiveChannelOrderSetting()
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_hide_decorative_live_rows),
                    value = stringResource(R.string.settings_hide_decorative_live_rows_subtitle),
                    checked = uiState.hideDecorativeLiveRows,
                    onCheckedChange = viewModel::setHideDecorativeLiveRows
                ,
                    modifier = if (targetItemId == "live.hide_decorative_rows") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_live_channel_numbering_mode),
                    value = stringResource(uiState.liveChannelNumberingMode.labelResId()),
                    onClick = { onShowLiveChannelNumberingDialogChange(true) }
                ,
                    modifier = if (targetItemId == "live.numbering") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_live_channel_grouping_mode),
                    value = stringResource(uiState.liveChannelGroupingMode.labelResId()),
                    onClick = { onShowLiveChannelGroupingDialogChange(true) }
                ,
                    modifier = if (targetItemId == "live.grouping") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_grouped_channel_label_mode),
                    value = stringResource(uiState.groupedChannelLabelMode.labelResId()),
                    onClick = { onShowGroupedChannelLabelDialogChange(true) },
                    enabled = uiState.liveChannelGroupingMode == LiveChannelGroupingMode.GROUPED,
                    indent = 24.dp
                ,
                    modifier = if (targetItemId == "live.group_label") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_live_variant_preference_mode),
                    value = stringResource(uiState.liveVariantPreferenceMode.labelResId()),
                    onClick = { onShowLiveVariantPreferenceDialogChange(true) },
                    enabled = uiState.liveChannelGroupingMode == LiveChannelGroupingMode.GROUPED,
                    indent = 24.dp
                ,
                    modifier = if (targetItemId == "live.variant_preference") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_category_sort_live),
                    value = formatCategorySortModeLabel(uiState.categorySortModes[ContentType.LIVE] ?: CategorySortMode.DEFAULT, context),
                    onClick = { onCategorySortDialogTypeChange(ContentType.LIVE.name) }
                ,
                    modifier = if (targetItemId == "live.sort") targetFocusModifier else Modifier,)
            }
            if (page == null || page == SettingsPage.APPEARANCE) {
                AppTextSizeSetting(
                    viewModel,
                    modifier = if (targetItemId == "appearance.text_size") targetFocusModifier else Modifier,
                )
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_time_format),
                    value = timeFormatLabel,
                    onClick = { onShowTimeFormatDialogChange(true) }
                ,
                    modifier = if (targetItemId == "appearance.time_format") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_theme),
                    value = stringResource(uiState.appTheme.labelResId()),
                    onClick = { onShowThemeDialogChange(true) }
                ,
                    modifier = if (targetItemId == "appearance.theme") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_app_language),
                    value = appLanguageLabel,
                    onClick = { onShowLanguageDialogChange(true) }
                ,
                    modifier = if (targetItemId == "appearance.language") targetFocusModifier else Modifier,)
            }
            if (page == null || page == SettingsPage.VOD_LIBRARY) {
                FeaturedCardSettings(uiState, viewModel, targetItemId, targetFocusModifier)

                ClickableSettingsRow(
                    label = stringResource(R.string.settings_vod_view_mode),
                    value = stringResource(uiState.vodViewMode.labelResId()),
                    onClick = { onShowVodViewModeDialogChange(true) }
                ,
                    modifier = if (targetItemId == "vod.view_mode") targetFocusModifier else Modifier,)
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_vod_type_badge_icons),
                    value = stringResource(
                        if (uiState.vodTypeBadgeAsIcon) R.string.settings_vod_type_badge_icons_on
                        else R.string.settings_vod_type_badge_icons_off
                    ),
                    checked = uiState.vodTypeBadgeAsIcon,
                    onCheckedChange = { viewModel.setVodTypeBadgeAsIcon(it) },
                    indent = 24.dp
                ,
                    modifier = if (targetItemId == "vod.type_badge_icon") targetFocusModifier else Modifier,)
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_vod_complete_on_open),
                    value = stringResource(
                        if (uiState.vodCategoryLoadMode == com.sergiocunduri.fastplayer.domain.model.VodCategoryLoadMode.COMPLETE_ON_OPEN) {
                            R.string.settings_vod_complete_on_open_on
                        } else {
                            R.string.settings_vod_complete_on_open_off
                        }
                    ),
                    checked = uiState.vodCategoryLoadMode == com.sergiocunduri.fastplayer.domain.model.VodCategoryLoadMode.COMPLETE_ON_OPEN,
                    onCheckedChange = { viewModel.setVodCompleteOnOpen(it) },
                    indent = 24.dp
                ,
                    modifier = if (targetItemId == "vod.complete_on_open") targetFocusModifier else Modifier,)
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_vod_infinite_scroll),
                    value = stringResource(
                        if (uiState.vodInfiniteScroll) R.string.settings_vod_infinite_scroll_on
                        else R.string.settings_vod_infinite_scroll_off
                    ),
                    checked = uiState.vodInfiniteScroll,
                    onCheckedChange = { viewModel.setVodInfiniteScroll(it) },
                    indent = 24.dp
                ,
                    modifier = if (targetItemId == "vod.infinite_scroll") targetFocusModifier else Modifier,)
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_vod_portal_search),
                    value = stringResource(
                        if (uiState.vodPortalSearch) R.string.settings_vod_portal_search_on
                        else R.string.settings_vod_portal_search_off
                    ),
                    checked = uiState.vodPortalSearch,
                    onCheckedChange = { viewModel.setVodPortalSearch(it) },
                    indent = 24.dp
                ,
                    modifier = if (targetItemId == "vod.portal_search") targetFocusModifier else Modifier,)
                Text(
                    text = stringResource(R.string.settings_trakt_discovery_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = OnSurface,
                    modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                )
                Text(
                    text = stringResource(R.string.settings_trakt_discovery_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceDim,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_trakt_discovery_trending_movies),
                    value = stringResource(
                        if (uiState.showTraktTrendingMovies) R.string.settings_trakt_discovery_visible
                        else R.string.settings_trakt_discovery_hidden
                    ),
                    checked = uiState.showTraktTrendingMovies,
                    onCheckedChange = viewModel::setShowTraktTrendingMovies,
                    indent = 24.dp,
                    modifier = if (targetItemId == "vod.trakt_trending_movies") targetFocusModifier else Modifier,
                )
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_trakt_discovery_popular_movies),
                    value = stringResource(
                        if (uiState.showTraktPopularMovies) R.string.settings_trakt_discovery_visible
                        else R.string.settings_trakt_discovery_hidden
                    ),
                    checked = uiState.showTraktPopularMovies,
                    onCheckedChange = viewModel::setShowTraktPopularMovies,
                    indent = 24.dp,
                    modifier = if (targetItemId == "vod.trakt_popular_movies") targetFocusModifier else Modifier,
                )
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_trakt_discovery_trending_series),
                    value = stringResource(
                        if (uiState.showTraktTrendingSeries) R.string.settings_trakt_discovery_visible
                        else R.string.settings_trakt_discovery_hidden
                    ),
                    checked = uiState.showTraktTrendingSeries,
                    onCheckedChange = viewModel::setShowTraktTrendingSeries,
                    indent = 24.dp,
                    modifier = if (targetItemId == "vod.trakt_trending_series") targetFocusModifier else Modifier,
                )
                SwitchSettingsRow(
                    label = stringResource(R.string.settings_trakt_discovery_popular_series),
                    value = stringResource(
                        if (uiState.showTraktPopularSeries) R.string.settings_trakt_discovery_visible
                        else R.string.settings_trakt_discovery_hidden
                    ),
                    checked = uiState.showTraktPopularSeries,
                    onCheckedChange = viewModel::setShowTraktPopularSeries,
                    indent = 24.dp,
                    modifier = if (targetItemId == "vod.trakt_popular_series") targetFocusModifier else Modifier,
                )
            }
            if (page == null || page == SettingsPage.VOD_ORGANIZATION) {
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_vod_duplicate_handling_mode),
                    value = stringResource(uiState.vodDuplicateHandlingMode.labelResId()),
                    onClick = { onShowVodDuplicateHandlingDialogChange(true) }
                ,
                    modifier = if (targetItemId == "vod.duplicate_handling") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_vod_variant_preference_mode),
                    value = stringResource(uiState.vodVariantPreferenceMode.labelResId()),
                    onClick = { onShowVodVariantPreferenceDialogChange(true) },
                    enabled = uiState.vodDuplicateHandlingMode != VodDuplicateHandlingMode.SHOW_ALL,
                    indent = 24.dp
                ,
                    modifier = if (targetItemId == "vod.variant_preference") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_category_sort_movies),
                    value = formatCategorySortModeLabel(uiState.categorySortModes[ContentType.MOVIE] ?: CategorySortMode.DEFAULT, context),
                    onClick = { onCategorySortDialogTypeChange(ContentType.MOVIE.name) }
                ,
                    modifier = if (targetItemId == "vod.movie_sort") targetFocusModifier else Modifier,)
                ClickableSettingsRow(
                    label = stringResource(R.string.settings_category_sort_series),
                    value = formatCategorySortModeLabel(uiState.categorySortModes[ContentType.SERIES] ?: CategorySortMode.DEFAULT, context),
                    onClick = { onCategorySortDialogTypeChange(ContentType.SERIES.name) }
                ,
                    modifier = if (targetItemId == "vod.series_sort") targetFocusModifier else Modifier,)
            }
        }
    }
    if (page == null || page == SettingsPage.REMOTE) item {
        RemoteShortcutSettingsPanel(
            uiState = uiState,
            context = context,
            onRemoteShortcutDialogTargetChange = onRemoteShortcutDialogTargetChange,
            targetItemId = targetItemId,
            targetFocusModifier = targetFocusModifier,
        )
    }
}

@Composable
private fun RemoteShortcutSettingsPanel(
    uiState: SettingsUiState,
    context: android.content.Context,
    onRemoteShortcutDialogTargetChange: (RemoteShortcutDialogTarget?) -> Unit,
    targetItemId: String? = null,
    targetFocusModifier: Modifier = Modifier,
) {
    val requestedTarget = remoteShortcutTargetFromId(targetItemId)
    var selectedProfileStorage by rememberSaveable {
        mutableStateOf((requestedTarget?.first ?: RemoteShortcutProfile.GLOBAL).storageValue)
    }
    androidx.compose.runtime.LaunchedEffect(requestedTarget?.first) {
        requestedTarget?.first?.let { selectedProfileStorage = it.storageValue }
    }
    val selectedProfile = RemoteShortcutProfile.fromStorage(selectedProfileStorage)
        ?: RemoteShortcutProfile.GLOBAL

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(
            color = com.sergiocunduri.fastplayer.core.ui.design.AppColors.Divider,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .settingsDetailPanel()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_remote_shortcuts_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurface
                )
                Text(
                    text = stringResource(R.string.settings_remote_shortcuts_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceDim
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RemoteShortcutLegendChip(RemoteColorButton.RED)
                RemoteShortcutLegendChip(RemoteColorButton.GREEN)
                RemoteShortcutLegendChip(RemoteColorButton.YELLOW)
                RemoteShortcutLegendChip(RemoteColorButton.BLUE)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RemoteShortcutProfile.entries.forEach { profile ->
                    RemoteShortcutProfileTab(
                        profile = profile,
                        selected = profile == selectedProfile,
                        onClick = { selectedProfileStorage = profile.storageValue },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            RemoteShortcutGrid(
                profile = selectedProfile,
                uiState = uiState,
                context = context,
                onRemoteShortcutDialogTargetChange = onRemoteShortcutDialogTargetChange,
                targetButton = requestedTarget?.takeIf { it.first == selectedProfile }?.second,
                targetFocusModifier = targetFocusModifier,
            )
        }
    }
}

@Composable
private fun RemoteShortcutLegendChip(button: RemoteColorButton) {
    Row(
        modifier = Modifier
            .background(com.sergiocunduri.fastplayer.core.ui.theme.SurfaceElevated, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(button.accentColor(), CircleShape)
        )
        Text(
            text = stringResource(button.labelResId()),
            style = MaterialTheme.typography.labelMedium,
            color = OnSurface
        )
    }
}

@Composable
private fun RemoteShortcutProfileTab(
    profile: RemoteShortcutProfile,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvClickableSurface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) Primary.copy(alpha = 0.16f) else com.sergiocunduri.fastplayer.core.ui.theme.SurfaceElevated,
            focusedContainerColor = Primary.copy(alpha = 0.22f)
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(profile.labelResId()),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Primary else OnSurface,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun RemoteShortcutGrid(
    profile: RemoteShortcutProfile,
    uiState: SettingsUiState,
    context: android.content.Context,
    onRemoteShortcutDialogTargetChange: (RemoteShortcutDialogTarget?) -> Unit,
    targetButton: RemoteColorButton? = null,
    targetFocusModifier: Modifier = Modifier,
) {
    val buttons = RemoteColorButton.entries
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        buttons.chunked(2).forEach { rowButtons ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowButtons.forEach { button ->
                    RemoteShortcutButtonCard(
                        profile = profile,
                        button = button,
                        uiState = uiState,
                        context = context,
                        modifier = Modifier
                            .weight(1f)
                            .then(if (button == targetButton) targetFocusModifier else Modifier),
                        onClick = {
                            onRemoteShortcutDialogTargetChange(
                                RemoteShortcutDialogTarget(profile, button)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RemoteShortcutButtonCard(
    profile: RemoteShortcutProfile,
    button: RemoteColorButton,
    uiState: SettingsUiState,
    context: android.content.Context,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val selection = uiState.remoteShortcutPreferences.selection(profile, button)
    val resolvedLabel = context.getString(selection.resolve(profile, button).labelResId())
    val detailLabel = formatRemoteShortcutSelectionLabel(selection, profile, button, context)

    TvClickableSurface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(16.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = button.accentColor().copy(alpha = 0.10f),
            focusedContainerColor = button.accentColor().copy(alpha = 0.18f)
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(button.accentColor(), CircleShape)
                )
                Text(
                    text = stringResource(button.labelResId()),
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurface
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = resolvedLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = OnSurface
                )
                Text(
                    text = detailLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceDim
                )
            }
        }
    }
}

private fun RemoteColorButton.accentColor(): Color = when (this) {
    RemoteColorButton.RED -> AccentRed
    RemoteColorButton.GREEN -> AccentGreen
    RemoteColorButton.YELLOW -> AccentAmber
    RemoteColorButton.BLUE -> AccentCyan
}

private fun AppTheme.labelResId(): Int = when (this) {
    AppTheme.CLASSIC_BLUE -> R.string.settings_theme_classic_blue
    AppTheme.M3_PURPLE -> R.string.settings_theme_m3_purple
    AppTheme.LIGHT -> R.string.settings_theme_light
    AppTheme.FOREST -> R.string.settings_theme_forest
    AppTheme.SUNSET -> R.string.settings_theme_sunset
    AppTheme.OCEAN -> R.string.settings_theme_ocean
    AppTheme.ROSE -> R.string.settings_theme_rose
    AppTheme.AMOLED_BLACK -> R.string.settings_theme_amoled_black
    AppTheme.VINTAGE -> R.string.settings_theme_vintage
}

@Composable
internal fun TmdbCustomApiKeyDialog(
    initialValue: String,
    connectionStatus: TmdbConnectionStatus,
    onTestConnection: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    val palette = AppColors.current
    var apiKey by rememberSaveable(initialValue) { mutableStateOf(initialValue) }

    PremiumDialog(
        title = stringResource(R.string.settings_tmdb_custom_api_key),
        subtitle = stringResource(R.string.settings_tmdb_instructions),
        onDismissRequest = onDismiss,
        widthFraction = 0.60f,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.settings_tmdb_custom_api_key_placeholder),
                            color = palette.textTertiary,
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = palette.surfaceElevated,
                        unfocusedContainerColor = palette.surfaceElevated,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (connectionStatus != TmdbConnectionStatus.IDLE) {
                    val statusColor = when (connectionStatus) {
                        TmdbConnectionStatus.SUCCESS -> AccentGreen
                        TmdbConnectionStatus.TESTING -> palette.textSecondary
                        TmdbConnectionStatus.MISSING_KEY,
                        TmdbConnectionStatus.INVALID_KEY,
                        TmdbConnectionStatus.NETWORK_ERROR -> AccentRed
                        TmdbConnectionStatus.IDLE -> palette.textSecondary
                    }
                    Text(
                        text = stringResource(connectionStatus.labelResId()),
                        color = statusColor,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        footer = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PremiumDialogFooterButton(
                    label = stringResource(R.string.settings_cancel),
                    onClick = onDismiss,
                )
                PremiumDialogFooterButton(
                    label = stringResource(R.string.settings_tmdb_test_connection),
                    onClick = { onTestConnection(apiKey.trim()) },
                    enabled = connectionStatus != TmdbConnectionStatus.TESTING && apiKey.trim().isNotEmpty(),
                )
                if (initialValue.isNotBlank()) {
                    PremiumDialogFooterButton(
                        label = stringResource(R.string.settings_tmdb_clear),
                        onClick = { onSave("") },
                    )
                }
                PremiumDialogActionButton(
                    label = stringResource(R.string.settings_save),
                    onClick = { onSave(apiKey.trim()) },
                )
            }
        },
    )
}

internal fun TmdbConnectionStatus.labelResId(): Int = when (this) {
    TmdbConnectionStatus.IDLE -> R.string.settings_tmdb_custom_api_key_default
    TmdbConnectionStatus.TESTING -> R.string.settings_tmdb_testing_connection
    TmdbConnectionStatus.SUCCESS -> R.string.settings_tmdb_test_success
    TmdbConnectionStatus.MISSING_KEY -> R.string.settings_tmdb_test_missing_key
    TmdbConnectionStatus.INVALID_KEY -> R.string.settings_tmdb_test_invalid_key
    TmdbConnectionStatus.NETWORK_ERROR -> R.string.settings_tmdb_test_network_error
}

@Composable
internal fun TmdbLanguageDialog(
    selectedLanguage: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val options = remember {
        listOf(
            "es-ES" to "Español (España) · es-ES",
            "es-MX" to "Español (México / LAT) · es-MX",
            "en-US" to "English (US) · en-US",
            "pt-BR" to "Português (Brasil) · pt-BR",
            "fr-FR" to "Français · fr-FR",
            "de-DE" to "Deutsch · de-DE",
            "it-IT" to "Italiano · it-IT",
        )
    }

    SettingsSingleChoiceDialog(
        title = stringResource(R.string.settings_tmdb_language),
        onDismiss = onDismiss,
    ) {
        options.forEach { (code, label) ->
            SettingsChoiceOption(
                label = label,
                selected = selectedLanguage.equals(code, ignoreCase = true),
                onSelect = { onSelect(code) },
            )
        }
    }
}

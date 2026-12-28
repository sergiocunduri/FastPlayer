package com.sergiocunduri.fastplayer.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.sergiocunduri.fastplayer.app.navigation.graph.registerLiveGraph
import com.sergiocunduri.fastplayer.app.ui.components.shell.AppNavigationChrome
import com.sergiocunduri.fastplayer.app.ui.components.shell.AppScreenScaffold
import com.sergiocunduri.fastplayer.feature.settings.presentation.BackupImportPreviewDialog
import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.core.navigation.NavigationActions
import com.sergiocunduri.fastplayer.core.navigation.NavigationOptions
import com.sergiocunduri.fastplayer.core.ui.components.shell.UiDestination
import com.sergiocunduri.fastplayer.feature.settings.navigation.registerSettingsGraph
import com.sergiocunduri.fastplayer.feature.settings.parental.ParentalControlGroupScreen
import com.sergiocunduri.fastplayer.feature.settings.api.SettingsPlatformHost
import com.sergiocunduri.fastplayer.feature.settings.presentation.SettingsScreen
import com.sergiocunduri.fastplayer.feature.playback.api.PlaybackPlatformHost
import com.sergiocunduri.fastplayer.feature.playback.navigation.registerPlaybackGraph
import com.sergiocunduri.fastplayer.feature.provider.api.ProviderBackupPreviewRequest
import com.sergiocunduri.fastplayer.feature.provider.navigation.registerProviderGraph
import com.sergiocunduri.fastplayer.app.navigation.toLivePlayerRequest
import com.sergiocunduri.fastplayer.app.navigation.toPlayerNavigationRequest
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogChannelPlaybackContext
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogDashboardShelfCustomizationContent
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogNavigationChrome
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogPlatformHost
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogScaffoldContent
import com.sergiocunduri.fastplayer.feature.catalog.navigation.registerCatalogGraph
import com.sergiocunduri.fastplayer.feature.settings.presentation.DashboardShelfCustomizationDialog
import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.feature.system.api.SystemScaffoldContent
import com.sergiocunduri.fastplayer.feature.system.navigation.SystemRoutePatterns
import com.sergiocunduri.fastplayer.feature.system.navigation.registerSystemGraph

@Composable
internal fun AppNavHost(
    navController: NavHostController,
    actions: NavigationActions,
    catalogDetailActions: CatalogDetailNavigationActions,
    payloads: AppNavigationPayloads,
    catalogPlatformHost: CatalogPlatformHost?,
    playbackPlatformHost: PlaybackPlatformHost?,
    settingsPlatformHost: SettingsPlatformHost,
    navigationDestinations: List<UiDestination>,
    startupReady: Boolean,
    onStartupNavigationRequested: (popUpTo: AppDestination) -> Unit,
    onTopLevelDestinationRequested: (AppDestination) -> Unit,
    onCloseApp: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = SystemRoutePatterns.WELCOME
    ) {
        registerSystemGraph(
            actions = actions,
            startupReady = startupReady,
            onStartupNavigationRequested = onStartupNavigationRequested,
            onTopLevelDestinationRequested = onTopLevelDestinationRequested,
            scaffold = appSystemScaffold(onTopLevelDestinationRequested),
        )
        registerProviderGraph(
            actions = actions,
            startupReady = startupReady,
            onStartupNavigationRequested = onStartupNavigationRequested,
            backupPreviewContent = { request: ProviderBackupPreviewRequest ->
                BackupImportPreviewDialog(
                    preview = request.preview,
                    plan = request.plan,
                    onDismiss = request.onDismiss,
                    onStrategySelected = request.onStrategySelected,
                    onImportPreferencesChanged = request.onImportPreferencesChanged,
                    onImportProvidersChanged = request.onImportProvidersChanged,
                    onImportSavedLibraryChanged = request.onImportSavedLibraryChanged,
                    onImportPlaybackHistoryChanged = request.onImportPlaybackHistoryChanged,
                    onImportMultiViewChanged = request.onImportMultiViewChanged,
                    onImportRecordingSchedulesChanged = request.onImportRecordingSchedulesChanged,
                    onImportStremioAddonsChanged = request.onImportStremioAddonsChanged,
                    isImporting = request.isImporting,
                    onConfirm = request.onConfirm
                )
            }
        )
        registerLiveGraph(actions, onTopLevelDestinationRequested)
        registerCatalogGraph(
            actions = actions,
            platformHost = catalogPlatformHost,
            scaffold = appCatalogScaffold(onTopLevelDestinationRequested),
            dashboardShelfCustomizationContent = appDashboardShelfCustomizationContent(),
            stremioContent = { false },
            onTopLevelDestinationRequested = onTopLevelDestinationRequested,
            onOpenMovieDetail = catalogDetailActions::openMovieDetail,
            onOpenSeriesDetail = catalogDetailActions::openSeriesDetail,
            onPlayChannel = { channel, playbackContext ->
                actions.openPlayer(
                    channel.toLivePlayerRequest(
                        categoryId = playbackContext.categoryId,
                        providerId = playbackContext.providerId,
                        isVirtual = playbackContext.isVirtual,
                        combinedProfileId = playbackContext.combinedProfileId,
                        returnDestination = playbackContext.returnDestination
                    )
                )
            },
            onPlayMovie = { movie, returnDestination ->
                actions.openPlayer(movie.toPlayerNavigationRequest(returnDestination))
            },
            onPlayEpisode = { episode, series, returnDestination ->
                actions.openPlayer(
                    episode.toPlayerNavigationRequest(
                        returnDestination = returnDestination,
                        remoteSeriesId = series.providerSeriesId?.trim()?.takeIf(String::isNotBlank)
                            ?: series.seriesId.takeIf { it > 0L }?.toString()
                    )
                )
            },
            onPlayHistory = { history, returnDestination ->
                when (history.contentType) {
                    ContentType.SERIES -> actions.navigate(
                        AppDestination.SeriesDetail(history.contentId, returnDestination),
                        NavigationOptions(launchSingleTop = true)
                    )
                    ContentType.LIVE,
                    ContentType.MOVIE,
                    ContentType.VOD,
                    ContentType.SERIES_EPISODE -> actions.openPlayer(
                        history.toPlayerNavigationRequest(returnDestination)
                    )
                }
            },
            consumeMoviePresentationHint = payloads::consumeMoviePresentationHint,
            consumeSeriesPresentationHint = payloads::consumeSeriesPresentationHint,
            decodeDestination = AppRouteCodec::decode,
        )
        registerPlaybackGraph(actions, playbackPlatformHost, payloads::consumePlayerRequest)
        registerSettingsGraph(
            actions = actions,
            platformHost = settingsPlatformHost,
            navigationDestinations = navigationDestinations,
            settingsContent = { backupUri, openOpenSubtitlesSignIn, openTrakt, platformHost, destinations, onBack ->
                SettingsScreen(
                    onNavigate = { route ->
                        AppRouteCodec.decode(route)?.let(onTopLevelDestinationRequested)
                    },
                    currentRoute = AppRoutePatterns.SETTINGS,
                    platformHost = platformHost,
                    navigationDestinations = destinations,
                    onBack = onBack,
                    onAddProvider = dropUnlessResumed {
                        actions.navigate(AppDestination.ProviderSetup())
                    },
                    onEditProvider = { provider ->
                        actions.navigate(
                            AppDestination.ProviderSetup(providerId = provider.id),
                            NavigationOptions(launchSingleTop = true)
                        )
                    },
                    onNavigateToParentalControl = { providerId ->
                        actions.navigate(
                            AppDestination.ParentalControlGroups(providerId),
                            NavigationOptions(launchSingleTop = true)
                        )
                    },
                    initialBackupImportUri = backupUri,
                    openOpenSubtitlesSignIn = openOpenSubtitlesSignIn,
                    openTrakt = openTrakt,
                    onCloseApp = onCloseApp
                )
            },
            parentalControlContent = { onBack, destinations ->
                ParentalControlGroupScreen(
                    currentRoute = AppRoutePatterns.SETTINGS,
                    onNavigate = { route ->
                        AppRouteCodec.decode(route)?.let(onTopLevelDestinationRequested)
                    },
                    onBack = onBack,
                    navigationDestinations = destinations,
                    channelOrderContent = { providerId, category, openModePickerOnStart, dismiss ->
                        com.sergiocunduri.fastplayer.feature.live.home.ProviderChannelOrderEditor(
                            providerId, category, dismiss, openModePickerOnStart
                        )
                    },
                    channelOrderSummaryContent = { providerId, category, onChannelOrder, onReorderChannels ->
                        com.sergiocunduri.fastplayer.feature.live.home.ProviderCategoryChannelOrderControl(
                            providerId, category, onChannelOrder, onReorderChannels
                        )
                    },
                    categoryOrderContent = { providerId, dismiss ->
                        com.sergiocunduri.fastplayer.feature.live.home.ProviderCategoryOrderEditor(providerId, dismiss)
                    },
                )
            }
        )
    }
}

private fun appSystemScaffold(
    onTopLevelDestinationRequested: (AppDestination) -> Unit,
): SystemScaffoldContent = { destination, title, subtitle, compactHeader, showScreenHeader, content ->
    AppScreenScaffold(
        currentRoute = AppRouteCodec.encode(destination),
        onNavigate = { route -> AppRouteCodec.decode(route)?.let(onTopLevelDestinationRequested) },
        title = title,
        subtitle = subtitle,
        navigationChrome = AppNavigationChrome.TopBar,
        compactHeader = compactHeader,
        showScreenHeader = showScreenHeader,
        content = content,
    )
}

private fun appCatalogScaffold(
    onTopLevelDestinationRequested: (AppDestination) -> Unit
): CatalogScaffoldContent = { currentDestination, title, subtitle, chrome, topBarVisible, compactHeader, showScreenHeader, content ->
    AppScreenScaffold(
        currentRoute = AppRouteCodec.encode(currentDestination),
        onNavigate = { route -> AppRouteCodec.decode(route)?.let(onTopLevelDestinationRequested) },
        title = title,
        subtitle = subtitle,
        navigationChrome = when (chrome) {
            CatalogNavigationChrome.Rail -> AppNavigationChrome.Rail
            CatalogNavigationChrome.TopBar -> AppNavigationChrome.TopBar
        },
        topBarVisible = topBarVisible,
        compactHeader = compactHeader,
        showScreenHeader = showScreenHeader,
        content = content
    )
}

private fun appDashboardShelfCustomizationContent(): CatalogDashboardShelfCustomizationContent =
    { currentShelves, onDismiss, onSave ->
        DashboardShelfCustomizationDialog(
            currentShelves = currentShelves,
            onDismiss = onDismiss,
            onSave = onSave
        )
    }

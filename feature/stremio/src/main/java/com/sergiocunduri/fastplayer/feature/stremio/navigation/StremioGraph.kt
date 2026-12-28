package com.sergiocunduri.fastplayer.feature.stremio.navigation

import androidx.navigation.NavHostController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.navArgument
import androidx.compose.ui.res.stringResource
import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.core.navigation.NavigationActions
import com.sergiocunduri.fastplayer.core.navigation.PlayerNavigationRequest
import com.sergiocunduri.fastplayer.feature.stremio.api.StremioScaffoldContent
import com.sergiocunduri.fastplayer.feature.stremio.presentation.AddonsScreen
import com.sergiocunduri.fastplayer.feature.stremio.presentation.StremioItemDetailScreen
import com.sergiocunduri.fastplayer.feature.stremio.presentation.StremioVisibilityHost
import com.sergiocunduri.fastplayer.feature.stremio.presentation.StremioBrowseScreen
import com.sergiocunduri.fastplayer.feature.stremio.presentation.AddonsViewModel
import com.sergiocunduri.fastplayer.feature.stremio.presentation.StremioCatalogBrowseViewModel
import com.sergiocunduri.fastplayer.feature.stremio.R

fun NavGraphBuilder.registerStremioGraph(
    navController: NavHostController,
    actions: NavigationActions,
    onTopLevelDestinationRequested: (AppDestination) -> Unit,
    scaffold: StremioScaffoldContent
) {
    composable(StremioRoutePatterns.ADDONS) {
        StremioVisibilityHost(
            scaffold = scaffold,
            onOpenSettings = { actions.navigate(AppDestination.Settings()) },
            title = stringResource(R.string.extensions_title),
            showExtensionsTabs = true,
            onNavigateToPlugins = { onTopLevelDestinationRequested(AppDestination.Plugins) },
            content = {
                AddonsScreen(
                    scaffold = scaffold,
                    onNavigateToPlugins = { onTopLevelDestinationRequested(AppDestination.Plugins) },
                    onOpenBrowse = { navController.navigate(StremioRoutePatterns.BROWSE) }
                )
            }
        )
    }
    composable(StremioRoutePatterns.BROWSE) { backStackEntry ->
        val addonsEntry = remember(backStackEntry) {
            navController.getBackStackEntry(StremioRoutePatterns.ADDONS)
        }
        val addonsViewModel: AddonsViewModel = hiltViewModel(viewModelStoreOwner = addonsEntry)
        val browseViewModel: StremioCatalogBrowseViewModel = hiltViewModel(viewModelStoreOwner = addonsEntry)
        StremioVisibilityHost(
            scaffold = scaffold,
            onOpenSettings = { actions.navigate(AppDestination.Settings()) },
            title = stringResource(R.string.stremio_browse_title),
            content = { accessState ->
                StremioBrowseScreen(
                    scaffold = scaffold,
                    showContinueWatching = accessState.showContinueWatching,
                    addonsViewModel = addonsViewModel,
                    browseViewModel = browseViewModel,
                    onManageAddons = { navController.popBackStack(StremioRoutePatterns.ADDONS, false) },
                    onOpenItem = { addonId, preview ->
                        navController.navigate(StremioRoutePatterns.itemRoute(addonId, preview))
                    },
                    onOpenHistory = { history, originAddonId ->
                        navController.navigate(StremioRoutePatterns.historyRoute(originAddonId, history))
                    }
                )
            }
        )
    }
    composable(
        route = StremioRoutePatterns.ITEM,
        arguments = listOf(
            navArgument("originAddonId") { type = NavType.LongType },
            navArgument("type") { type = NavType.StringType },
            navArgument("exactId") { type = NavType.StringType },
            navArgument("name") { type = NavType.StringType },
            navArgument("poster") { type = NavType.StringType; defaultValue = "" },
            navArgument("description") { type = NavType.StringType; defaultValue = "" },
            navArgument("releaseInfo") { type = NavType.StringType; defaultValue = "" },
            navArgument("replayVideoId") { type = NavType.StringType; defaultValue = "" },
            navArgument("replayOriginKey") { type = NavType.StringType; defaultValue = "" },
            navArgument("replayRequiresOrigin") { type = NavType.BoolType; defaultValue = false }
        )
    ) {
        StremioVisibilityHost(
            scaffold = scaffold,
            onOpenSettings = { actions.navigate(AppDestination.Settings()) },
            title = stringResource(R.string.stremio_title),
            content = {
                StremioItemDetailScreen(
                    scaffold = scaffold,
                    onBack = { navController.popBackStack() },
                    onPlay = { handoff ->
                        actions.openPlayer(
                            PlayerNavigationRequest(
                                streamUrl = handoff.streamUrl,
                                title = handoff.title,
                                contentType = handoff.contentType,
                                artworkUrl = handoff.artworkUrl,
                                returnDestination = null,
                                stremioPlaybackReference = handoff.reference,
                                stremioMediaRequestHeaders = handoff.mediaRequestHeaders,
                                stremioInlineSubtitles = handoff.inlineSubtitles
                            )
                        )
                    }
                )
            }
        )
    }
}

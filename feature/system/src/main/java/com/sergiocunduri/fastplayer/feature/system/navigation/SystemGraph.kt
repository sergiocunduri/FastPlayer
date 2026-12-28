package com.sergiocunduri.fastplayer.feature.system.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.core.navigation.NavigationActions
import com.sergiocunduri.fastplayer.core.navigation.NavigationOptions
import com.sergiocunduri.fastplayer.feature.system.api.SystemScaffoldContent
import com.sergiocunduri.fastplayer.feature.system.presentation.downloads.DownloadsScreen
import com.sergiocunduri.fastplayer.feature.system.presentation.plugins.PluginsScreen
import com.sergiocunduri.fastplayer.feature.system.presentation.welcome.WelcomeScreen

fun NavGraphBuilder.registerSystemGraph(
    actions: NavigationActions,
    startupReady: Boolean,
    onStartupNavigationRequested: (AppDestination) -> Unit,
    onTopLevelDestinationRequested: (AppDestination) -> Unit,
    scaffold: SystemScaffoldContent,
) {
    composable(SystemRoutePatterns.WELCOME) {
        WelcomeScreen(
            onNavigateToHome = dropUnlessResumed {
                onStartupNavigationRequested(AppDestination.Welcome)
            },
            startupReady = startupReady,
            onNavigateToSetup = dropUnlessResumed {
                actions.navigate(
                    AppDestination.ProviderSetup(),
                    NavigationOptions(popUpTo = AppDestination.Welcome, inclusive = true),
                )
            },
        )
    }
    composable(SystemRoutePatterns.DOWNLOADS) {
        DownloadsScreen(scaffold = scaffold)
    }
    composable(SystemRoutePatterns.PLUGINS) {
        PluginsScreen(
            scaffold = scaffold,
            onNavigateToStremioAddons = { onTopLevelDestinationRequested(AppDestination.Addons) }
        )
    }
}

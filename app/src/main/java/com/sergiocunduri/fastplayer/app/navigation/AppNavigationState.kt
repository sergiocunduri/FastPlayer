package com.sergiocunduri.fastplayer.app.navigation

import com.sergiocunduri.fastplayer.domain.model.AppTopLevelDestination
import com.sergiocunduri.fastplayer.domain.model.CatalogLayout
import com.sergiocunduri.fastplayer.domain.model.ContentType

data class AppNavigationState(
    val startupTarget: StartupNavigationTarget? = null,
    val topLevelDestinations: List<AppTopLevelDestination> = AppTopLevelDestination.defaultOrder,
    val catalogLayout: CatalogLayout? = null,
    val lastSplitCatalogType: ContentType = ContentType.MOVIE,
    val splitPreferenceReady: Boolean = false
)

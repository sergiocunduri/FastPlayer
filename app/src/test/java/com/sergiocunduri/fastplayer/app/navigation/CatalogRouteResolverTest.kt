package com.sergiocunduri.fastplayer.app.navigation

import com.google.common.truth.Truth.assertThat
import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.domain.model.CatalogLayout
import com.sergiocunduri.fastplayer.domain.model.ContentType
import org.junit.Test

class CatalogRouteResolverTest {
    @Test
    fun unifiedAndUnknownLayoutsUseVodRoute() {
        assertThat(resolveCatalogDestination(CatalogLayout.UNIFIED_VOD, AppDestination.Movies, ContentType.MOVIE, true))
            .isEqualTo(AppDestination.Vod)
        assertThat(resolveCatalogDestination(CatalogLayout.UNKNOWN, AppDestination.Series, ContentType.SERIES, true))
            .isEqualTo(AppDestination.Vod)
    }

    @Test
    fun splitLayoutWaitsForDestinationPreferenceBeforeRedirecting() {
        assertThat(resolveCatalogDestination(CatalogLayout.SPLIT, AppDestination.Vod, ContentType.SERIES, false))
            .isEqualTo(AppDestination.Vod)
        assertThat(resolveCatalogDestination(CatalogLayout.SPLIT, AppDestination.Vod, ContentType.SERIES, true))
            .isEqualTo(AppDestination.Series)
    }
}

package com.sergiocunduri.fastplayer.app.navigation

import com.sergiocunduri.fastplayer.core.navigation.AppDestination
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.model.Series

internal interface CatalogDetailNavigationActions {
    fun openMovieDetail(movie: Movie, returnDestination: AppDestination? = null)
    fun openSeriesDetail(series: Series, returnDestination: AppDestination? = null)
}

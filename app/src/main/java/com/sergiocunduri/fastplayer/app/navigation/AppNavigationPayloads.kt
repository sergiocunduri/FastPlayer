package com.sergiocunduri.fastplayer.app.navigation

import androidx.navigation.NavBackStackEntry
import com.sergiocunduri.fastplayer.core.navigation.PlayerNavigationRequest
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.model.MovieDetailPresentationHint
import com.sergiocunduri.fastplayer.domain.model.Series
import com.sergiocunduri.fastplayer.domain.model.SeriesDetailPresentationHint

internal interface AppNavigationPayloads {
    fun consumePlayerRequest(entry: NavBackStackEntry): PlayerNavigationRequest?
    fun consumeMoviePresentationHint(entry: NavBackStackEntry): MovieDetailPresentationHint?
    fun consumeSeriesPresentationHint(entry: NavBackStackEntry): SeriesDetailPresentationHint?
}

internal fun Movie.toMovieDetailPresentationHint(): MovieDetailPresentationHint? {
    if (variants.isEmpty()) return null
    return MovieDetailPresentationHint(
        providerId = providerId,
        logicalGroupId = logicalGroupId,
        variants = variants,
        duplicateConfidence = duplicateConfidence
    )
}

internal fun Series.toSeriesDetailPresentationHint(): SeriesDetailPresentationHint? {
    if (variants.isEmpty()) return null
    return SeriesDetailPresentationHint(
        providerId = providerId,
        logicalGroupId = logicalGroupId,
        variants = variants,
        duplicateConfidence = duplicateConfidence
    )
}

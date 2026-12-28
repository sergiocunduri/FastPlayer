package com.sergiocunduri.fastplayer.domain.repository

import com.sergiocunduri.fastplayer.domain.model.Episode
import com.sergiocunduri.fastplayer.domain.model.Movie
import com.sergiocunduri.fastplayer.domain.model.Series

/**
 * Enriched metadata resolved from TMDB for catalog, detail screens, and player OSD.
 */
data class TmdbEnrichedMetadata(
    val tmdbId: Long,
    val title: String? = null,
    val overview: String? = null,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val voteAverage: Float = 0f,
    val releaseDate: String? = null,
    val year: String? = null,
    val runtimeMinutes: Int = 0,
    val genres: String? = null,
    val cast: String? = null,
    val director: String? = null,
    val episodeTitle: String? = null,
    val episodeOverview: String? = null,
)

sealed interface TmdbConnectionTestResult {
    data object Success : TmdbConnectionTestResult
    data object MissingKey : TmdbConnectionTestResult
    data object InvalidKey : TmdbConnectionTestResult
    data class NetworkError(val code: Int? = null) : TmdbConnectionTestResult
}

interface TmdbMetadataRepository {
    suspend fun isConfigured(): Boolean
    suspend fun testConnection(candidateKey: String? = null): TmdbConnectionTestResult
    suspend fun enrichMovie(movie: Movie): Movie
    suspend fun enrichSeries(series: Series): Series
    suspend fun enrichSeasonEpisodes(
        seriesTmdbId: Long,
        seasonNumber: Int,
        episodes: List<Episode>,
    ): List<Episode>

    suspend fun getMovieOverlayMetadata(movie: Movie): TmdbEnrichedMetadata?
    suspend fun getEpisodeOverlayMetadata(
        seriesTmdbId: Long?,
        seriesName: String,
        seasonNumber: Int,
        episodeNumber: Int,
    ): TmdbEnrichedMetadata?
}

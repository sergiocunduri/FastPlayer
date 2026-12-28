package com.sergiocunduri.fastplayer.data.remote.tmdb

import com.google.gson.annotations.SerializedName

data class TmdbSearchMovieResponse(
    val results: List<TmdbMovieSummaryDto> = emptyList(),
)

data class TmdbMovieSummaryDto(
    val id: Long,
    val title: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
)

data class TmdbMovieDetailDto(
    val id: Long,
    val title: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    val runtime: Int? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
    val genres: List<TmdbGenreDto> = emptyList(),
    val credits: TmdbCreditsDto? = null,
)

data class TmdbSearchTvResponse(
    val results: List<TmdbTvSummaryDto> = emptyList(),
)

data class TmdbTvSummaryDto(
    val id: Long,
    val name: String? = null,
    @SerializedName("original_name") val originalName: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
)

data class TmdbTvDetailDto(
    val id: Long,
    val name: String? = null,
    @SerializedName("original_name") val originalName: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("episode_run_time") val episodeRunTime: List<Int> = emptyList(),
    @SerializedName("vote_average") val voteAverage: Float = 0f,
    val genres: List<TmdbGenreDto> = emptyList(),
    val seasons: List<TmdbSeasonSummaryDto> = emptyList(),
    val credits: TmdbCreditsDto? = null,
)

data class TmdbSeasonSummaryDto(
    @SerializedName("season_number") val seasonNumber: Int,
    val name: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("episode_count") val episodeCount: Int = 0,
)

data class TmdbSeasonDetailDto(
    @SerializedName("season_number") val seasonNumber: Int,
    val name: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    val episodes: List<TmdbEpisodeDto> = emptyList(),
)

data class TmdbEpisodeDto(
    @SerializedName("episode_number") val episodeNumber: Int,
    @SerializedName("season_number") val seasonNumber: Int,
    val name: String? = null,
    val overview: String? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    val runtime: Int? = null,
    @SerializedName("vote_average") val voteAverage: Float = 0f,
)

data class TmdbGenreDto(
    val id: Int,
    val name: String,
)

data class TmdbCreditsDto(
    val cast: List<TmdbCastMemberDto> = emptyList(),
    val crew: List<TmdbCrewMemberDto> = emptyList(),
)

data class TmdbCastMemberDto(
    val name: String,
    val character: String? = null,
    val order: Int = Int.MAX_VALUE,
)

data class TmdbCrewMemberDto(
    val name: String,
    val job: String? = null,
)

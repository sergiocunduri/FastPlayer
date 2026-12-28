package com.sergiocunduri.fastplayer.data.remote.tmdb

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("configuration")
    suspend fun getConfiguration(
        @Query("api_key") apiKey: String? = null,
        @Header("Authorization") bearerAuth: String? = null,
    ): Response<Unit>

    @GET("search/movie")
    suspend fun searchMovie(
        @Query("query") query: String,
        @Query("year") year: Int? = null,
        @Query("language") language: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("api_key") apiKey: String? = null,
        @Header("Authorization") bearerAuth: String? = null,
    ): Response<TmdbSearchMovieResponse>

    @GET("search/tv")
    suspend fun searchTv(
        @Query("query") query: String,
        @Query("first_air_date_year") firstAirDateYear: Int? = null,
        @Query("language") language: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("api_key") apiKey: String? = null,
        @Header("Authorization") bearerAuth: String? = null,
    ): Response<TmdbSearchTvResponse>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Long,
        @Query("language") language: String,
        @Query("append_to_response") appendToResponse: String = "credits",
        @Query("api_key") apiKey: String? = null,
        @Header("Authorization") bearerAuth: String? = null,
    ): Response<TmdbMovieDetailDto>

    @GET("tv/{tv_id}")
    suspend fun getTvDetails(
        @Path("tv_id") tvId: Long,
        @Query("language") language: String,
        @Query("append_to_response") appendToResponse: String = "credits",
        @Query("api_key") apiKey: String? = null,
        @Header("Authorization") bearerAuth: String? = null,
    ): Response<TmdbTvDetailDto>

    @GET("tv/{tv_id}/season/{season_number}")
    suspend fun getTvSeason(
        @Path("tv_id") tvId: Long,
        @Path("season_number") seasonNumber: Int,
        @Query("language") language: String,
        @Query("api_key") apiKey: String? = null,
        @Header("Authorization") bearerAuth: String? = null,
    ): Response<TmdbSeasonDetailDto>
}

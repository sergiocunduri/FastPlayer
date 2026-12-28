package com.sergiocunduri.fastplayer.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tmdb_metadata_cache",
    indices = [
        Index(value = ["media_type", "tmdb_id", "language"]),
        Index(value = ["expires_at"]),
    ]
)
data class TmdbMetadataCacheEntity(
    @PrimaryKey
    @ColumnInfo(name = "cache_key") val cacheKey: String,
    @ColumnInfo(name = "media_type") val mediaType: String,
    @ColumnInfo(name = "tmdb_id") val tmdbId: Long,
    @ColumnInfo(name = "season_number") val seasonNumber: Int? = null,
    val language: String,
    val title: String? = null,
    @ColumnInfo(name = "original_title") val originalTitle: String? = null,
    val overview: String? = null,
    @ColumnInfo(name = "poster_url") val posterUrl: String? = null,
    @ColumnInfo(name = "backdrop_url") val backdropUrl: String? = null,
    @ColumnInfo(name = "vote_average") val voteAverage: Float = 0f,
    @ColumnInfo(name = "release_date") val releaseDate: String? = null,
    val year: String? = null,
    @ColumnInfo(name = "runtime_minutes") val runtimeMinutes: Int = 0,
    val genres: String? = null,
    val cast: String? = null,
    val director: String? = null,
    @ColumnInfo(name = "episodes_json") val episodesJson: String? = null,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "expires_at") val expiresAt: Long,
)

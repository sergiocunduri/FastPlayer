package com.sergiocunduri.fastplayer.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trakt_pending_mutations",
    indices = [
        Index(value = ["created_at_ms"]),
        Index(value = ["media_type", "tmdb_id", "season", "episode", "action"]),
    ]
)
data class TraktPendingMutationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "media_type") val mediaType: String,
    @ColumnInfo(name = "tmdb_id") val tmdbId: Long,
    val season: Int = 0,
    val episode: Int = 0,
    val action: String,
    val progress: Double,
    @ColumnInfo(name = "created_at_ms") val createdAtMs: Long,
    @ColumnInfo(name = "attempt_count") val attemptCount: Int = 0,
    @ColumnInfo(name = "last_error") val lastError: String? = null,
)

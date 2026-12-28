package com.sergiocunduri.fastplayer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sergiocunduri.fastplayer.data.local.entity.TraktPendingMutationEntity

@Dao
interface TraktPendingMutationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TraktPendingMutationEntity): Long

    @Query("SELECT * FROM trakt_pending_mutations ORDER BY created_at_ms ASC LIMIT :limit")
    suspend fun getPending(limit: Int = 50): List<TraktPendingMutationEntity>

    @Query("DELETE FROM trakt_pending_mutations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        """
        DELETE FROM trakt_pending_mutations
        WHERE media_type = :mediaType AND tmdb_id = :tmdbId AND season = :season AND episode = :episode
        """
    )
    suspend fun deleteForMedia(mediaType: String, tmdbId: Long, season: Int, episode: Int)

    @Query("UPDATE trakt_pending_mutations SET attempt_count = attempt_count + 1, last_error = :error WHERE id = :id")
    suspend fun markFailed(id: Long, error: String?)

    @Query("DELETE FROM trakt_pending_mutations WHERE created_at_ms < :cutoffMs")
    suspend fun deleteOlderThan(cutoffMs: Long)

    @Query("DELETE FROM trakt_pending_mutations")
    suspend fun clearAll()
}

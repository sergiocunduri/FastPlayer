package com.sergiocunduri.fastplayer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sergiocunduri.fastplayer.data.local.entity.TmdbMetadataCacheEntity

@Dao
interface TmdbMetadataCacheDao {
    @Query("SELECT * FROM tmdb_metadata_cache WHERE cache_key = :cacheKey LIMIT 1")
    suspend fun getByKey(cacheKey: String): TmdbMetadataCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TmdbMetadataCacheEntity)

    @Query("DELETE FROM tmdb_metadata_cache WHERE expires_at < :nowMs")
    suspend fun purgeExpired(nowMs: Long)

    @Query("DELETE FROM tmdb_metadata_cache")
    suspend fun clearAll()
}

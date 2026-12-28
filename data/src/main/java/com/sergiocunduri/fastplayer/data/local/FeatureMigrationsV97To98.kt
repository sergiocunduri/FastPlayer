package com.sergiocunduri.fastplayer.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object FeatureMigrationsV97To98 {
    val MIGRATION_97_98 = object : Migration(97, 98) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `tmdb_metadata_cache` (
                    `cache_key` TEXT NOT NULL,
                    `media_type` TEXT NOT NULL,
                    `tmdb_id` INTEGER NOT NULL,
                    `season_number` INTEGER,
                    `language` TEXT NOT NULL,
                    `title` TEXT,
                    `original_title` TEXT,
                    `overview` TEXT,
                    `poster_url` TEXT,
                    `backdrop_url` TEXT,
                    `vote_average` REAL NOT NULL,
                    `release_date` TEXT,
                    `year` TEXT,
                    `runtime_minutes` INTEGER NOT NULL,
                    `genres` TEXT,
                    `cast` TEXT,
                    `director` TEXT,
                    `episodes_json` TEXT,
                    `updated_at` INTEGER NOT NULL,
                    `expires_at` INTEGER NOT NULL,
                    PRIMARY KEY(`cache_key`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_tmdb_metadata_cache_media_type_tmdb_id_language` ON `tmdb_metadata_cache` (`media_type`, `tmdb_id`, `language`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_tmdb_metadata_cache_expires_at` ON `tmdb_metadata_cache` (`expires_at`)"
            )
        }
    }
}

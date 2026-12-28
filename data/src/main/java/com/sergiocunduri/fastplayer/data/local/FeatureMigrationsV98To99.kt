package com.sergiocunduri.fastplayer.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object FeatureMigrationsV98To99 {
    val MIGRATION_98_99 = object : Migration(98, 99) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `trakt_pending_mutations` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `media_type` TEXT NOT NULL,
                    `tmdb_id` INTEGER NOT NULL,
                    `season` INTEGER NOT NULL,
                    `episode` INTEGER NOT NULL,
                    `action` TEXT NOT NULL,
                    `progress` REAL NOT NULL,
                    `created_at_ms` INTEGER NOT NULL,
                    `attempt_count` INTEGER NOT NULL,
                    `last_error` TEXT
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_trakt_pending_mutations_created_at_ms` ON `trakt_pending_mutations` (`created_at_ms`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_trakt_pending_mutations_media_type_tmdb_id_season_episode_action` ON `trakt_pending_mutations` (`media_type`, `tmdb_id`, `season`, `episode`, `action`)"
            )
        }
    }
}

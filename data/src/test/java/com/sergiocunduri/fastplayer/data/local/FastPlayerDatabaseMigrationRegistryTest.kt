package com.sergiocunduri.fastplayer.data.local

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class FastPlayerDatabaseMigrationRegistryTest {
    @Test
    fun `production registry covers every adjacent version through current schema`() {
        val migrations = FastPlayerDatabaseMigrationRegistry.all

        assertThat(migrations).hasSize(FastPlayerDatabaseMigrationRegistry.CURRENT_VERSION - 1)
        assertThat(migrations.map { it.startVersion })
            .containsExactlyElementsIn(1 until STREAM_VAULT_DATABASE_VERSION)
            .inOrder()
        assertThat(migrations.map { it.endVersion })
            .containsExactlyElementsIn(2..STREAM_VAULT_DATABASE_VERSION)
            .inOrder()
    }

    @Test
    fun `version groups preserve order`() {
        assertThat(FastPlayerDatabaseMigrationRegistry.v1To24.last().endVersion).isEqualTo(24)
        assertThat(FastPlayerDatabaseMigrationRegistry.v24To49.first().startVersion).isEqualTo(24)
        assertThat(FastPlayerDatabaseMigrationRegistry.v24To49.last().endVersion).isEqualTo(49)
        assertThat(FastPlayerDatabaseMigrationRegistry.v49To75.first().startVersion).isEqualTo(49)
        assertThat(FastPlayerDatabaseMigrationRegistry.v49To75.last().endVersion).isEqualTo(75)
        assertThat(FastPlayerDatabaseMigrationRegistry.v75To76.single().endVersion).isEqualTo(76)
        assertThat(FastPlayerDatabaseMigrationRegistry.v76To77.single().endVersion).isEqualTo(77)
        assertThat(FastPlayerDatabaseMigrationRegistry.v77To78.single().endVersion).isEqualTo(78)
        assertThat(FastPlayerDatabaseMigrationRegistry.v78To79.single().endVersion).isEqualTo(79)
        assertThat(FastPlayerDatabaseMigrationRegistry.v79To80.single().endVersion).isEqualTo(80)
        assertThat(FastPlayerDatabaseMigrationRegistry.v80To81.single().endVersion).isEqualTo(81)
        assertThat(FastPlayerDatabaseMigrationRegistry.v81To82.single().endVersion).isEqualTo(82)
        assertThat(FastPlayerDatabaseMigrationRegistry.v82To83.single().endVersion).isEqualTo(83)
        assertThat(FastPlayerDatabaseMigrationRegistry.v83To84.single().endVersion).isEqualTo(84)
    }
}

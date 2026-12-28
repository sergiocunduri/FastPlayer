package com.sergiocunduri.fastplayer.domain.tmdb

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TmdbTitleNormalizerTest {
    @Test
    fun `strips IPTV tags and extracts parenthesized year`() {
        val result = TmdbTitleNormalizer.normalize("LAT | Inception (2010) [4K] DUAL")
        assertThat(result.title).isEqualTo("Inception")
        assertThat(result.year).isEqualTo(2010)
    }

    @Test
    fun `strips trailing year and quality tokens`() {
        val result = TmdbTitleNormalizer.normalize("Dune.Part.Two.2024.1080p.WEB-DL.HEVC.ESP")
        assertThat(result.title).isEqualTo("Dune Part Two")
        assertThat(result.year).isEqualTo(2024)
    }

    @Test
    fun `strips season markers from series names`() {
        val result = TmdbTitleNormalizer.normalize("ES - Breaking Bad Temporada 1 [HD]")
        assertThat(result.title).isEqualTo("Breaking Bad")
        assertThat(result.year).isNull()
    }
}

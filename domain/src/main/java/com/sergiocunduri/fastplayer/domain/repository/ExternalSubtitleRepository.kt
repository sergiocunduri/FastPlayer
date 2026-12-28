package com.sergiocunduri.fastplayer.domain.repository

import com.sergiocunduri.fastplayer.domain.model.ContentType
import com.sergiocunduri.fastplayer.domain.model.ExternalSubtitle
import com.sergiocunduri.fastplayer.domain.model.ExternalSubtitleLanguage
import com.sergiocunduri.fastplayer.domain.model.Result
import java.io.File

interface ExternalSubtitleRepository {

    suspend fun search(
        contentType: ContentType,
        title: String,
        year: Int?,
        tmdbId: Long?,
        parentTmdbId: Long?,
        seasonNumber: Int?,
        episodeNumber: Int?,
        language: String?
    ): Result<List<ExternalSubtitle>>

    suspend fun languages(): Result<List<ExternalSubtitleLanguage>>

    suspend fun downloadToCache(subtitle: ExternalSubtitle): Result<File>

    suspend fun cachedSubtitleFile(downloadId: String): File? = null

    suspend fun deleteCachedSubtitle(downloadId: String) = Unit
}

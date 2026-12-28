package com.sergiocunduri.fastplayer.domain.usecase

import com.sergiocunduri.fastplayer.domain.model.ExternalSubtitle
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.repository.ExternalSubtitleRepository
import java.io.File
import javax.inject.Inject

class DownloadExternalSubtitle @Inject constructor(
    private val repository: ExternalSubtitleRepository,
) {
    suspend operator fun invoke(subtitle: ExternalSubtitle): Result<File> =
        repository.downloadToCache(subtitle)

    suspend fun cachedSubtitleFile(downloadId: String): File? =
        repository.cachedSubtitleFile(downloadId)

    suspend fun deleteCachedSubtitle(downloadId: String) {
        repository.deleteCachedSubtitle(downloadId)
    }
}

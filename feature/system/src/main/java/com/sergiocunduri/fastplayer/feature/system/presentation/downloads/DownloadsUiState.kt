package com.sergiocunduri.fastplayer.feature.system.presentation.downloads

import com.sergiocunduri.fastplayer.domain.model.DownloadItem
import com.sergiocunduri.fastplayer.domain.model.DownloadStorageConfig
import com.sergiocunduri.fastplayer.domain.model.TorrentCacheStatus

/**
 * UI state for the Downloads screen.
 */
data class DownloadsUiState(
    val downloads: List<DownloadItem> = emptyList(),
    val isLoading: Boolean = true,
    val storageConfig: DownloadStorageConfig = DownloadStorageConfig(),
    val torrentCacheStatus: TorrentCacheStatus? = null,
    val isClearingTorrentCache: Boolean = false,
    val showClearTorrentCacheConfirm: Boolean = false,
    val userMessage: String? = null,
    val deleteConfirmItem: DownloadItem? = null
)

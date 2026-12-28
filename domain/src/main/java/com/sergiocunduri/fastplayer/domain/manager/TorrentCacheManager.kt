package com.sergiocunduri.fastplayer.domain.manager

import com.sergiocunduri.fastplayer.domain.model.TorrentCacheClearResult
import com.sergiocunduri.fastplayer.domain.model.TorrentCacheStatus

interface TorrentCacheManager {
    suspend fun getStatus(): TorrentCacheStatus

    suspend fun clearCache(): TorrentCacheClearResult
}

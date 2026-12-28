package com.sergiocunduri.fastplayer.app.system

import com.sergiocunduri.fastplayer.domain.manager.TorrentCacheManager
import com.sergiocunduri.fastplayer.domain.model.TorrentCacheClearResult
import com.sergiocunduri.fastplayer.domain.model.TorrentCacheStatus
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppTorrentCacheManager @Inject constructor() : TorrentCacheManager {
    override suspend fun getStatus(): TorrentCacheStatus = TorrentCacheStatus(
        cachedBytes = 0L,
        cacheLimitBytes = 0L,
        availableStorageBytes = 0L,
        activeSessionCount = 0
    )

    override suspend fun clearCache(): TorrentCacheClearResult = TorrentCacheClearResult.CLEARED
}

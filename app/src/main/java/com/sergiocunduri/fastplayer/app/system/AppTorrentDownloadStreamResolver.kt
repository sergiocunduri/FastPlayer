package com.sergiocunduri.fastplayer.app.system

import com.sergiocunduri.fastplayer.domain.manager.TorrentDownloadStreamResolver
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppTorrentDownloadStreamResolver @Inject constructor() : TorrentDownloadStreamResolver {
    override suspend fun resolve(magnetUri: String): String =
        throw UnsupportedOperationException("Torrent streaming is disabled")
}

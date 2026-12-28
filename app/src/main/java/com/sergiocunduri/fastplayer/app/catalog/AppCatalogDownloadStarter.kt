package com.sergiocunduri.fastplayer.app.catalog

import com.sergiocunduri.fastplayer.app.service.DownloadHostLauncher
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogDownloadStarter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppCatalogDownloadStarter internal constructor(
    private val start: (String) -> Unit,
) : CatalogDownloadStarter {
    @Inject
    constructor(hostLauncher: DownloadHostLauncher) : this(
        { downloadId -> hostLauncher.startForUserAction(downloadId) }
    )

    override fun startDownload(downloadId: String) {
        start(downloadId)
    }
}

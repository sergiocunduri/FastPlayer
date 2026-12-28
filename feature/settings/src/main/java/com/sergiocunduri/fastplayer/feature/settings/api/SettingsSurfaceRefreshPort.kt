package com.sergiocunduri.fastplayer.feature.settings.api

interface SettingsSurfaceRefreshPort {
    suspend fun refreshWatchNext()
    suspend fun refreshRecommendations()
    suspend fun refreshTvInputCatalog()
    fun enqueueTvInputCatalogRefresh()
}

package com.sergiocunduri.fastplayer.feature.system.api

import android.net.Uri
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.provider.ProviderSource
import kotlinx.serialization.json.JsonObject

interface SystemPluginManagementPort {
    suspend fun discoverPlugins(): List<InstalledFastPlayerPlugin>

    suspend fun providerSources(): List<ProviderSource>

    suspend fun installApkFromUri(uri: Uri): Result<Unit>

    suspend fun installApkFromUrl(url: String): Result<Unit>

    suspend fun setPluginEnabled(
        plugin: InstalledFastPlayerPlugin,
        enabled: Boolean,
        onProgress: (String) -> Unit,
    ): PluginActionResult

    fun openPluginConfiguration(plugin: InstalledFastPlayerPlugin): PluginActionResult

    suspend fun loadPluginConfiguration(
        plugin: InstalledFastPlayerPlugin,
    ): Result<PluginConfigurationSnapshot>

    suspend fun loadPluginConfigurationValues(plugin: InstalledFastPlayerPlugin): Result<JsonObject>

    suspend fun savePluginConfiguration(
        plugin: InstalledFastPlayerPlugin,
        valuesJson: String,
    ): PluginActionResult

    suspend fun runPluginConfigurationAction(
        plugin: InstalledFastPlayerPlugin,
        actionId: String,
    ): PluginActionResult
}

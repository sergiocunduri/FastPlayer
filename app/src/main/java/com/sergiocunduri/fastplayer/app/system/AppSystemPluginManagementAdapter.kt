package com.sergiocunduri.fastplayer.app.system

import android.net.Uri
import com.sergiocunduri.fastplayer.app.plugins.FastPlayerPluginManager
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.provider.ProviderSource
import com.sergiocunduri.fastplayer.domain.provider.ProviderSourceRegistry
import com.sergiocunduri.fastplayer.feature.system.api.InstalledFastPlayerPlugin
import com.sergiocunduri.fastplayer.feature.system.api.PluginActionResult
import com.sergiocunduri.fastplayer.feature.system.api.PluginConfigurationSnapshot
import com.sergiocunduri.fastplayer.feature.system.api.SystemPluginManagementPort
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.JsonObject

@Singleton
class AppSystemPluginManagementAdapter @Inject constructor(
    private val pluginManager: FastPlayerPluginManager,
    private val providerSourceRegistry: ProviderSourceRegistry,
) : SystemPluginManagementPort {
    override suspend fun discoverPlugins(): List<InstalledFastPlayerPlugin> =
        pluginManager.discoverPlugins()

    override suspend fun providerSources(): List<ProviderSource> = providerSourceRegistry.sources()

    override suspend fun installApkFromUri(uri: Uri): Result<Unit> = pluginManager.installApkFromUri(uri)

    override suspend fun installApkFromUrl(url: String): Result<Unit> = pluginManager.installApkFromUrl(url)

    override suspend fun setPluginEnabled(
        plugin: InstalledFastPlayerPlugin,
        enabled: Boolean,
        onProgress: (String) -> Unit,
    ): PluginActionResult = pluginManager.setPluginEnabled(plugin, enabled, onProgress)

    override fun openPluginConfiguration(plugin: InstalledFastPlayerPlugin): PluginActionResult =
        pluginManager.openPluginConfiguration(plugin)

    override suspend fun loadPluginConfiguration(
        plugin: InstalledFastPlayerPlugin,
    ): Result<PluginConfigurationSnapshot> = pluginManager.loadPluginConfiguration(plugin)

    override suspend fun loadPluginConfigurationValues(plugin: InstalledFastPlayerPlugin): Result<JsonObject> =
        pluginManager.loadPluginConfigurationValues(plugin)

    override suspend fun savePluginConfiguration(
        plugin: InstalledFastPlayerPlugin,
        valuesJson: String,
    ): PluginActionResult = pluginManager.savePluginConfiguration(plugin, valuesJson)

    override suspend fun runPluginConfigurationAction(
        plugin: InstalledFastPlayerPlugin,
        actionId: String,
    ): PluginActionResult = pluginManager.runPluginConfigurationAction(plugin, actionId)
}

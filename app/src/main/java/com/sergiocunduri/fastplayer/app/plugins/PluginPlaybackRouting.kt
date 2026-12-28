package com.sergiocunduri.fastplayer.app.plugins

import com.sergiocunduri.fastplayer.feature.system.api.InstalledFastPlayerPlugin
import com.sergiocunduri.fastplayer.feature.system.api.FastPlayerPluginManifest
import java.net.URI
import kotlinx.coroutines.withTimeoutOrNull

internal suspend fun <T> withPluginPlaybackDeadline(
    timeoutMillis: Long,
    block: suspend () -> T
): T? = withTimeoutOrNull(timeoutMillis) { block() }

/**
 * Selects only plugins that explicitly own the URL.  Empty routing metadata is
 * deliberately not a wildcard: old generic handlers must not capture traffic.
 */
internal fun playbackCandidates(
    plugins: List<InstalledFastPlayerPlugin>,
    url: String,
    capability: String
): List<InstalledFastPlayerPlugin> {
    val parsed = runCatching { URI(url) }.getOrNull() ?: return emptyList()
    val scheme = parsed.scheme?.lowercase() ?: return emptyList()
    val host = parsed.host?.lowercase()
    return plugins.asSequence()
        .filter { it.enabled && it.manifest.hasCapability(capability) }
        .filter { plugin -> plugin.manifest.ownsPlaybackUrl(scheme, host) }
        .sortedWith(
            compareByDescending<InstalledFastPlayerPlugin> { it.manifest.playbackPriority }
                .thenBy { it.packageName }
                .thenBy { it.serviceClassName }
                .thenBy { it.manifest.id }
        )
        .toList()
}

private fun FastPlayerPluginManifest.ownsPlaybackUrl(scheme: String, host: String?): Boolean {
    val schemeOwned = playbackUrlSchemes.any { it.equals("*", true) || it.equals(scheme, true) }
    if (!schemeOwned) return false
    // Hostless schemes (for example, a custom URI) can be owned by scheme alone.
    return host == null || playbackUrlHosts.any { it.equals("*", true) || it.equals(host, true) }
}

internal fun isMagnetPlaybackUrl(url: String): Boolean =
    url.trimStart().startsWith("magnet:", ignoreCase = true)

internal fun isSafeTorrentPlaybackOutputUrl(url: String): Boolean = runCatching {
    val uri = URI(url)
    uri.scheme.equals("http", ignoreCase = true) &&
        uri.host.equals("127.0.0.1", ignoreCase = true) &&
        uri.port in 1..65535 &&
        uri.rawUserInfo == null &&
        uri.rawQuery == null &&
        uri.rawPath.matches(Regex("/stream/[A-Za-z0-9]{32}")) &&
        uri.rawFragment == null
}.getOrDefault(false)

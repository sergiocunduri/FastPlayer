package com.sergiocunduri.fastplayer.domain.config

/**
 * Centralized, reversible feature flags for provider restrictions, URL masking,
 * and mandatory GitHub Releases updates.
 *
 * Defaults are applied at build time via `BuildConfig` in `FastPlayerApp.onCreate()`.
 */
object FastPlayerPolicy {
    @Volatile
    var enableOnlyXtream: Boolean = true

    @Volatile
    var lockProviderUrl: Boolean = true

    @Volatile
    var maskProviderUrl: Boolean = true

    @Volatile
    var forceUpdateEnabled: Boolean = true

    @Volatile
    var lockedProviderUrl: String = ""

    fun resolveEffectiveServerUrl(userInput: String): String =
        if (lockProviderUrl && lockedProviderUrl.isNotBlank()) lockedProviderUrl else userInput

    fun maskUrl(url: String): String {
        val trimmed = url.trim()
        if (!maskProviderUrl || trimmed.isEmpty()) return url
        val atIdx = trimmed.indexOf('@')
        if (atIdx > 0) {
            return trimmed.substring(0, atIdx + 1) + "***"
        }
        val schemeEnd = trimmed.indexOf("://")
        return if (schemeEnd >= 0) {
            trimmed.substring(0, schemeEnd + 3) + "***"
        } else {
            "***"
        }
    }

    fun maskProviderNameIfUrl(name: String, serverUrl: String): String {
        if (!maskProviderUrl || name.isBlank()) return name
        val host = extractHost(serverUrl)
        var masked = name
        val cleanUrl = serverUrl.trim().trimEnd('/')
        if (cleanUrl.isNotEmpty() && masked.contains(cleanUrl, ignoreCase = true)) {
            masked = masked.replace(cleanUrl, "***", ignoreCase = true)
        }
        if (!host.isNullOrBlank() && masked.contains(host, ignoreCase = true)) {
            val hostWithPort = Regex(Regex.escape(host) + "(:\\d+)?", RegexOption.IGNORE_CASE)
            masked = hostWithPort.replace(masked, "***")
        }
        return masked
    }

    fun sanitizeLogText(message: String): String {
        if (!maskProviderUrl) return message
        var sanitized = message
        val locked = lockedProviderUrl.trim().trimEnd('/')
        if (locked.isNotEmpty()) {
            sanitized = sanitized.replace(locked, "***", ignoreCase = true)
            extractHost(locked)?.let { host ->
                sanitized = sanitized.replace(host, "***", ignoreCase = true)
            }
        }
        return sanitized
    }

    private fun extractHost(url: String): String? = runCatching {
        java.net.URI(url.trim()).host?.takeIf { it.isNotBlank() }
    }.getOrNull()
}

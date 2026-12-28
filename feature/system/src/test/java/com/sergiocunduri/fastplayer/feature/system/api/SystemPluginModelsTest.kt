package com.sergiocunduri.fastplayer.feature.system.api

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SystemPluginModelsTest {
    @Test
    fun pluginOwnerKeyIsBundleSafeAndUnambiguous() {
        val left = FastPlayerPluginOwner("ab", "c", "d").toBundleSafeKey()
        val right = FastPlayerPluginOwner("a", "bc", "d").toBundleSafeKey()

        assertThat(left).isNotEqualTo(right)
        assertThat(left).isEqualTo("2:ab1:c1:d")
    }

    @Test
    fun manifestConfigurationCapabilitiesPreserveCurrentRules() {
        val activityManifest = FastPlayerPluginManifest(
            id = "activity",
            name = "Activity",
            capabilities = listOf(FastPlayerPluginContract.CAPABILITY_CONFIGURATION_ACTIVITY),
            configurationActivityAction = "com.example.CONFIGURE",
            configurationMode = FastPlayerPluginContract.CONFIGURATION_MODE_ACTIVITY,
        )
        val hostManifest = FastPlayerPluginManifest(
            id = "host",
            name = "Host",
            capabilities = listOf(FastPlayerPluginContract.CAPABILITY_CONFIGURATION_SCHEMA),
        )

        assertThat(activityManifest.supportsConfigurationActivity).isTrue()
        assertThat(activityManifest.supportsHostRenderedConfiguration).isFalse()
        assertThat(activityManifest.canConfigure).isTrue()
        assertThat(hostManifest.supportsConfigurationActivity).isFalse()
        assertThat(hostManifest.supportsHostRenderedConfiguration).isTrue()
        assertThat(hostManifest.canConfigure).isTrue()
    }
}

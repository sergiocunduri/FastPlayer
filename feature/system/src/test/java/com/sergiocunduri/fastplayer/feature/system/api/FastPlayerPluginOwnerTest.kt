package com.sergiocunduri.fastplayer.feature.system.api

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class FastPlayerPluginOwnerTest {

    @Test
    fun `plugin owner remains distinct when packages reuse a manifest ID`() {
        val first = FastPlayerPluginOwner("com.example.first", "FirstService", "shared-id")
        val second = FastPlayerPluginOwner("com.example.second", "SecondService", "shared-id")

        assertThat(first).isNotEqualTo(second)
    }

    @Test
    fun `plugin owner remains distinct for two services in one package`() {
        val first = FastPlayerPluginOwner("com.example.plugin", "FirstService", "shared-id")
        val second = FastPlayerPluginOwner("com.example.plugin", "SecondService", "shared-id")

        assertThat(first).isNotEqualTo(second)
    }

    @Test
    fun `plugin owner lazy list key is a bundle safe string`() {
        val owner = FastPlayerPluginOwner(
            "com.sergiocunduri.fastplayer.plugin.adaptivebridge",
            "com.sergiocunduri.fastplayer.plugin.adaptivebridge.FastPlayerAdaptiveBridgePluginService",
            "com.sergiocunduri.fastplayer.plugins.adaptivebridge"
        )

        val key: String = owner.toBundleSafeKey()

        assertThat(key).isNotEmpty()
        assertThat(key).isNotEqualTo(owner.copy(manifestId = "com.sergiocunduri.fastplayer.plugins.other").toBundleSafeKey())
    }

}

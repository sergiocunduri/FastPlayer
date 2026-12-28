package com.sergiocunduri.fastplayer.data.provider

import com.google.common.truth.Truth.assertThat
import com.sergiocunduri.fastplayer.domain.model.LiveStreamFormatMode
import com.sergiocunduri.fastplayer.domain.model.Provider
import com.sergiocunduri.fastplayer.domain.model.ProviderAccountRuntime
import com.sergiocunduri.fastplayer.domain.model.ProviderType
import com.sergiocunduri.fastplayer.domain.model.XtreamConfig
import org.junit.Test

class LegacyProviderLiveFormatPreferenceTest {

    @Test
    fun `Xtream live format preference survives legacy repository projection`() {
        val configuration = XtreamConfig(
            serverUrl = "https://example.test",
            username = "user",
            password = "secret",
            preferredLiveStreamFormat = LiveStreamFormatMode.MPEG_TS
        )
        val provider = configuration.toLegacyProvider(
            identity = com.sergiocunduri.fastplayer.domain.model.Provider(
                id = 12L,
                name = "Test provider",
                type = ProviderType.XTREAM_CODES
            ),
            runtime = ProviderAccountRuntime()
        )

        assertThat(provider.toTypedConfiguration())
            .isEqualTo(configuration)
    }
}

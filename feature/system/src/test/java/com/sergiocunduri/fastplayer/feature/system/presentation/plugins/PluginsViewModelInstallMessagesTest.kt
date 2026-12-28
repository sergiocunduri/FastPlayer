package com.sergiocunduri.fastplayer.feature.system.presentation.plugins

import com.google.common.truth.Truth.assertThat
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.feature.system.R
import com.sergiocunduri.fastplayer.feature.system.api.InstalledFastPlayerPlugin
import com.sergiocunduri.fastplayer.feature.system.api.PluginActionResult
import com.sergiocunduri.fastplayer.feature.system.api.FastPlayerPluginContract
import com.sergiocunduri.fastplayer.feature.system.api.FastPlayerPluginManifest
import com.sergiocunduri.fastplayer.feature.system.api.SystemPluginManagementPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.wheneverBlocking

@OptIn(ExperimentalCoroutinesApi::class)
class PluginsViewModelInstallMessagesTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun port(): SystemPluginManagementPort {
        val port = mock<SystemPluginManagementPort>()
        wheneverBlocking { port.discoverPlugins() }.thenReturn(emptyList())
        wheneverBlocking { port.providerSources() }.thenReturn(emptyList())
        return port
    }

    @Test
    fun `blank url never reaches the installer`() = runTest {
        val port = port()
        val viewModel = PluginsViewModel(port, fakeSystemContext())
        advanceUntilIdle()

        viewModel.updateInstallUrl("   ")
        viewModel.installFromUrl()
        advanceUntilIdle()

        verifyBlocking(port, never()) { installApkFromUrl(any()) }
        assertThat(viewModel.uiState.value.isInstalling).isFalse()
    }

    @Test
    fun `successful url install trims the url and reports installer opened`() = runTest {
        val port = port()
        wheneverBlocking { port.installApkFromUrl("https://example.com/p.apk") }.thenReturn(Result.Success(Unit))
        val viewModel = PluginsViewModel(port, fakeSystemContext())
        advanceUntilIdle()

        viewModel.updateInstallUrl("  https://example.com/p.apk  ")
        viewModel.installFromUrl()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.userMessage)
            .isEqualTo(fakeSystemString(R.string.plugins_installer_opened))
        assertThat(viewModel.uiState.value.isInstalling).isFalse()
    }

    @Test
    fun `failed url install shows the error message and clears installing`() = runTest {
        val port = port()
        wheneverBlocking { port.installApkFromUrl(any()) }.thenReturn(Result.Error("HTTP 404"))
        val viewModel = PluginsViewModel(port, fakeSystemContext())
        advanceUntilIdle()

        viewModel.updateInstallUrl("https://example.com/missing.apk")
        viewModel.installFromUrl()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.userMessage).isEqualTo("HTTP 404")
        assertThat(viewModel.uiState.value.isInstalling).isFalse()
    }

    @Test
    fun `loading result maps to the operation running message`() = runTest {
        val port = port()
        wheneverBlocking { port.installApkFromUrl(any()) }.thenReturn(Result.Loading)
        val viewModel = PluginsViewModel(port, fakeSystemContext())
        advanceUntilIdle()

        viewModel.updateInstallUrl("https://example.com/p.apk")
        viewModel.installFromUrl()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.userMessage)
            .isEqualTo(fakeSystemString(R.string.plugins_operation_running))
    }

    @Test
    fun `enabling a plugin clears progress and owner and publishes the result message`() = runTest {
        val plugin = InstalledFastPlayerPlugin(
            packageName = "com.example.plugin",
            serviceClassName = "com.example.PluginService",
            appLabel = "Example plugin",
            manifest = FastPlayerPluginManifest(
                id = "example",
                name = "Example plugin",
                capabilities = listOf(FastPlayerPluginContract.CAPABILITY_CONFIGURATION_SCHEMA)
            ),
            enabled = false
        )
        val port = port()
        wheneverBlocking { port.setPluginEnabled(eq(plugin), eq(true), any()) }
            .thenReturn(PluginActionResult(true, "done"))
        val viewModel = PluginsViewModel(port, fakeSystemContext())
        advanceUntilIdle()

        viewModel.setPluginEnabled(plugin, true)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.syncProgress).isNull()
        assertThat(viewModel.uiState.value.activePluginOwner).isNull()
        assertThat(viewModel.uiState.value.userMessage).isEqualTo("done")
    }
}

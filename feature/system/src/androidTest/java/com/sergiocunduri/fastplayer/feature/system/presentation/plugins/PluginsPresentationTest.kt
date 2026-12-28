package com.sergiocunduri.fastplayer.feature.system.presentation.plugins

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.sergiocunduri.fastplayer.core.ui.theme.FastPlayerTheme
import com.sergiocunduri.fastplayer.feature.system.api.InstalledFastPlayerPlugin
import com.sergiocunduri.fastplayer.feature.system.api.PluginConfigurationAction
import com.sergiocunduri.fastplayer.feature.system.api.PluginConfigurationField
import com.sergiocunduri.fastplayer.feature.system.api.PluginConfigurationSchema
import com.sergiocunduri.fastplayer.feature.system.api.PluginConfigurationSection
import com.sergiocunduri.fastplayer.feature.system.api.FastPlayerPluginContract
import com.sergiocunduri.fastplayer.feature.system.api.FastPlayerPluginManifest
import com.sergiocunduri.fastplayer.feature.system.api.SystemScaffoldContent
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PluginsPresentationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyStateRetainsInstallAndRefreshActions() {
        var installUrlClicks = 0
        var installFileClicks = 0
        var refreshClicks = 0

        composeRule.setContent {
            FastPlayerTheme {
                PluginsContent(
                    uiState = PluginsUiState(isLoading = false),
                    scaffold = testScaffold,
                    showInstallUrlDialog = false,
                    onShowInstallUrlDialog = { installUrlClicks++ },
                    onDismissInstallUrlDialog = {},
                    onInstallFromFile = { installFileClicks++ },
                    actions = noOpActions(onRefreshPlugins = { refreshClicks++ }),
                )
            }
        }

        composeRule.onNodeWithText("No plugins installed")
            .assertIsDisplayed()
        composeRule.onNode(hasText("Install plugin from URL") and hasClickAction())
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNode(hasText("Install plugin APK") and hasClickAction())
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNode(hasText("Check installed plugins") and hasClickAction())
            .performSemanticsAction(SemanticsActions.OnClick)

        assertThat(installUrlClicks).isEqualTo(1)
        assertThat(installFileClicks).isEqualTo(1)
        assertThat(refreshClicks).isEqualTo(1)
    }

    @Test
    fun discoveredPluginRetainsConfigureAndEnableCallbacks() {
        var configured = false
        var enabled: Boolean? = null
        val plugin = pluginFixture()

        composeRule.setContent {
            FastPlayerTheme {
                PluginsContent(
                    uiState = PluginsUiState(isLoading = false, plugins = listOf(plugin)),
                    scaffold = testScaffold,
                    showInstallUrlDialog = false,
                    onShowInstallUrlDialog = {},
                    onDismissInstallUrlDialog = {},
                    onInstallFromFile = {},
                    actions = noOpActions(
                        onSetPluginEnabled = { _, value -> enabled = value },
                        onOpenPluginConfiguration = { configured = true },
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Example plugin").assertIsDisplayed()
        composeRule.onNode(isToggleable()).assertIsOff()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNode(hasText("Configure") and hasClickAction())
            .performSemanticsAction(SemanticsActions.OnClick)

        assertThat(configured).isTrue()
        assertThat(enabled).isTrue()
    }

    @Test
    fun hostConfigurationRetainsRequiredFieldIndicationAndSaveAction() {
        var saves = 0
        val plugin = pluginFixture()
        val configuration = ActivePluginConfiguration(
            plugin = plugin,
            schema = PluginConfigurationSchema(
                title = "Plugin settings",
                sections = listOf(
                    PluginConfigurationSection(
                        id = "connection",
                        title = "Connection",
                        fields = listOf(
                            PluginConfigurationField(
                                key = "server",
                                label = "Server",
                                type = PluginConfigurationField.TYPE_URL,
                                required = true,
                            ),
                            PluginConfigurationField(
                                key = "enabled",
                                label = "Enabled",
                                type = PluginConfigurationField.TYPE_BOOLEAN,
                            ),
                        ),
                    )
                ),
                actions = listOf(PluginConfigurationAction("reload", "Reload")),
            ),
            values = buildJsonObject {
                put("server", "")
                put("enabled", false)
            },
            draftValues = mapOf("server" to "", "enabled" to "true"),
            validationErrors = mapOf("server" to "Server is required"),
        )

        composeRule.setContent {
            FastPlayerTheme {
                PluginsContent(
                    uiState = PluginsUiState(configuration = configuration),
                    scaffold = testScaffold,
                    showInstallUrlDialog = false,
                    onShowInstallUrlDialog = {},
                    onDismissInstallUrlDialog = {},
                    onInstallFromFile = {},
                    actions = noOpActions(onSavePluginConfiguration = { saves++ }),
                )
            }
        }

        composeRule.onNodeWithText("Plugin settings").assertIsDisplayed()
        composeRule.onNodeWithText("Some plugin settings need attention before saving.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Server is required").assertIsDisplayed()
        composeRule.onNodeWithText("Enabled").assertIsDisplayed()
        composeRule.onNode(hasText("Save") and hasClickAction())
            .performSemanticsAction(SemanticsActions.OnClick)

        assertThat(saves).isEqualTo(1)
    }

    private val testScaffold: SystemScaffoldContent = { _, _, _, _, _, content ->
        Column(modifier = androidx.compose.ui.Modifier.fillMaxSize()) { content() }
    }

    private fun noOpActions(
        onRefreshPlugins: () -> Unit = {},
        onSetPluginEnabled: (InstalledFastPlayerPlugin, Boolean) -> Unit = { _, _ -> },
        onOpenPluginConfiguration: (InstalledFastPlayerPlugin) -> Unit = {},
        onSavePluginConfiguration: () -> Unit = {},
    ) = PluginsActions(
        onUpdateInstallUrl = {},
        onInstallFromLocalUri = {},
        onInstallFromUrl = {},
        onRefreshPlugins = onRefreshPlugins,
        onSetPluginEnabled = onSetPluginEnabled,
        onOpenPluginConfiguration = onOpenPluginConfiguration,
        onClosePluginConfiguration = {},
        onRefreshPluginConfiguration = {},
        onSavePluginConfiguration = onSavePluginConfiguration,
        onUpdateConfigurationValue = { _, _ -> },
        onRunConfigurationAction = {},
        onClearMessage = {},
    )

    private fun pluginFixture() = InstalledFastPlayerPlugin(
        packageName = "com.example.plugin",
        serviceClassName = "com.example.PluginService",
        appLabel = "Example plugin",
        manifest = FastPlayerPluginManifest(
            id = "example",
            name = "Example plugin",
            capabilities = listOf(FastPlayerPluginContract.CAPABILITY_CONFIGURATION_SCHEMA),
            configurationMode = FastPlayerPluginContract.CONFIGURATION_MODE_HOST_SCHEMA,
        ),
        enabled = false,
    )
}

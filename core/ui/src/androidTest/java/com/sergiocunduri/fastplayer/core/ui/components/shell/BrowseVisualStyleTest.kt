package com.sergiocunduri.fastplayer.core.ui.components.shell

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.tv.material3.MaterialTheme
import com.google.common.truth.Truth.assertThat
import com.sergiocunduri.fastplayer.core.ui.design.AppColors
import com.sergiocunduri.fastplayer.core.ui.design.AppPalette
import com.sergiocunduri.fastplayer.core.ui.design.AppShapes
import com.sergiocunduri.fastplayer.core.ui.design.BrowseColors
import com.sergiocunduri.fastplayer.core.ui.design.BrowseVisualStyle
import com.sergiocunduri.fastplayer.core.ui.design.LocalAppShapes
import com.sergiocunduri.fastplayer.core.ui.design.LocalBrowseVisuals
import com.sergiocunduri.fastplayer.core.ui.theme.FastPlayerTheme
import org.junit.Rule
import org.junit.Test

class BrowseVisualStyleTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun leavingBrowseRestoresProtectedThemeWithoutRecreatingContent() {
        val enabled = mutableStateOf(true)
        var remembered: Any? = null
        var observed: Any? = null
        var modern = false
        var shapes = AppShapes()
        var surface = AppPalette.classicBlue().surface
        composeRule.setContent {
            FastPlayerTheme {
                BrowseVisualStyle(enabled = enabled.value) {
                    observed = remember { Any() }
                    modern = LocalBrowseVisuals.current
                    shapes = LocalAppShapes.current
                    surface = MaterialTheme.colorScheme.surface
                }
            }
        }
        composeRule.runOnIdle {
            remembered = observed
            assertThat(modern).isTrue()
            assertThat(surface).isEqualTo(BrowseColors.Surface)
            enabled.value = false
        }
        composeRule.runOnIdle {
            assertThat(observed).isSameInstanceAs(remembered)
            assertThat(modern).isFalse()
            assertThat(shapes).isEqualTo(AppShapes())
            assertThat(surface).isEqualTo(AppColors.Surface)
            assertThat(AppColors.current).isEqualTo(AppPalette.classicBlue())
        }
    }
}

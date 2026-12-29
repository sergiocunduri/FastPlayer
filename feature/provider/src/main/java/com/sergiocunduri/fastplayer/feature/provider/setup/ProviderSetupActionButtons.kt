package com.sergiocunduri.fastplayer.feature.provider.setup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.sergiocunduri.fastplayer.core.ui.interaction.TvClickableSurface
import com.sergiocunduri.fastplayer.core.ui.design.browse.FocusBorder
import com.sergiocunduri.fastplayer.core.ui.design.browse.OnBackground
import com.sergiocunduri.fastplayer.core.ui.design.browse.Primary
import com.sergiocunduri.fastplayer.core.ui.design.browse.PrimaryLight
import com.sergiocunduri.fastplayer.core.ui.design.browse.SurfaceHighlight

@Composable
internal fun ActionButton(
    text: String,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    ProviderActionButton(
        text = text,
        height = 52.dp,
        isLoading = isLoading,
        enabled = enabled,
        onClick = onClick
    )
}

@Composable
internal fun SmallActionButton(
    text: String,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    ProviderActionButton(
        text = text,
        height = 40.dp,
        isLoading = isLoading,
        onClick = onClick
    )
}

@Composable
private fun ProviderActionButton(
    text: String,
    height: androidx.compose.ui.unit.Dp,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val effectiveEnabled = enabled && !isLoading
    TvClickableSurface(
        onClick = onClick,
        enabled = effectiveEnabled,
        modifier = androidx.compose.ui.Modifier
            .fillMaxWidth()
            .height(height),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(10.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (effectiveEnabled) Primary else SurfaceHighlight,
            focusedContainerColor = if (effectiveEnabled) Primary else SurfaceHighlight
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow.None),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, if (effectiveEnabled) PrimaryLight else SurfaceHighlight)),
            focusedBorder = Border(BorderStroke(2.dp, FocusBorder))
        )
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = OnBackground.copy(alpha = 0.6f)
                )
            } else {
                Text(text = text, style = MaterialTheme.typography.bodySmall, color = com.sergiocunduri.fastplayer.core.ui.design.BrowseColors.OnPrimary)
            }
        }
    }
}

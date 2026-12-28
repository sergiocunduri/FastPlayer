package com.sergiocunduri.fastplayer.feature.playback.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sergiocunduri.fastplayer.player.PlayerEngine
import com.sergiocunduri.fastplayer.player.PlayerRenderSurfaceType
import com.sergiocunduri.fastplayer.player.PlayerSurfaceResizeMode
import com.sergiocunduri.fastplayer.player.ui.PlayerRenderView

/** Keeps the platform-backed video surface at the front of the player composition. */
@Composable
internal fun PlayerVideoSurface(
    playerEngine: PlayerEngine,
    resizeMode: PlayerSurfaceResizeMode,
    surfaceType: PlayerRenderSurfaceType,
    modifier: Modifier = Modifier
) {
    PlayerRenderView(
        playerEngine = playerEngine,
        resizeMode = resizeMode,
        surfaceType = surfaceType,
        modifier = modifier
    )
}

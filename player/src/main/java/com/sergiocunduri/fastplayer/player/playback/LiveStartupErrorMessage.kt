package com.sergiocunduri.fastplayer.player.playback

import android.content.Context
import com.sergiocunduri.fastplayer.player.R
import com.sergiocunduri.fastplayer.player.getLocalizedPlayerString

internal fun liveStartupTimeoutMessage(context: Context): String =
    context.getLocalizedPlayerString(R.string.player_error_live_startup_timeout)

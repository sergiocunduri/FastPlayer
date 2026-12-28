package com.sergiocunduri.fastplayer.feature.settings.presentation

import android.content.Context
import com.sergiocunduri.fastplayer.feature.settings.R

fun formatTimeoutSecondsLabel(seconds: Int, context: Context): String {
    return context.resources.getQuantityString(
        R.plurals.settings_timeout_seconds,
        seconds,
        seconds
    )
}

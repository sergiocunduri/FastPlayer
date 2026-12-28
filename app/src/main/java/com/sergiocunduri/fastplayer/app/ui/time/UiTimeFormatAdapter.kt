package com.sergiocunduri.fastplayer.app.ui.time

import com.sergiocunduri.fastplayer.core.ui.time.UiTimeFormat
import com.sergiocunduri.fastplayer.domain.model.AppTimeFormat

fun AppTimeFormat.toUiTimeFormat(): UiTimeFormat = when (this) {
    AppTimeFormat.SYSTEM -> UiTimeFormat.SYSTEM
    AppTimeFormat.TWELVE_HOUR -> UiTimeFormat.TWELVE_HOUR
    AppTimeFormat.TWENTY_FOUR_HOUR -> UiTimeFormat.TWENTY_FOUR_HOUR
}

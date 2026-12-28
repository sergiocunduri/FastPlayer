package com.sergiocunduri.fastplayer.feature.live.presentation.model

import com.sergiocunduri.fastplayer.domain.model.Channel

fun Channel.guideLookupKey(): String? {
    return streamId.takeIf { it > 0L }?.toString()
        ?: epgChannelId?.trim()?.takeIf { it.isNotEmpty() }
}

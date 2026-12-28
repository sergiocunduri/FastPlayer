package com.sergiocunduri.fastplayer.feature.live.presentation.epg

import com.sergiocunduri.fastplayer.domain.model.Channel

fun matchesLiveGuideMetadataSearch(channel: Channel, searchQuery: String): Boolean =
    channel.name.contains(searchQuery, ignoreCase = true) ||
        channel.categoryName?.contains(searchQuery, ignoreCase = true) == true

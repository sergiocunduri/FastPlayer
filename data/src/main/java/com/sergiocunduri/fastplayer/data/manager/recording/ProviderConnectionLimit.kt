package com.sergiocunduri.fastplayer.data.manager.recording

import com.sergiocunduri.fastplayer.data.local.entity.ProviderEntity
import com.sergiocunduri.fastplayer.domain.model.ProviderType

/**
 * Whether this provider type ever tells us its simultaneous-connection limit. M3U playlists do not:
 * their stored `maxConnections` is just the default of 1, so it must not be enforced against live
 * playback (Xtream and Stalker accounts report the real value).
 */
internal fun ProviderEntity.reportsConnectionLimit(): Boolean = type != ProviderType.M3U

package com.sergiocunduri.fastplayer.player

data class PlayerTrack(
    val id: String,
    val name: String,
    val language: String?,
    val type: TrackType,
    val isSelected: Boolean,
    val subtitleSource: SubtitleTrackSource = SubtitleTrackSource.PROVIDER,
    val videoHeight: Int? = null,
    val videoBitrateBps: Long? = null,
)

enum class SubtitleTrackSource { PROVIDER, ONLINE, DEVICE, STREMIO }

internal const val ONLINE_SUBTITLE_TRACK_ID = "fastplayer-online-subtitle"
internal const val DEVICE_SUBTITLE_TRACK_ID = "fastplayer-device-subtitle"
internal const val STREMIO_SUBTITLE_TRACK_ID = "fastplayer-stremio-subtitle"

enum class TrackType {
    AUDIO,
    TEXT, // Subtitles
    VIDEO
}

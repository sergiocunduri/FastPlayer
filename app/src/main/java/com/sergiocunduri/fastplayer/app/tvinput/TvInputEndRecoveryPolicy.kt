package com.sergiocunduri.fastplayer.app.tvinput

import com.sergiocunduri.fastplayer.domain.model.StreamInfo
import com.sergiocunduri.fastplayer.domain.model.StreamType
import com.sergiocunduri.fastplayer.player.playback.ResolvedStreamType
import com.sergiocunduri.fastplayer.player.playback.canRecoverLiveMpegTsEnd

/** TV input owns its source directly. Keep unknown/progressive/finite sources out of live EOF recovery. */
internal fun canRecoverTvInputEnd(
    info: StreamInfo?,
    type: StreamType,
    firstVideoFrame: Boolean,
    playWhenReady: Boolean,
    retryPending: Boolean
): Boolean = canRecoverLiveMpegTsEnd(
    streamInfo = info,
    streamType = if (type == StreamType.MPEG_TS) ResolvedStreamType.MPEG_TS_LIVE else ResolvedStreamType.UNKNOWN,
    playbackStarted = firstVideoFrame,
    playWhenReady = playWhenReady,
    hasIndependentSourceOwner = false,
    retryPending = retryPending
)

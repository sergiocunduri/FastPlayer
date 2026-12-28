package com.sergiocunduri.fastplayer.player.playback

import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector

@UnstableApi
internal class PlaybackVideoCodecCompatibility(
    private val delegate: MediaCodecSelector,
    private val emulatorWorkaroundEligible: Boolean
) : MediaCodecSelector {
    override fun getDecoderInfos(
        mimeType: String,
        requiresSecureDecoder: Boolean,
        requiresTunnelingDecoder: Boolean
    ): MutableList<MediaCodecInfo> {
        val primary = delegate.getDecoderInfos(
            mimeType, requiresSecureDecoder, requiresTunnelingDecoder
        ).map { info ->
            // Goldfish advertises seamless AVC adaptation but can retain the old output crop.
            // Keep Media3's renderer and let its nonseamless adaptation recreate the codec.
            if (emulatorWorkaroundEligible && mimeType == "video/avc" &&
                info.mimeType == "video/avc" && info.name == "c2.goldfish.h264.decoder" &&
                info.adaptive
            ) {
                MediaCodecInfo.newInstance(
                    info.name, info.mimeType, info.codecMimeType, info.capabilities,
                    info.hardwareAccelerated, info.softwareOnly, info.vendor,
                    /* forceDisableAdaptive = */ true,
                    /* forceSecure = */ info.secure
                )
            } else {
                info
            }
        }.toMutableList()

        // Dolby Vision streams with an HEVC base layer can black-screen if the TV lacks a DV
        // decoder or DV initialization fails; append HEVC decoders as fallback candidates.
        if (mimeType == MimeTypes.VIDEO_DOLBY_VISION) {
            val hevcFallbacks = delegate.getDecoderInfos(
                MimeTypes.VIDEO_H265,
                requiresSecureDecoder,
                requiresTunnelingDecoder
            )
            val existingNames = primary.mapTo(HashSet()) { it.name }
            hevcFallbacks.forEach { hevc ->
                if (hevc.name !in existingNames) {
                    primary.add(hevc)
                }
            }
        }
        return primary
    }
}

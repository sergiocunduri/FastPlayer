package com.sergiocunduri.fastplayer.data.util

import com.sergiocunduri.fastplayer.data.preferences.PreferencesRepository
import com.sergiocunduri.fastplayer.domain.model.VodDuplicateHandlingMode
import com.sergiocunduri.fastplayer.domain.model.VodVariantObservation
import com.sergiocunduri.fastplayer.domain.model.VodVariantPreferenceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class VodPresentationSettings(
    val duplicateHandlingMode: VodDuplicateHandlingMode,
    val preferenceMode: VodVariantPreferenceMode,
    val preferredVariants: Map<String, Long> = emptyMap(),
    val observations: Map<Long, VodVariantObservation> = emptyMap(),
    val preferredAudioLanguage: String? = null
)

internal fun PreferencesRepository.observeVodPresentationSettings(): Flow<VodPresentationSettings> =
    combine(
        vodDuplicateHandlingMode,
        vodVariantPreferenceMode,
        vodVariantSelections,
        vodVariantObservations,
        preferredAudioLanguage
    ) { duplicateMode, preferenceMode, selections, observations, language ->
        VodPresentationSettings(duplicateMode, preferenceMode, selections, observations, language)
    }

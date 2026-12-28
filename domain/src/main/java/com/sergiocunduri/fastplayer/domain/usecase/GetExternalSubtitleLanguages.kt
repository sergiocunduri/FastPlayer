package com.sergiocunduri.fastplayer.domain.usecase

import com.sergiocunduri.fastplayer.domain.model.ExternalSubtitleLanguage
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.repository.ExternalSubtitleRepository
import javax.inject.Inject

class GetExternalSubtitleLanguages @Inject constructor(
    private val repository: ExternalSubtitleRepository,
) {
    suspend operator fun invoke(): Result<List<ExternalSubtitleLanguage>> = repository.languages()
}

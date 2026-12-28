package com.sergiocunduri.fastplayer.domain.repository

import com.sergiocunduri.fastplayer.domain.model.ExternalRatings
import com.sergiocunduri.fastplayer.domain.model.ExternalRatingsLookup
import com.sergiocunduri.fastplayer.domain.model.Result

interface ExternalRatingsRepository {
    suspend fun getRatings(lookup: ExternalRatingsLookup): Result<ExternalRatings>
}
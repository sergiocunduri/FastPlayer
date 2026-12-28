package com.sergiocunduri.fastplayer.data.repository

import com.sergiocunduri.fastplayer.domain.model.ExternalRatings
import com.sergiocunduri.fastplayer.domain.model.ExternalRatingsLookup
import com.sergiocunduri.fastplayer.domain.model.Result
import com.sergiocunduri.fastplayer.domain.repository.ExternalRatingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExternalRatingsRepositoryImpl @Inject constructor() : ExternalRatingsRepository {

    override suspend fun getRatings(lookup: ExternalRatingsLookup): Result<ExternalRatings> {
        return Result.success(ExternalRatings.unavailable())
    }
}
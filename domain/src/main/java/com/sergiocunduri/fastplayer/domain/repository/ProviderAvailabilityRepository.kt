package com.sergiocunduri.fastplayer.domain.repository

import com.sergiocunduri.fastplayer.domain.model.ProviderAvailabilityResult

interface ProviderAvailabilityRepository {
    suspend fun check(providerId: Long): ProviderAvailabilityResult
}

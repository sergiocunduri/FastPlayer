package com.sergiocunduri.fastplayer.data.di

import com.sergiocunduri.fastplayer.data.settings.SettingsOperationsImpl
import com.sergiocunduri.fastplayer.data.repository.ProviderAvailabilityRepositoryImpl
import com.sergiocunduri.fastplayer.domain.repository.ProviderAvailabilityRepository
import com.sergiocunduri.fastplayer.domain.settings.SettingsOperations
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsDataModule {
    @Binds
    abstract fun bindSettingsOperations(impl: SettingsOperationsImpl): SettingsOperations

    @Binds
    abstract fun bindProviderAvailabilityRepository(
        impl: ProviderAvailabilityRepositoryImpl
    ): ProviderAvailabilityRepository
}

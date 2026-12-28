package com.sergiocunduri.fastplayer.app.di

import com.sergiocunduri.fastplayer.app.BuildConfig
import com.sergiocunduri.fastplayer.data.remote.http.buildAppUserAgent
import com.sergiocunduri.fastplayer.data.sports.provider.SportsProviderHttpClient
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsProviderFactory
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsProviderRegistry
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsProviderReleasePolicy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SportsProviderNetworkModule {
    @Provides
    @Singleton
    fun registry(factories: Set<@JvmSuppressWildcards SportsProviderFactory>): SportsProviderRegistry =
        SportsProviderRegistry(
            factories,
            SportsProviderReleasePolicy(
                development = BuildConfig.BUILD_TYPE == "debug",
                attributionSupportedTypes = setOf("thesportsdb", "football-data", "openligadb"),
            ),
        )

    @Provides
    @Singleton
    fun httpClient(): SportsProviderHttpClient =
        SportsProviderHttpClient(buildAppUserAgent(BuildConfig.VERSION_NAME))
}

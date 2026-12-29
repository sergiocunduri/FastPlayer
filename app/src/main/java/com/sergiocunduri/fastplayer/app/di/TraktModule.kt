package com.sergiocunduri.fastplayer.app.di

import android.content.Context
import com.sergiocunduri.fastplayer.app.BuildConfig
import com.sergiocunduri.fastplayer.data.security.CredentialCrypto
import com.sergiocunduri.fastplayer.data.trakt.EncryptedTraktTokenStore
import com.sergiocunduri.fastplayer.data.trakt.TraktApiClient
import com.sergiocunduri.fastplayer.data.trakt.TraktAuthService
import com.sergiocunduri.fastplayer.data.trakt.TraktConfig
import com.sergiocunduri.fastplayer.domain.settings.SettingsPreferences
import com.sergiocunduri.fastplayer.domain.trakt.TraktAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import com.sergiocunduri.fastplayer.domain.trakt.TraktOfflineMutationScheduler
import com.sergiocunduri.fastplayer.domain.trakt.TraktPlaybackProgressSource
import com.sergiocunduri.fastplayer.domain.trakt.TraktPlaybackSync
import com.sergiocunduri.fastplayer.domain.trakt.TraktScrobbler
import com.sergiocunduri.fastplayer.domain.trakt.TraktHistorySource
import com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlist
import com.sergiocunduri.fastplayer.domain.trakt.TraktWatchlistSource
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavorites
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoritesSource
import com.sergiocunduri.fastplayer.domain.trakt.TraktFavoriteImporter
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatings
import com.sergiocunduri.fastplayer.domain.trakt.TraktRatingsSource
import com.sergiocunduri.fastplayer.domain.trakt.TraktCustomLists
import com.sergiocunduri.fastplayer.domain.trakt.TraktCustomListsSource
import com.sergiocunduri.fastplayer.domain.trakt.TraktDiscovery
import com.sergiocunduri.fastplayer.domain.trakt.TraktDiscoverySource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TraktModule {
    @Provides @Singleton
    fun sync(service: com.sergiocunduri.fastplayer.data.trakt.TraktHistorySyncService): com.sergiocunduri.fastplayer.domain.trakt.TraktHistorySync = service
    @Provides @Singleton
    fun history(account: TraktAccount): TraktHistorySource = account as TraktHistorySource

    @Provides @Singleton
    fun watchlist(service: com.sergiocunduri.fastplayer.data.trakt.TraktWatchlistService): TraktWatchlist = service

    @Provides @Singleton
    fun watchlistSource(account: TraktAccount): TraktWatchlistSource = account as TraktWatchlistSource

    @Provides @Singleton
    fun favorites(service: com.sergiocunduri.fastplayer.data.trakt.TraktFavoritesService): TraktFavorites = service

    @Provides @Singleton
    fun favoriteImporter(service: com.sergiocunduri.fastplayer.data.trakt.TraktFavoriteImporterService): TraktFavoriteImporter = service

    @Provides @Singleton
    fun favoritesSource(account: TraktAccount): TraktFavoritesSource = account as TraktFavoritesSource

    @Provides @Singleton
    fun ratings(service: com.sergiocunduri.fastplayer.data.trakt.TraktRatingsService): TraktRatings = service

    @Provides @Singleton
    fun ratingsSource(account: TraktAccount): TraktRatingsSource = account as TraktRatingsSource

    @Provides @Singleton
    fun customLists(service: com.sergiocunduri.fastplayer.data.trakt.TraktCustomListsService): TraktCustomLists = service

    @Provides @Singleton
    fun customListsSource(account: TraktAccount): TraktCustomListsSource = account as TraktCustomListsSource

    @Provides @Singleton
    fun discovery(service: com.sergiocunduri.fastplayer.data.trakt.TraktDiscoveryService): TraktDiscovery = service

    @Provides @Singleton
    fun discoverySource(account: TraktAccount): TraktDiscoverySource = account as TraktDiscoverySource

    @Provides @Singleton
    fun scrobbler(account: TraktAccount): TraktScrobbler = account as TraktScrobbler

    @Provides @Singleton
    fun playbackProgressSource(account: TraktAccount): TraktPlaybackProgressSource =
        account as TraktPlaybackProgressSource

    @Provides @Singleton
    fun playbackSync(service: com.sergiocunduri.fastplayer.data.trakt.TraktPlaybackSyncService): TraktPlaybackSync = service

    @Provides @Singleton
    fun offlineMutationScheduler(
        impl: com.sergiocunduri.fastplayer.data.trakt.TraktOfflineMutationSchedulerImpl,
    ): TraktOfflineMutationScheduler = impl

    @Provides @Singleton
    fun account(
        @ApplicationContext context: Context,
        crypto: CredentialCrypto,
        settingsPreferences: SettingsPreferences,
    ): TraktAccount {
        val userClientId = runBlocking {
            settingsPreferences.traktCustomClientId.firstOrNullSafe()
        }
        val userClientSecret = runBlocking {
            settingsPreferences.traktCustomClientSecret.firstOrNullSafe()
        }
        val effectiveClientId = userClientId.ifBlank {
            if (BuildConfig.ALLOW_BUNDLED_TRAKT_FALLBACK) BuildConfig.TRAKT_CLIENT_ID else ""
        }
        val effectiveClientSecret = if (userClientId.isNotBlank()) {
            userClientSecret
        } else if (BuildConfig.ALLOW_BUNDLED_TRAKT_FALLBACK) {
            BuildConfig.TRAKT_CLIENT_SECRET
        } else {
            ""
        }
        val redirectUri = BuildConfig.TRAKT_REDIRECT_URI.ifBlank { TraktConfig.OOB_REDIRECT_URI }
        val config = TraktConfig(
            clientId = effectiveClientId,
            redirectUri = redirectUri,
            clientSecret = effectiveClientSecret,
        )
        val client = OkHttpClient.Builder().connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS).callTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false).followRedirects(false).followSslRedirects(false).build()
        return TraktAuthService(config, EncryptedTraktTokenStore(context, crypto),
            TraktApiClient(config, client, userAgent = "FastPlayer/${BuildConfig.VERSION_NAME}"))
    }
}

private suspend fun Flow<String>.firstOrNullSafe(): String =
    runCatching { first() }.getOrDefault("")

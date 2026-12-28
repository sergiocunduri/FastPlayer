package com.sergiocunduri.fastplayer.app.di

import android.content.Context
import com.sergiocunduri.fastplayer.data.security.CredentialCrypto
import com.sergiocunduri.fastplayer.data.stremio.account.*
import com.sergiocunduri.fastplayer.domain.model.stremio.StremioAccount
import com.sergiocunduri.fastplayer.domain.repository.StremioAddonRepository
import com.sergiocunduri.fastplayer.domain.repository.StremioPlaybackHistoryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object StremioAccountModule {
    @Provides @Singleton
    fun streamingService(@ApplicationContext context: Context, crypto: CredentialCrypto): com.sergiocunduri.fastplayer.domain.model.stremio.StremioStreamingService =
        StremioStreamingServiceImpl(EncryptedStremioAccountStore(context, crypto, "stremio_streaming_service"))
    @Provides @Singleton
    fun account(@ApplicationContext context: Context,crypto: CredentialCrypto,
        addons: StremioAddonRepository,histories: StremioPlaybackHistoryRepository,
        privacy: com.sergiocunduri.fastplayer.domain.repository.PlaybackHistoryRepository): StremioAccount =
        StremioAccountService(StremioAccountApi(OkHttpClient()),EncryptedStremioAccountStore(context,crypto),addons,histories,
            allowed={ !privacy.isIncognitoModeEnabled() })
}

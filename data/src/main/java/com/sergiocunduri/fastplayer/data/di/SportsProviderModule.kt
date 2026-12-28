package com.sergiocunduri.fastplayer.data.di

import com.sergiocunduri.fastplayer.data.sports.provider.EncryptedSportsProviderStore
import com.sergiocunduri.fastplayer.data.sports.provider.InMemorySportsProviderEventLinkCache
import com.sergiocunduri.fastplayer.data.sports.custom.CustomSportsProviderFactory
import com.sergiocunduri.fastplayer.data.sports.balldontlie.BallDontLieProviderFactory
import com.sergiocunduri.fastplayer.data.sports.thesportsdb.TheSportsDbProviderFactory
import com.sergiocunduri.fastplayer.data.sports.highlightly.HighlightlyProviderFactory
import com.sergiocunduri.fastplayer.data.sports.footballdata.FootballDataProviderFactory
import com.sergiocunduri.fastplayer.data.sports.oddspapi.OddsPapiProviderFactory
import com.sergiocunduri.fastplayer.data.sports.openligadb.OpenLigaDbProviderFactory
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsProviderFactory
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsProviderStore
import com.sergiocunduri.fastplayer.domain.sports.provider.SportsProviderEventLinkCache
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class SportsProviderModule {
    @Binds
    abstract fun bindStore(impl: EncryptedSportsProviderStore): SportsProviderStore

    @Binds
    abstract fun bindEventLinkCache(impl: InMemorySportsProviderEventLinkCache): SportsProviderEventLinkCache

    @Binds
    @IntoSet
    abstract fun bindTheSportsDbFactory(impl: TheSportsDbProviderFactory): SportsProviderFactory

    @Binds
    @IntoSet
    abstract fun bindBallDontLieFactory(impl: BallDontLieProviderFactory): SportsProviderFactory

    @Binds
    @IntoSet
    abstract fun bindHighlightlyFactory(impl: HighlightlyProviderFactory): SportsProviderFactory

    @Binds
    @IntoSet
    abstract fun bindFootballDataFactory(impl: FootballDataProviderFactory): SportsProviderFactory

    @Binds
    @IntoSet
    abstract fun bindOddsPapiFactory(impl: OddsPapiProviderFactory): SportsProviderFactory

    @Binds
    @IntoSet
    abstract fun bindOpenLigaDbProviderFactory(impl: OpenLigaDbProviderFactory): SportsProviderFactory

    @Binds
    @IntoSet
    abstract fun bindCustomSportsProviderFactory(impl: CustomSportsProviderFactory): SportsProviderFactory

    /** Reviewed adapters register factories with @IntoSet. */
    @Multibinds
    abstract fun factories(): Set<SportsProviderFactory>

}

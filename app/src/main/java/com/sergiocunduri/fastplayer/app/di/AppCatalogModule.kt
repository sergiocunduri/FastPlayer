package com.sergiocunduri.fastplayer.app.di

import com.sergiocunduri.fastplayer.app.catalog.AppCatalogCastPort
import com.sergiocunduri.fastplayer.app.catalog.AppCatalogDownloadStarter
import com.sergiocunduri.fastplayer.app.catalog.AppCatalogStreamPreparer
import com.sergiocunduri.fastplayer.app.catalog.AppCatalogUpdatePort
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogAppUpdatePort
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogCastPort
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogDownloadStarter
import com.sergiocunduri.fastplayer.feature.catalog.api.CatalogStreamPreparer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppCatalogModule {
    @Binds
    @Singleton
    abstract fun bindStreamPreparer(impl: AppCatalogStreamPreparer): CatalogStreamPreparer

    @Binds
    @Singleton
    abstract fun bindDownloadStarter(impl: AppCatalogDownloadStarter): CatalogDownloadStarter

    @Binds
    @Singleton
    abstract fun bindCastPort(impl: AppCatalogCastPort): CatalogCastPort

    @Binds
    @Singleton
    abstract fun bindUpdatePort(impl: AppCatalogUpdatePort): CatalogAppUpdatePort
}

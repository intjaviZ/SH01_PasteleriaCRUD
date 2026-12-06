package com.javiviz.sh01_pasteleriacrud.features.catalogo.di

import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CatalogoNetworkModule {

    @Provides
    @Singleton
    fun provideCatalogoApiService(retrofit: Retrofit): CatalogoApiService =
        retrofit.create(CatalogoApiService::class.java)
}

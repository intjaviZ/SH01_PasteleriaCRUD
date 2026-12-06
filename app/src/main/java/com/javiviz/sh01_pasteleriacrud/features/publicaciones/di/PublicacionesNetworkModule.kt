package com.javiviz.sh01_pasteleriacrud.features.publicaciones.di

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.datasource.PublicacionesApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PublicacionesNetworkModule {

    @Provides
    @Singleton
    fun providePublicacionesApiService(retrofit: Retrofit): PublicacionesApiService =
        retrofit.create(PublicacionesApiService::class.java)
}

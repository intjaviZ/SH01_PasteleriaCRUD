package com.javiviz.sh01_pasteleriacrud.features.imagenes.di

import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.datasource.ImagenesApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ImagenesNetworkModule {

    @Provides
    @Singleton
    fun provideImagenesApiService(retrofit: Retrofit): ImagenesApiService =
        retrofit.create(ImagenesApiService::class.java)
}

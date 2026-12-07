package com.javiviz.sh01_pasteleriacrud.features.notificaciones.di

import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.DispositivosApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificacionesNetworkModule {

    @Provides
    @Singleton
    fun provideDispositivosApiService(retrofit: Retrofit): DispositivosApiService =
        retrofit.create(DispositivosApiService::class.java)
}

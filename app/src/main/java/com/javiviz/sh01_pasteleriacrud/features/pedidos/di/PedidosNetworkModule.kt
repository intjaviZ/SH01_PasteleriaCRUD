package com.javiviz.sh01_pasteleriacrud.features.pedidos.di

import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.datasource.PedidosApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PedidosNetworkModule {

    @Provides
    @Singleton
    fun providePedidosApiService(retrofit: Retrofit): PedidosApiService =
        retrofit.create(PedidosApiService::class.java)
}

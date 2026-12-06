package com.javiviz.sh01_pasteleriacrud.features.pedidos.di

import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.datasource.PedidosRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.datasource.PedidosRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.repository.PedidosRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PedidosRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPedidosRemoteDataSource(
        impl: PedidosRemoteDataSourceImpl
    ): PedidosRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindPedidosRepository(
        impl: PedidosRepositoryImpl
    ): PedidosRepository
}

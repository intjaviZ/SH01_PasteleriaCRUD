package com.javiviz.sh01_pasteleriacrud.features.notificaciones.di

import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.DispositivosRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.DispositivosRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.FcmTokenDataSource
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.FirebaseTokenDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.repository.DispositivosRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.repository.DispositivosRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificacionesRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFcmTokenDataSource(
        impl: FirebaseTokenDataSourceImpl
    ): FcmTokenDataSource

    @Binds
    @Singleton
    abstract fun bindDispositivosRemoteDataSource(
        impl: DispositivosRemoteDataSourceImpl
    ): DispositivosRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindDispositivosRepository(
        impl: DispositivosRepositoryImpl
    ): DispositivosRepository
}

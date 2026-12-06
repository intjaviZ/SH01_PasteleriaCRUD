package com.javiviz.sh01_pasteleriacrud.features.publicaciones.di

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.datasource.PublicacionesRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.datasource.PublicacionesRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.repository.PublicacionesRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PublicacionesRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPublicacionesRemoteDataSource(
        impl: PublicacionesRemoteDataSourceImpl
    ): PublicacionesRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindPublicacionesRepository(
        impl: PublicacionesRepositoryImpl
    ): PublicacionesRepository
}

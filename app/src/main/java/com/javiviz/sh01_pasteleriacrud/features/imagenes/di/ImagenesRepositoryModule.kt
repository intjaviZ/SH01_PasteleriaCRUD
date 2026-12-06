package com.javiviz.sh01_pasteleriacrud.features.imagenes.di

import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.datasource.ImagenesRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.datasource.ImagenesRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.repository.ImagenesRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.repository.ImagenesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ImagenesRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindImagenesRemoteDataSource(
        impl: ImagenesRemoteDataSourceImpl
    ): ImagenesRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindImagenesRepository(
        impl: ImagenesRepositoryImpl
    ): ImagenesRepository
}

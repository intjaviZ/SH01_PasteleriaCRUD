package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.di

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.datasource.ContentResolverImagenDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.datasource.ImagenLocalDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.repository.ImagenProcesadorRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.repository.ImagenProcesadorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ImagenHardwareModule {

    @Binds
    @Singleton
    abstract fun bindImagenLocalDataSource(
        impl: ContentResolverImagenDataSource
    ): ImagenLocalDataSource

    @Binds
    @Singleton
    abstract fun bindImagenProcesadorRepository(
        impl: ImagenProcesadorRepositoryImpl
    ): ImagenProcesadorRepository
}

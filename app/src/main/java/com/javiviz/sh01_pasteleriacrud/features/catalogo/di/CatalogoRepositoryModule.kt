package com.javiviz.sh01_pasteleriacrud.features.catalogo.di

import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoLocalDataSource
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoLocalDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.repository.CatalogoRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CatalogoRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCatalogoRemoteDataSource(
        impl: CatalogoRemoteDataSourceImpl
    ): CatalogoRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindCatalogoLocalDataSource(
        impl: CatalogoLocalDataSourceImpl
    ): CatalogoLocalDataSource

    @Binds
    @Singleton
    abstract fun bindCatalogoRepository(
        impl: CatalogoRepositoryImpl
    ): CatalogoRepository
}

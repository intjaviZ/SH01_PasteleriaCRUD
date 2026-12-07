package com.javiviz.sh01_pasteleriacrud.features.contacto.di

import com.javiviz.sh01_pasteleriacrud.features.contacto.data.datasource.ContactoRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.datasource.ContactoRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.repository.ContactoRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.repository.ContactoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ContactoRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindContactoRemoteDataSource(
        impl: ContactoRemoteDataSourceImpl
    ): ContactoRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindContactoRepository(
        impl: ContactoRepositoryImpl
    ): ContactoRepository
}

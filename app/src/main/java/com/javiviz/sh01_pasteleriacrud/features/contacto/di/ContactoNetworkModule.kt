package com.javiviz.sh01_pasteleriacrud.features.contacto.di

import com.javiviz.sh01_pasteleriacrud.features.contacto.data.datasource.ContactoApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ContactoNetworkModule {

    @Provides
    @Singleton
    fun provideContactoApiService(retrofit: Retrofit): ContactoApiService =
        retrofit.create(ContactoApiService::class.java)
}

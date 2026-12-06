package com.javiviz.sh01_pasteleriacrud.core.hardware.location.di

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource.FusedLocationDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource.GeocodingDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource.GeocodingDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource.LocationDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.repository.LocationRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository.LocationRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocationProviderModule {

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(
        @ApplicationContext context: Context
    ): FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {

    @Binds
    @Singleton
    abstract fun bindLocationDataSource(
        impl: FusedLocationDataSource
    ): LocationDataSource

    @Binds
    @Singleton
    abstract fun bindGeocodingDataSource(
        impl: GeocodingDataSourceImpl
    ): GeocodingDataSource

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: LocationRepositoryImpl
    ): LocationRepository
}

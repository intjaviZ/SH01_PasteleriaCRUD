package com.javiviz.sh01_pasteleriacrud.features.reportes.di

import com.javiviz.sh01_pasteleriacrud.features.reportes.data.datasource.ReportesRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.reportes.data.datasource.ReportesRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.reportes.data.repository.ReportesRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.reportes.domain.repository.ReportesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ReportesRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindReportesRemoteDataSource(
        impl: ReportesRemoteDataSourceImpl
    ): ReportesRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindReportesRepository(
        impl: ReportesRepositoryImpl
    ): ReportesRepository
}

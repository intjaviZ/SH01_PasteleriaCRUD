package com.javiviz.sh01_pasteleriacrud.features.reportes.di

import com.javiviz.sh01_pasteleriacrud.features.reportes.data.datasource.ReportesApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ReportesNetworkModule {

    @Provides
    @Singleton
    fun provideReportesApiService(retrofit: Retrofit): ReportesApiService =
        retrofit.create(ReportesApiService::class.java)
}

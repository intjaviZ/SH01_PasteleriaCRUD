package com.javiviz.sh01_pasteleriacrud.features.signup.di

import com.javiviz.sh01_pasteleriacrud.features.signup.data.datasource.SignupApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SignupNetworkModule {

    @Provides
    @Singleton
    fun provideSignupApiService(retrofit: Retrofit): SignupApiService =
        retrofit.create(SignupApiService::class.java)
}

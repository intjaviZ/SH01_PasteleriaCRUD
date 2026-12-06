package com.javiviz.sh01_pasteleriacrud.features.signup.di

import com.javiviz.sh01_pasteleriacrud.features.signup.data.datasource.SignupRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.signup.data.datasource.SignupRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.signup.data.repository.SignupRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.signup.domain.repository.SignupRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SignupRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSignupRemoteDataSource(
        impl: SignupRemoteDataSourceImpl
    ): SignupRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindSignupRepository(
        impl: SignupRepositoryImpl
    ): SignupRepository
}

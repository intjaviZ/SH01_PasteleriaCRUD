package com.javiviz.sh01_pasteleriacrud.features.login.di

import com.javiviz.sh01_pasteleriacrud.features.login.data.datasource.LoginRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.login.data.datasource.LoginRemoteDataSourceImpl
import com.javiviz.sh01_pasteleriacrud.features.login.data.repository.LoginRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.login.domain.repository.LoginRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LoginRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLoginRemoteDataSource(
        impl: LoginRemoteDataSourceImpl
    ): LoginRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindLoginRepository(
        impl: LoginRepositoryImpl
    ): LoginRepository
}

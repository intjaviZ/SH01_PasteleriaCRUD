package com.javiviz.sh01_pasteleriacrud.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.javiviz.sh01_pasteleriacrud.core.storage.DataStoreSessionStorage
import com.javiviz.sh01_pasteleriacrud.core.storage.SessionInvalidator
import com.javiviz.sh01_pasteleriacrud.core.storage.SessionStorage
import com.javiviz.sh01_pasteleriacrud.core.storage.TokenProvider
import com.javiviz.sh01_pasteleriacrud.core.storage.sessionDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideSessionDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.sessionDataStore
}

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageModule {

    @Binds
    @Singleton
    abstract fun bindSessionStorage(
        impl: DataStoreSessionStorage
    ): SessionStorage

    @Binds
    @Singleton
    abstract fun bindTokenProvider(
        impl: DataStoreSessionStorage
    ): TokenProvider

    @Binds
    @Singleton
    abstract fun bindSessionInvalidator(
        impl: DataStoreSessionStorage
    ): SessionInvalidator
}

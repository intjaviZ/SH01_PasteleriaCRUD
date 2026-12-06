package com.javiviz.sh01_pasteleriacrud.core.di

import android.content.Context
import androidx.room.Room
import com.javiviz.sh01_pasteleriacrud.core.database.PasteleriaDatabase
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.dao.CatalogoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePasteleriaDatabase(
        @ApplicationContext context: Context
    ): PasteleriaDatabase = Room.databaseBuilder(
        context,
        PasteleriaDatabase::class.java,
        PasteleriaDatabase.NOMBRE_BD
    )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    @Singleton
    fun provideCatalogoDao(database: PasteleriaDatabase): CatalogoDao =
        database.catalogoDao()
}

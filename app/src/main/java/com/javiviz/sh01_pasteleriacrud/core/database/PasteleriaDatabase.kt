package com.javiviz.sh01_pasteleriacrud.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.dao.CatalogoDao
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.ConfiguracionTamanosEntity
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.PastelEntity
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.RellenoEntity

@Database(
    entities = [
        PastelEntity::class,
        RellenoEntity::class,
        ConfiguracionTamanosEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class PasteleriaDatabase : RoomDatabase() {

    abstract fun catalogoDao(): CatalogoDao

    companion object {
        const val NOMBRE_BD = "pasteleria.db"
    }
}

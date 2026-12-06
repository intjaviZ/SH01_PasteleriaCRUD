package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.ConfiguracionTamanosEntity
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.PastelEntity
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.RellenoEntity

@Dao
interface CatalogoDao {

    @Query("SELECT * FROM pasteles ORDER BY id ASC")
    suspend fun obtenerPasteles(): List<PastelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPasteles(pasteles: List<PastelEntity>)

    @Query("DELETE FROM pasteles")
    suspend fun limpiarPasteles()

    @Transaction
    suspend fun reemplazarPasteles(pasteles: List<PastelEntity>) {
        limpiarPasteles()
        insertarPasteles(pasteles)
    }

    @Query("SELECT * FROM rellenos ORDER BY id ASC")
    suspend fun obtenerRellenos(): List<RellenoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRellenos(rellenos: List<RellenoEntity>)

    @Query("DELETE FROM rellenos")
    suspend fun limpiarRellenos()

    @Transaction
    suspend fun reemplazarRellenos(rellenos: List<RellenoEntity>) {
        limpiarRellenos()
        insertarRellenos(rellenos)
    }

    @Query("SELECT * FROM configuracion_tamanos WHERE id = :id LIMIT 1")
    suspend fun obtenerConfiguracionTamanos(
        id: Int = ConfiguracionTamanosEntity.SINGLETON_ID
    ): ConfiguracionTamanosEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarConfiguracionTamanos(config: ConfiguracionTamanosEntity)
}

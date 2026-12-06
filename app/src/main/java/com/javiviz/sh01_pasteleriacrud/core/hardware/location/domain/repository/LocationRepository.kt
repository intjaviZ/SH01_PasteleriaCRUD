package com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.UbicacionActual

interface LocationRepository {
    fun tienePermisoUbicacion(): Boolean
    suspend fun obtenerUbicacionActual(): Result<UbicacionActual>
    suspend fun buscarDirecciones(
        consulta: String,
        latBias: Double? = null,
        lngBias: Double? = null
    ): Result<List<SugerenciaDireccion>>

    suspend fun obtenerDireccionDeCoordenadas(
        latitud: Double,
        longitud: Double
    ): Result<String?>
}

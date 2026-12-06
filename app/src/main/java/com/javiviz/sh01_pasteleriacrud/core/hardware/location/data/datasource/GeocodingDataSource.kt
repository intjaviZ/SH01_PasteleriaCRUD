package com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion

interface GeocodingDataSource {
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

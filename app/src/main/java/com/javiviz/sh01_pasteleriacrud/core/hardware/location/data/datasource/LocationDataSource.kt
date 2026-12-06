package com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.UbicacionActual

interface LocationDataSource {
    fun tienePermisoUbicacion(): Boolean
    suspend fun obtenerUbicacionActual(): Result<UbicacionActual>
}

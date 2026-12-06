package com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.UbicacionActual

interface LocationRepository {
    fun tienePermisoUbicacion(): Boolean
    suspend fun obtenerUbicacionActual(): Result<UbicacionActual>
}

package com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.repository

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource.GeocodingDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource.LocationDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.UbicacionActual
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository.LocationRepository
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import javax.inject.Inject

class LocationRepositoryImpl @Inject constructor(
    private val dataSource: LocationDataSource,
    private val geocodingDataSource: GeocodingDataSource
) : LocationRepository {

    override fun tienePermisoUbicacion(): Boolean = dataSource.tienePermisoUbicacion()

    override suspend fun obtenerUbicacionActual(): Result<UbicacionActual> {
        if (!dataSource.tienePermisoUbicacion()) {
            return Result.failure(DomainError.PermisoUbicacionDenegado)
        }
        return dataSource.obtenerUbicacionActual().mapCatching { ubicacion ->
            val latValida = !ubicacion.latitud.isNaN() && ubicacion.latitud in -90.0..90.0
            val lngValida = !ubicacion.longitud.isNaN() && ubicacion.longitud in -180.0..180.0
            if (!latValida || !lngValida) {
                throw DomainError.UbicacionNoDisponible
            }
            ubicacion
        }
    }

    override suspend fun buscarDirecciones(
        consulta: String,
        latBias: Double?,
        lngBias: Double?
    ): Result<List<SugerenciaDireccion>> =
        geocodingDataSource.buscarDirecciones(consulta, latBias, lngBias)

    override suspend fun obtenerDireccionDeCoordenadas(
        latitud: Double,
        longitud: Double
    ): Result<String?> =
        geocodingDataSource.obtenerDireccionDeCoordenadas(latitud, longitud)
}

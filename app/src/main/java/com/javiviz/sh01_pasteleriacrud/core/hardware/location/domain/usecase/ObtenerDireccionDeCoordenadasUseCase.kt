package com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository.LocationRepository
import javax.inject.Inject

class ObtenerDireccionDeCoordenadasUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(latitud: Double, longitud: Double): Result<String?> =
        locationRepository.obtenerDireccionDeCoordenadas(latitud, longitud)
}

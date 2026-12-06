package com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.UbicacionActual
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository.LocationRepository
import javax.inject.Inject

class ObtenerUbicacionUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(): Result<UbicacionActual> =
        locationRepository.obtenerUbicacionActual()
}

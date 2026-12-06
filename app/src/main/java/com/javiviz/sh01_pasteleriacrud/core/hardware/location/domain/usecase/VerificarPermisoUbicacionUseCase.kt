package com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository.LocationRepository
import javax.inject.Inject

class VerificarPermisoUbicacionUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    operator fun invoke(): Boolean = locationRepository.tienePermisoUbicacion()
}

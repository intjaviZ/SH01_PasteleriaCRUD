package com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository.LocationRepository
import javax.inject.Inject

class BuscarDireccionesUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(
        consulta: String,
        latBias: Double? = null,
        lngBias: Double? = null
    ): Result<List<SugerenciaDireccion>> =
        locationRepository.buscarDirecciones(consulta, latBias, lngBias)
}

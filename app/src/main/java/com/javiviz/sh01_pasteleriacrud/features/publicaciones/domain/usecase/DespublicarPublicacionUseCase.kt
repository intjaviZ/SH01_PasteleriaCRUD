package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.CambioVisibilidadPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import javax.inject.Inject

class DespublicarPublicacionUseCase @Inject constructor(
    private val repository: PublicacionesRepository
) {
    suspend operator fun invoke(id: Int): Result<CambioVisibilidadPublicacion> =
        repository.despublicar(id)
}

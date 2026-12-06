package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import javax.inject.Inject

class ListarPublicacionesUseCase @Inject constructor(
    private val repository: PublicacionesRepository
) {
    suspend operator fun invoke(filtro: FiltroPublicaciones): Result<PaginaPublicaciones> =
        repository.listarPublicaciones(filtro)
}

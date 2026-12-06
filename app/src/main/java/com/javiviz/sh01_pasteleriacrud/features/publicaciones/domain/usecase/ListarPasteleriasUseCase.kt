package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPastelerias
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import javax.inject.Inject

class ListarPasteleriasUseCase @Inject constructor(
    private val repository: PublicacionesRepository
) {
    suspend operator fun invoke(
        q: String? = null,
        page: Int = 1,
        limit: Int = 50
    ): Result<PaginaPastelerias> = repository.listarPastelerias(q = q, page = page, limit = limit)
}

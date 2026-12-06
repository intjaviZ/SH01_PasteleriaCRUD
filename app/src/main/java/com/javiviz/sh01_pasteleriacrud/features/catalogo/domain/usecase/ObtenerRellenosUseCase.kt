package com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import javax.inject.Inject

class ObtenerRellenosUseCase @Inject constructor(
    private val repository: CatalogoRepository
) {
    suspend operator fun invoke(): Result<List<Relleno>> = repository.obtenerRellenos()
}

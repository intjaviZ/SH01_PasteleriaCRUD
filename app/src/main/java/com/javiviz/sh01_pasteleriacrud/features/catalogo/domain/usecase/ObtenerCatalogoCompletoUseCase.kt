package com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import javax.inject.Inject

class ObtenerCatalogoCompletoUseCase @Inject constructor(
    private val repository: CatalogoRepository
) {
    suspend operator fun invoke(): Result<CatalogoCompleto> = repository.obtenerCatalogoCompleto()
}

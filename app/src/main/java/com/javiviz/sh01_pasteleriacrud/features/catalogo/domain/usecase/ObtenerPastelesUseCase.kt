package com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import javax.inject.Inject

class ObtenerPastelesUseCase @Inject constructor(
    private val repository: CatalogoRepository
) {
    suspend operator fun invoke(): Result<List<PastelCatalogo>> = repository.obtenerPasteles()
}

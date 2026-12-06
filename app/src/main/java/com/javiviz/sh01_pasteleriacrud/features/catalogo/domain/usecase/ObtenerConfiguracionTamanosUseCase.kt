package com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import javax.inject.Inject

class ObtenerConfiguracionTamanosUseCase @Inject constructor(
    private val repository: CatalogoRepository
) {
    suspend operator fun invoke(): Result<ConfiguracionTamanos> =
        repository.obtenerConfiguracionTamanos()
}

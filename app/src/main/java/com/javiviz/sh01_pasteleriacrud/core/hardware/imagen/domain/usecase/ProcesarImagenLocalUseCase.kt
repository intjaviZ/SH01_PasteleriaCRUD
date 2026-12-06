package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.repository.ImagenProcesadorRepository
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionImagenes
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerConfiguracionTamanosUseCase
import javax.inject.Inject

/**
 * Lee, valida y comprime una imagen seleccionada por el usuario usando los límites dinámicos
 * de `ConfiguracionTamanos` (o sus valores por defecto si aún no está disponible).
 */
class ProcesarImagenLocalUseCase @Inject constructor(
    private val imagenProcesadorRepository: ImagenProcesadorRepository,
    private val obtenerConfiguracionTamanosUseCase: ObtenerConfiguracionTamanosUseCase
) {
    suspend operator fun invoke(uriString: String): Result<ImagenLocal> {
        val limites = obtenerConfiguracionTamanosUseCase()
            .getOrNull()
            ?.imagenes
            ?: ConfiguracionImagenes()

        return imagenProcesadorRepository.procesarDesdeUri(
            uriString = uriString,
            formatosPermitidos = limites.formatosPermitidos,
            tamanoMaximoBytes = limites.tamanoMaximoBytes
        )
    }
}

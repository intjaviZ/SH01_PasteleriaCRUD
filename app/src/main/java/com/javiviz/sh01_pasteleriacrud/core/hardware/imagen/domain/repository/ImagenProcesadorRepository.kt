package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.repository

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionImagenes

interface ImagenProcesadorRepository {
    suspend fun procesarDesdeUri(
        uriString: String,
        formatosPermitidos: List<String> = ConfiguracionImagenes.FORMATOS_POR_DEFECTO,
        tamanoMaximoBytes: Long = ConfiguracionImagenes.TAMANO_MAXIMO_POR_DEFECTO
    ): Result<ImagenLocal>
}

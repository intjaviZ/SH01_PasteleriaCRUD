package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.datasource

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal

interface ImagenLocalDataSource {
    suspend fun leerYComprimir(
        uriString: String,
        formatosPermitidos: List<String>,
        tamanoMaximoBytes: Long
    ): Result<ImagenLocal>
}

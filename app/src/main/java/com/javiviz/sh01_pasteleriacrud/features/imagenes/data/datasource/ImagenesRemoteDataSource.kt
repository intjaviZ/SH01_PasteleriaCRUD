package com.javiviz.sh01_pasteleriacrud.features.imagenes.data.datasource

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.dto.ImagenSubidaDto
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen

interface ImagenesRemoteDataSource {
    suspend fun subirImagen(
        imagen: ImagenLocal,
        proposito: PropositoImagen
    ): Result<ImagenSubidaDto>
}

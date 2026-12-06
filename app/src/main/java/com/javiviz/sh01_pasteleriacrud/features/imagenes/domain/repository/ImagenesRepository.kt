package com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.repository

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.ImagenSubida
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen

interface ImagenesRepository {
    suspend fun subirImagen(
        imagen: ImagenLocal,
        proposito: PropositoImagen
    ): Result<ImagenSubida>
}

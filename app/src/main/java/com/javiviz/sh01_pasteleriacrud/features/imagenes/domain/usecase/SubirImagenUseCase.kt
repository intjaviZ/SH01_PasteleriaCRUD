package com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.usecase.ProcesarImagenLocalUseCase
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.ImagenSubida
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.repository.ImagenesRepository
import javax.inject.Inject

/**
 * Orquesta la lectura/compresión local de la imagen y su subida multipart a `POST /api/v1/imagenes`.
 */
class SubirImagenUseCase @Inject constructor(
    private val procesarImagenLocalUseCase: ProcesarImagenLocalUseCase,
    private val imagenesRepository: ImagenesRepository
) {
    /** Procesa la imagen desde su URI local (validando MIME y comprimiendo ≤ 5 MB) y la sube a la API. */
    suspend operator fun invoke(
        uriString: String,
        proposito: PropositoImagen
    ): Result<ImagenSubida> {
        val imagenLocal = procesarImagenLocalUseCase(uriString)
            .getOrElse { return Result.failure(it) }
        return imagenesRepository.subirImagen(imagenLocal, proposito)
    }

    /** Sube una imagen ya procesada en memoria. */
    suspend operator fun invoke(
        imagen: ImagenLocal,
        proposito: PropositoImagen
    ): Result<ImagenSubida> = imagenesRepository.subirImagen(imagen, proposito)
}

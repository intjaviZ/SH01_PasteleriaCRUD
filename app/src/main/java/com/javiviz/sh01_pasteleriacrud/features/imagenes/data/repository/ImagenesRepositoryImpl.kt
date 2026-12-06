package com.javiviz.sh01_pasteleriacrud.features.imagenes.data.repository

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.datasource.ImagenesRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.mapper.toImagenSubida
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.ImagenSubida
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.repository.ImagenesRepository
import javax.inject.Inject

class ImagenesRepositoryImpl @Inject constructor(
    private val remoteDataSource: ImagenesRemoteDataSource
) : ImagenesRepository {

    override suspend fun subirImagen(
        imagen: ImagenLocal,
        proposito: PropositoImagen
    ): Result<ImagenSubida> =
        remoteDataSource.subirImagen(imagen, proposito)
            .mapCatching { it.toImagenSubida() }
}

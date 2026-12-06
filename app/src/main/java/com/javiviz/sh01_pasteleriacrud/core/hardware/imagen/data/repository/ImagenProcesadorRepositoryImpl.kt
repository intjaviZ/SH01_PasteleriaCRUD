package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.repository

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.datasource.ImagenLocalDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.repository.ImagenProcesadorRepository
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import javax.inject.Inject

class ImagenProcesadorRepositoryImpl @Inject constructor(
    private val dataSource: ImagenLocalDataSource
) : ImagenProcesadorRepository {

    override suspend fun procesarDesdeUri(
        uriString: String,
        formatosPermitidos: List<String>,
        tamanoMaximoBytes: Long
    ): Result<ImagenLocal> {
        if (uriString.isBlank()) {
            return Result.failure(DomainError.Desconocido("No se seleccionó ninguna imagen."))
        }

        val formatosNormalizados = formatosPermitidos.map { it.trim().lowercase() }.toSet()

        return dataSource.leerYComprimir(
            uriString = uriString,
            formatosPermitidos = formatosPermitidos,
            tamanoMaximoBytes = tamanoMaximoBytes
        ).mapCatching { imagen ->
            val mimeNormalizado = imagen.tipoMime.trim().lowercase()
            if (mimeNormalizado !in formatosNormalizados) {
                throw DomainError.FormatoImagenNoSoportado
            }
            if (imagen.tamanoBytes <= 0L || imagen.tamanoBytes > tamanoMaximoBytes) {
                throw DomainError.ImagenDemasiadoGrande
            }
            imagen
        }
    }
}

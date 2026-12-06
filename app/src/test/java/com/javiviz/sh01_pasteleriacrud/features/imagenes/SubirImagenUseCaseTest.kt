package com.javiviz.sh01_pasteleriacrud.features.imagenes

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.repository.ImagenProcesadorRepository
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.usecase.ProcesarImagenLocalUseCase
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.network.NetworkConfig
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerConfiguracionTamanosUseCase
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.datasource.ImagenesRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.dto.ImagenSubidaDto
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.repository.ImagenesRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.usecase.SubirImagenUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class SubirImagenUseCaseTest {

    @Test
    fun flujoCompleto_procesaYSubeImagenResolviendoUrlRelativa() = runTest {
        val imagenLocal = ImagenLocal(
            bytes = ByteArray(100),
            nombreArchivo = "torta.jpg",
            tipoMime = "image/jpeg"
        )
        val remote = FakeImagenesRemoteDataSource(
            Result.success(
                ImagenSubidaDto(
                    id = 90,
                    proposito = "PUBLICACION",
                    url = "/api/v1/imagenes/90",
                    tipoMime = "image/jpeg",
                    tamanoBytes = 100L,
                    fechaSubida = "2026-11-15T14:00:00Z"
                )
            )
        )
        val useCase = crearUseCase(Result.success(imagenLocal), remote)

        val resultado = useCase("content://media/picker/90", PropositoImagen.PUBLICACION)

        assertTrue(resultado.isSuccess)
        val subida = resultado.getOrThrow()
        assertEquals(90, subida.id)
        assertEquals(PropositoImagen.PUBLICACION, subida.proposito)
        assertEquals("${NetworkConfig.SERVER_ORIGIN}/api/v1/imagenes/90", subida.url)
        assertEquals(Instant.parse("2026-11-15T14:00:00Z"), subida.fechaSubida)
        assertEquals(1, remote.llamadas)
        assertEquals(PropositoImagen.PUBLICACION, remote.ultimoProposito)
    }

    @Test
    fun siFallaProcesamientoLocal_noLlamaAlServidor() = runTest {
        val remote = FakeImagenesRemoteDataSource(
            Result.failure(DomainError.Desconocido("No debería llamarse"))
        )
        val useCase = crearUseCase(Result.failure(DomainError.FormatoImagenNoSoportado), remote)

        val resultado = useCase("content://media/picker/invalido", PropositoImagen.REFERENCIA_PEDIDO)

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is DomainError.FormatoImagenNoSoportado)
        assertEquals(0, remote.llamadas)
    }

    private fun crearUseCase(
        resultadoLocal: Result<ImagenLocal>,
        remote: ImagenesRemoteDataSource
    ): SubirImagenUseCase {
        val procesador = object : ImagenProcesadorRepository {
            override suspend fun procesarDesdeUri(
                uriString: String,
                formatosPermitidos: List<String>,
                tamanoMaximoBytes: Long
            ): Result<ImagenLocal> = resultadoLocal
        }
        val catalogoRepo = object : CatalogoRepository {
            override suspend fun obtenerPasteles(): Result<List<PastelCatalogo>> = Result.success(emptyList())
            override suspend fun obtenerRellenos(): Result<List<Relleno>> = Result.success(emptyList())
            override suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanos> =
                Result.failure(DomainError.SinConexion)
            override suspend fun obtenerCatalogoCompleto(): Result<CatalogoCompleto> =
                Result.failure(DomainError.SinConexion)
        }
        return SubirImagenUseCase(
            procesarImagenLocalUseCase = ProcesarImagenLocalUseCase(
                imagenProcesadorRepository = procesador,
                obtenerConfiguracionTamanosUseCase = ObtenerConfiguracionTamanosUseCase(catalogoRepo)
            ),
            imagenesRepository = ImagenesRepositoryImpl(remote)
        )
    }

    private class FakeImagenesRemoteDataSource(
        private val respuesta: Result<ImagenSubidaDto>
    ) : ImagenesRemoteDataSource {
        var llamadas: Int = 0
        var ultimoProposito: PropositoImagen? = null

        override suspend fun subirImagen(
            imagen: ImagenLocal,
            proposito: PropositoImagen
        ): Result<ImagenSubidaDto> {
            llamadas++
            ultimoProposito = proposito
            return respuesta
        }
    }
}

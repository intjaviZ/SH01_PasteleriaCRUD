package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.datasource.ImagenLocalDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.repository.ImagenProcesadorRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.usecase.ProcesarImagenLocalUseCase
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionImagenes
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerConfiguracionTamanosUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcesarImagenLocalUseCaseTest {

    @Test
    fun usaLimitesDinamicosDeConfiguracionTamanos() = runTest {
        val imagenValida = ImagenLocal(
            bytes = ByteArray(1024),
            nombreArchivo = "pastel.webp",
            tipoMime = "image/webp"
        )
        val fakeDataSource = FakeImagenLocalDataSource(Result.success(imagenValida))
        val repo = ImagenProcesadorRepositoryImpl(fakeDataSource)
        val configRepo = FakeConfigCatalogoRepository(
            Result.success(
                configDePrueba(
                    formatos = listOf("image/webp"),
                    tamanoMaximo = 2_000_000L
                )
            )
        )
        val useCase = ProcesarImagenLocalUseCase(repo, ObtenerConfiguracionTamanosUseCase(configRepo))

        val resultado = useCase("content://media/picker/1")

        assertTrue(resultado.isSuccess)
        assertEquals(listOf("image/webp"), fakeDataSource.ultimosFormatos)
        assertEquals(2_000_000L, fakeDataSource.ultimoTamanoMaximo)
    }

    @Test
    fun siFallaConfiguracion_usaLimitesPorDefecto() = runTest {
        val imagenValida = ImagenLocal(
            bytes = ByteArray(512),
            nombreArchivo = "foto.jpg",
            tipoMime = "image/jpeg"
        )
        val fakeDataSource = FakeImagenLocalDataSource(Result.success(imagenValida))
        val repo = ImagenProcesadorRepositoryImpl(fakeDataSource)
        val configRepo = FakeConfigCatalogoRepository(Result.failure(DomainError.SinConexion))
        val useCase = ProcesarImagenLocalUseCase(repo, ObtenerConfiguracionTamanosUseCase(configRepo))

        val resultado = useCase("content://media/picker/2")

        assertTrue(resultado.isSuccess)
        assertEquals(ConfiguracionImagenes.FORMATOS_POR_DEFECTO, fakeDataSource.ultimosFormatos)
        assertEquals(ConfiguracionImagenes.TAMANO_MAXIMO_POR_DEFECTO, fakeDataSource.ultimoTamanoMaximo)
    }

    @Test
    fun formatoNoPermitido_devuelveFormatoImagenNoSoportado() = runTest {
        val imagenGif = ImagenLocal(
            bytes = ByteArray(256),
            nombreArchivo = "animado.gif",
            tipoMime = "image/gif"
        )
        val repo = ImagenProcesadorRepositoryImpl(FakeImagenLocalDataSource(Result.success(imagenGif)))

        val resultado = repo.procesarDesdeUri(
            uriString = "content://media/picker/3",
            formatosPermitidos = listOf("image/jpeg", "image/png"),
            tamanoMaximoBytes = 5_242_880L
        )

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is DomainError.FormatoImagenNoSoportado)
    }

    @Test
    fun tamanoSuperiorAlLimite_devuelveImagenDemasiadoGrande() = runTest {
        val imagenPesada = ImagenLocal(
            bytes = ByteArray(2048),
            nombreArchivo = "pesada.jpg",
            tipoMime = "image/jpeg"
        )
        val repo = ImagenProcesadorRepositoryImpl(FakeImagenLocalDataSource(Result.success(imagenPesada)))

        val resultado = repo.procesarDesdeUri(
            uriString = "content://media/picker/4",
            formatosPermitidos = listOf("image/jpeg"),
            tamanoMaximoBytes = 1024L
        )

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is DomainError.ImagenDemasiadoGrande)
    }

    private fun configDePrueba(formatos: List<String>, tamanoMaximo: Long) = ConfiguracionTamanos(
        porcionesMinimas = 10,
        porcionesMaximas = 100,
        multiplo = 10,
        opcionesPorciones = listOf(10, 20),
        umbralDistribucion = 50,
        dedicatoriaMaxCaracteres = 50,
        margenMinimoEntregaHoras = 48,
        imagenes = ConfiguracionImagenes(formatosPermitidos = formatos, tamanoMaximoBytes = tamanoMaximo)
    )

    private class FakeImagenLocalDataSource(
        private val resultado: Result<ImagenLocal>
    ) : ImagenLocalDataSource {
        var ultimosFormatos: List<String> = emptyList()
        var ultimoTamanoMaximo: Long = 0L

        override suspend fun leerYComprimir(
            uriString: String,
            formatosPermitidos: List<String>,
            tamanoMaximoBytes: Long
        ): Result<ImagenLocal> {
            ultimosFormatos = formatosPermitidos
            ultimoTamanoMaximo = tamanoMaximoBytes
            return resultado
        }
    }

    private class FakeConfigCatalogoRepository(
        private val resultadoConfig: Result<ConfiguracionTamanos>
    ) : CatalogoRepository {
        override suspend fun obtenerPasteles(): Result<List<PastelCatalogo>> = Result.success(emptyList())
        override suspend fun obtenerRellenos(): Result<List<Relleno>> = Result.success(emptyList())
        override suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanos> = resultadoConfig
        override suspend fun obtenerCatalogoCompleto(): Result<CatalogoCompleto> =
            resultadoConfig.map { CatalogoCompleto(emptyList(), emptyList(), it, desdeCache = false) }
    }
}

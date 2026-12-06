package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.repository

import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.network.dto.DataListResponseDto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoLocalDataSource
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.dto.ConfiguracionImagenesDto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.dto.ConfiguracionTamanosDto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.dto.PastelDto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.dto.RellenoDto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogoRepositoryImplTest {

    @Test
    fun conRed_actualizaCacheYDevuelveDatosFrescos() = runTest {
        val remote = FakeCatalogoRemoteDataSource()
        val local = FakeCatalogoLocalDataSource()
        val repo = CatalogoRepositoryImpl(remote, local)

        val resultado = repo.obtenerCatalogoCompleto()

        assertTrue(resultado.isSuccess)
        val catalogo = resultado.getOrThrow()
        assertFalse(catalogo.desdeCache)
        assertEquals(1, catalogo.pasteles.size)
        assertEquals("Tres Leches", catalogo.pasteles.first().nombre)
        assertEquals(1, catalogo.rellenos.size)
        assertEquals(listOf("EFECTIVO_FISICO"), catalogo.config?.metodosPago)
        assertEquals(listOf("RECOGER_EN_LOCAL", "DOMICILIO"), catalogo.config?.tiposEntrega)
        assertEquals(5_242_880L, catalogo.config?.imagenes?.tamanoMaximoBytes)

        // Verificamos que Room (local) quedó actualizado.
        assertEquals(1, local.obtenerPasteles().size)
        assertEquals(1, local.obtenerRellenos().size)
        assertEquals(5_242_880L, local.obtenerConfiguracionTamanos()?.imagenes?.tamanoMaximoBytes)
    }

    @Test
    fun sinConexion_conCachePrevio_devuelveCacheYMarcaDesdeCache() = runTest {
        val remote = FakeCatalogoRemoteDataSource()
        val local = FakeCatalogoLocalDataSource()
        val repo = CatalogoRepositoryImpl(remote, local)

        // Primero carga con red para poblar caché.
        assertTrue(repo.obtenerCatalogoCompleto().isSuccess)

        // Ahora cae la red.
        remote.errorForzado = DomainError.SinConexion
        val resultadoOffline = repo.obtenerCatalogoCompleto()

        assertTrue(resultadoOffline.isSuccess)
        val catalogo = resultadoOffline.getOrThrow()
        assertTrue(catalogo.desdeCache)
        assertEquals("Tres Leches", catalogo.pasteles.first().nombre)
        assertEquals("Fresa", catalogo.rellenos.first().nombre)
        assertEquals(48, catalogo.config?.margenMinimoEntregaHoras)
    }

    @Test
    fun sinConexion_sinCachePrevio_devuelveFalloSinConexion() = runTest {
        val remote = FakeCatalogoRemoteDataSource(errorForzado = DomainError.SinConexion)
        val local = FakeCatalogoLocalDataSource()
        val repo = CatalogoRepositoryImpl(remote, local)

        val resultado = repo.obtenerCatalogoCompleto()

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is DomainError.SinConexion)
    }

    @Test
    fun alVolverLaRed_refrescaCacheYLimpiaIndicadorDesdeCache() = runTest {
        val remote = FakeCatalogoRemoteDataSource()
        val local = FakeCatalogoLocalDataSource()
        val repo = CatalogoRepositoryImpl(remote, local)

        repo.obtenerCatalogoCompleto()
        remote.errorForzado = DomainError.SinConexion
        assertTrue(repo.obtenerCatalogoCompleto().getOrThrow().desdeCache)

        // Vuelve la red con datos actualizados.
        remote.errorForzado = null
        remote.pastelesRemotos = listOf(
            PastelDto(id = 1, nombre = "Tres Leches", permiteRelleno = true, precioBasePorcion = 45.0, activo = true),
            PastelDto(id = 2, nombre = "Red Velvet", permiteRelleno = true, precioBasePorcion = 55.0, activo = true)
        )

        val resultadoOnline = repo.obtenerCatalogoCompleto()

        assertTrue(resultadoOnline.isSuccess)
        val catalogo = resultadoOnline.getOrThrow()
        assertFalse(catalogo.desdeCache)
        assertEquals(2, catalogo.pasteles.size)
        assertEquals(2, local.obtenerPasteles().size)
    }

    private class FakeCatalogoRemoteDataSource(
        var errorForzado: Throwable? = null
    ) : CatalogoRemoteDataSource {

        var pastelesRemotos: List<PastelDto> = listOf(
            PastelDto(id = 1, nombre = "Tres Leches", permiteRelleno = true, precioBasePorcion = 45.0, activo = true)
        )
        var rellenosRemotos: List<RellenoDto> = listOf(
            RellenoDto(id = 1, nombre = "Fresa", activo = true)
        )
        var configRemota: ConfiguracionTamanosDto = ConfiguracionTamanosDto(
            porcionesMinimas = 10,
            porcionesMaximas = 100,
            multiplo = 10,
            opcionesPorciones = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100),
            umbralDistribucion = 50,
            dedicatoriaMaxCaracteres = 50,
            margenMinimoEntregaHoras = 48,
            metodosPago = listOf("EFECTIVO_FISICO"),
            tiposEntrega = listOf("RECOGER_EN_LOCAL", "DOMICILIO"),
            imagenes = ConfiguracionImagenesDto(
                formatosPermitidos = listOf("image/jpeg", "image/png", "image/webp"),
                tamanoMaximoBytes = 5_242_880L
            )
        )

        override suspend fun obtenerPasteles(): Result<DataListResponseDto<PastelDto>> =
            errorForzado?.let { Result.failure(it) } ?: Result.success(DataListResponseDto(pastelesRemotos))

        override suspend fun obtenerRellenos(): Result<DataListResponseDto<RellenoDto>> =
            errorForzado?.let { Result.failure(it) } ?: Result.success(DataListResponseDto(rellenosRemotos))

        override suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanosDto> =
            errorForzado?.let { Result.failure(it) } ?: Result.success(configRemota)
    }

    private class FakeCatalogoLocalDataSource : CatalogoLocalDataSource {
        private var pasteles: List<PastelCatalogo> = emptyList()
        private var rellenos: List<Relleno> = emptyList()
        private var config: ConfiguracionTamanos? = null

        override suspend fun obtenerPasteles(): List<PastelCatalogo> = pasteles
        override suspend fun guardarPasteles(pasteles: List<PastelCatalogo>) {
            this.pasteles = pasteles
        }

        override suspend fun obtenerRellenos(): List<Relleno> = rellenos
        override suspend fun guardarRellenos(rellenos: List<Relleno>) {
            this.rellenos = rellenos
        }

        override suspend fun obtenerConfiguracionTamanos(): ConfiguracionTamanos? = config
        override suspend fun guardarConfiguracionTamanos(config: ConfiguracionTamanos) {
            this.config = config
        }
    }
}

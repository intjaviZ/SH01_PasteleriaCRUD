package com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerCatalogoCompletoUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaDesdeCache_activaModoSinConexionSinError() = runTest {
        val repo = FakeCatalogoRepository(
            resultado = Result.success(catalogoDePrueba(desdeCache = true))
        )
        val viewModel = CatalogoViewModel(ObtenerCatalogoCompletoUseCase(repo))

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.cargando)
        assertFalse(state.refrescando)
        assertTrue(state.modoSinConexion)
        assertNull(state.error)
        assertEquals(1, state.pasteles.size)
    }

    @Test
    fun reintentoAlVolverLaRed_desactivaModoSinConexionYActualizaDatos() = runTest {
        val repo = FakeCatalogoRepository(
            resultado = Result.success(catalogoDePrueba(desdeCache = true))
        )
        val viewModel = CatalogoViewModel(ObtenerCatalogoCompletoUseCase(repo))
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.modoSinConexion)

        repo.resultado = Result.success(catalogoDePrueba(desdeCache = false))
        viewModel.cargar()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.modoSinConexion)
        assertFalse(state.refrescando)
        assertNull(state.error)
    }

    @Test
    fun sinConexionYSinCache_exponeMensajeDeError() = runTest {
        val repo = FakeCatalogoRepository(resultado = Result.failure(DomainError.SinConexion))
        val viewModel = CatalogoViewModel(ObtenerCatalogoCompletoUseCase(repo))

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.cargando)
        assertNotNull(state.error)
        assertTrue(state.pasteles.isEmpty())
    }

    private fun catalogoDePrueba(desdeCache: Boolean): CatalogoCompleto = CatalogoCompleto(
        pasteles = listOf(
            PastelCatalogo(1, "Chocolate", true, BigDecimal("40.00"), true)
        ),
        rellenos = listOf(
            Relleno(1, "Nutella", true)
        ),
        config = ConfiguracionTamanos(
            porcionesMinimas = 10,
            porcionesMaximas = 100,
            multiplo = 10,
            opcionesPorciones = listOf(10, 20, 30),
            umbralDistribucion = 50,
            dedicatoriaMaxCaracteres = 50,
            margenMinimoEntregaHoras = 48
        ),
        desdeCache = desdeCache
    )

    private class FakeCatalogoRepository(
        var resultado: Result<CatalogoCompleto>
    ) : CatalogoRepository {
        override suspend fun obtenerPasteles(): Result<List<PastelCatalogo>> =
            resultado.map { it.pasteles }

        override suspend fun obtenerRellenos(): Result<List<Relleno>> =
            resultado.map { it.rellenos }

        override suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanos> =
            resultado.mapCatching { it.config ?: error("Sin configuración") }

        override suspend fun obtenerCatalogoCompleto(): Result<CatalogoCompleto> = resultado
    }
}

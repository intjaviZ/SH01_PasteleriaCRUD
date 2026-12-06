package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.model.Sesion
import com.javiviz.sh01_pasteleriacrud.core.model.Usuario
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerPastelesUseCase
import com.javiviz.sh01_pasteleriacrud.features.login.domain.repository.LoginRepository
import com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase.ObservarSesionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.CambioVisibilidadPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.DireccionOrden
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.NuevaPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.OrdenPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPastelerias
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.DespublicarPublicacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ListarPasteleriasUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ListarPublicacionesUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.PublicarPublicacionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class PublicacionesViewModelTest {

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
    fun cliente_cargaPasteleriasYAplicaFiltrosYOrden() = runTest {
        val repo = FakePublicacionesRepository()
        val viewModel = crearViewModel(
            rol = Rol.CLIENTE,
            pasteleriaId = null,
            repo = repo
        )

        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.pastelerias.size)
        assertFalse(repo.ultimoFiltro!!.incluirInactivas)

        viewModel.onPasteleriaFiltroChange(4)
        advanceUntilIdle()
        assertEquals(4, repo.ultimoFiltro?.pasteleriaId)

        viewModel.onOrdenChange(OpcionOrdenPublicaciones.MENOR_PRECIO)
        advanceUntilIdle()
        assertEquals(OrdenPublicaciones.PRECIO, repo.ultimoFiltro?.orden)
        assertEquals(DireccionOrden.ASC, repo.ultimoFiltro?.direccion)
    }

    @Test
    fun repostera_incluyeInactivasDeSuPasteleriaYAlternaVisibilidad() = runTest {
        val repo = FakePublicacionesRepository()
        val viewModel = crearViewModel(
            rol = Rol.REPOSTERA,
            pasteleriaId = 4,
            repo = repo
        )

        advanceUntilIdle()

        assertEquals(4, repo.ultimoFiltro?.pasteleriaId)
        assertTrue(repo.ultimoFiltro!!.incluirInactivas)
        assertTrue(viewModel.uiState.value.pastelerias.isEmpty())

        val pub = viewModel.uiState.value.publicaciones.first()
        assertTrue(pub.activa)

        viewModel.alternarVisibilidad(pub)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.publicaciones.first().activa)
        assertEquals(1, repo.despublicarLlamadas)
    }

    private fun crearViewModel(
        rol: Rol,
        pasteleriaId: Int?,
        repo: FakePublicacionesRepository
    ): PublicacionesViewModel {
        val sesion = Sesion(
            accessToken = "jwt",
            expiraEn = Instant.now().plusSeconds(3600),
            usuario = Usuario(1, "Test", null, "test@test.com", rol, pasteleriaId, "Dulce Aroma")
        )
        val loginRepo = object : LoginRepository {
            override suspend fun login(email: String, password: String): Result<Sesion> = Result.success(sesion)
            override fun observarSesion(): Flow<Sesion?> = flowOf(sesion)
            override suspend fun cerrarSesion() = Unit
        }
        val catalogoRepo = object : CatalogoRepository {
            override suspend fun obtenerPasteles(): Result<List<PastelCatalogo>> =
                Result.success(listOf(PastelCatalogo(1, "Chocolate", true, BigDecimal("40"), true)))
            override suspend fun obtenerRellenos(): Result<List<Relleno>> = Result.success(emptyList())
            override suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanos> =
                Result.failure(IllegalStateException())
            override suspend fun obtenerCatalogoCompleto(): Result<CatalogoCompleto> =
                Result.failure(IllegalStateException())
        }
        return PublicacionesViewModel(
            listarPublicacionesUseCase = ListarPublicacionesUseCase(repo),
            listarPasteleriasUseCase = ListarPasteleriasUseCase(repo),
            obtenerPastelesUseCase = ObtenerPastelesUseCase(catalogoRepo),
            observarSesionUseCase = ObservarSesionUseCase(loginRepo),
            publicarPublicacionUseCase = PublicarPublicacionUseCase(repo),
            despublicarPublicacionUseCase = DespublicarPublicacionUseCase(repo)
        )
    }

    private class FakePublicacionesRepository : PublicacionesRepository {
        var ultimoFiltro: FiltroPublicaciones? = null
        var despublicarLlamadas: Int = 0

        private val publicacionBase = Publicacion(
            id = 10,
            pasteleriaId = 4,
            pasteleriaNombre = "Dulce Aroma",
            titulo = "Pastel Oreo",
            descripcion = "Con crema de queso",
            imagenUrl = "https://pasteleria.test/api/v1/imagenes/10",
            saborId = 1,
            saborNombre = "Chocolate",
            precioBasePorcion = BigDecimal("50.00"),
            activa = true,
            fechaPublicacion = Instant.parse("2026-11-15T14:00:00Z")
        )

        override suspend fun listarPastelerias(q: String?, page: Int, limit: Int): Result<PaginaPastelerias> =
            Result.success(
                PaginaPastelerias(
                    data = listOf(Pasteleria(4, "Dulce Aroma")),
                    page = 1,
                    limit = limit,
                    totalRegistros = 1,
                    totalPaginas = 1
                )
            )

        override suspend fun obtenerPasteleria(id: Int): Result<Pasteleria> =
            Result.success(Pasteleria(id, "Dulce Aroma"))

        override suspend fun listarPublicaciones(filtro: FiltroPublicaciones): Result<PaginaPublicaciones> {
            ultimoFiltro = filtro
            return Result.success(
                PaginaPublicaciones(
                    data = listOf(publicacionBase),
                    page = filtro.page,
                    limit = filtro.limit,
                    totalRegistros = 1,
                    totalPaginas = 1
                )
            )
        }

        override suspend fun obtenerPublicacion(id: Int): Result<Publicacion> = Result.success(publicacionBase)
        override suspend fun crearPublicacion(nueva: NuevaPublicacion): Result<Publicacion> = Result.success(publicacionBase)
        override suspend fun editarPublicacion(id: Int, edicion: EditarPublicacion): Result<Publicacion> = Result.success(publicacionBase)
        override suspend fun publicar(id: Int): Result<CambioVisibilidadPublicacion> =
            Result.success(CambioVisibilidadPublicacion(id = id, activa = true))
        override suspend fun despublicar(id: Int): Result<CambioVisibilidadPublicacion> {
            despublicarLlamadas++
            return Result.success(CambioVisibilidadPublicacion(id = id, activa = false))
        }
    }
}

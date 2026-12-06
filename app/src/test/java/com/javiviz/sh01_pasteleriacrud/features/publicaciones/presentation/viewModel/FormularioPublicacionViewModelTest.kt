package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.repository.ImagenProcesadorRepository
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.usecase.ProcesarImagenLocalUseCase
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.navigation.Rutas
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerConfiguracionTamanosUseCase
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerPastelesUseCase
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.ImagenSubida
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.repository.ImagenesRepository
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.usecase.SubirImagenUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.CambioVisibilidadPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.NuevaPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPastelerias
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.CrearPublicacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.EditarPublicacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ObtenerPublicacionDetalleUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class FormularioPublicacionViewModelTest {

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
    fun crearPublicacion_ejecutaFlujoEnDosPasosSubirImagenYCrear() = runTest {
        val imagenesRepo = FakeImagenesRepository()
        val pubRepo = FakePublicacionesCrudRepository()
        val vm = crearViewModel(SavedStateHandle(), imagenesRepo, pubRepo)
        advanceUntilIdle()

        vm.onTituloChange("Pastel de Fresa")
        vm.onDescripcionChange("Con crema batida")
        vm.onSaborChange(1)
        vm.onPorcionesChange(20)
        vm.onPrecioChange("25.00")
        vm.onImagenSeleccionada("content://media/picker/1")
        vm.onGuardarClick()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.guardadoExitoso)
        assertEquals(1, imagenesRepo.subidas)
        assertEquals(PropositoImagen.PUBLICACION, imagenesRepo.ultimoProposito)
        assertEquals(77, pubRepo.ultimaCreacion?.imagenId)
        assertEquals(20, pubRepo.ultimaCreacion?.porciones)
        assertEquals("Pastel de Fresa", pubRepo.ultimaCreacion?.titulo)
    }

    @Test
    fun editarSinCambiarImagen_noSubeFotoYEnviaPatchParcial() = runTest {
        val imagenesRepo = FakeImagenesRepository()
        val pubRepo = FakePublicacionesCrudRepository()
        val vm = crearViewModel(
            SavedStateHandle(mapOf(Rutas.ARG_PUBLICACION_ID to 10)),
            imagenesRepo,
            pubRepo
        )
        advanceUntilIdle()

        vm.onPrecioChange("55.50")
        vm.onGuardarClick()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.guardadoExitoso)
        assertEquals(0, imagenesRepo.subidas)
        assertNull(pubRepo.ultimaEdicion?.titulo)
        assertNull(pubRepo.ultimaEdicion?.imagenId)
        assertEquals(0, BigDecimal("55.50").compareTo(pubRepo.ultimaEdicion?.precioBasePorcion))
    }

    private fun crearViewModel(
        savedStateHandle: SavedStateHandle,
        imagenesRepo: FakeImagenesRepository,
        pubRepo: FakePublicacionesCrudRepository
    ): FormularioPublicacionViewModel {
        val catalogoRepo = object : CatalogoRepository {
            override suspend fun obtenerPasteles(): Result<List<PastelCatalogo>> =
                Result.success(listOf(PastelCatalogo(1, "Vainilla", true, BigDecimal("40"), true)))
            override suspend fun obtenerRellenos(): Result<List<Relleno>> = Result.success(emptyList())
            override suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanos> =
                Result.failure(DomainError.SinConexion)
            override suspend fun obtenerCatalogoCompleto(): Result<CatalogoCompleto> =
                Result.failure(DomainError.SinConexion)
        }
        val procesador = object : ImagenProcesadorRepository {
            override suspend fun procesarDesdeUri(
                uriString: String,
                formatosPermitidos: List<String>,
                tamanoMaximoBytes: Long
            ): Result<ImagenLocal> = Result.success(
                ImagenLocal(ByteArray(128), "foto.jpg", "image/jpeg")
            )
        }
        return FormularioPublicacionViewModel(
            savedStateHandle = savedStateHandle,
            obtenerPastelesUseCase = ObtenerPastelesUseCase(catalogoRepo),
            obtenerConfiguracionTamanosUseCase = ObtenerConfiguracionTamanosUseCase(catalogoRepo),
            obtenerPublicacionDetalleUseCase = ObtenerPublicacionDetalleUseCase(pubRepo),
            subirImagenUseCase = SubirImagenUseCase(
                procesarImagenLocalUseCase = ProcesarImagenLocalUseCase(
                    procesador,
                    ObtenerConfiguracionTamanosUseCase(catalogoRepo)
                ),
                imagenesRepository = imagenesRepo
            ),
            crearPublicacionUseCase = CrearPublicacionUseCase(pubRepo),
            editarPublicacionUseCase = EditarPublicacionUseCase(pubRepo)
        )
    }

    private class FakeImagenesRepository : ImagenesRepository {
        var subidas: Int = 0
        var ultimoProposito: PropositoImagen? = null

        override suspend fun subirImagen(
            imagen: ImagenLocal,
            proposito: PropositoImagen
        ): Result<ImagenSubida> {
            subidas++
            ultimoProposito = proposito
            return Result.success(
                ImagenSubida(
                    id = 77,
                    proposito = proposito,
                    url = "https://pasteleria.test/api/v1/imagenes/77",
                    tipoMime = imagen.tipoMime,
                    tamanoBytes = imagen.tamanoBytes,
                    fechaSubida = Instant.parse("2026-11-15T14:00:00Z")
                )
            )
        }
    }

    private class FakePublicacionesCrudRepository : PublicacionesRepository {
        var ultimaCreacion: NuevaPublicacion? = null
        var ultimaEdicion: EditarPublicacion? = null

        private val existente = Publicacion(
            id = 10,
            pasteleriaId = 4,
            pasteleriaNombre = "Dulce Aroma",
            titulo = "Pastel Clásico",
            descripcion = "Receta original",
            imagenUrl = "https://pasteleria.test/api/v1/imagenes/10",
            saborId = 1,
            saborNombre = "Vainilla",
            precioBasePorcion = BigDecimal("42.00"),
            activa = true,
            fechaPublicacion = Instant.parse("2026-11-15T14:00:00Z")
        )

        override suspend fun listarPastelerias(q: String?, page: Int, limit: Int): Result<PaginaPastelerias> =
            Result.success(PaginaPastelerias(emptyList(), 1, limit, 0, 1))
        override suspend fun obtenerPasteleria(id: Int): Result<Pasteleria> =
            Result.success(Pasteleria(id, "Dulce Aroma"))
        override suspend fun listarPublicaciones(filtro: FiltroPublicaciones): Result<PaginaPublicaciones> =
            Result.success(PaginaPublicaciones(listOf(existente), 1, 12, 1, 1))
        override suspend fun obtenerPublicacion(id: Int): Result<Publicacion> = Result.success(existente)
        override suspend fun crearPublicacion(nueva: NuevaPublicacion): Result<Publicacion> {
            ultimaCreacion = nueva
            return Result.success(existente.copy(titulo = nueva.titulo))
        }
        override suspend fun editarPublicacion(id: Int, edicion: EditarPublicacion): Result<Publicacion> {
            ultimaEdicion = edicion
            return Result.success(existente)
        }
        override suspend fun publicar(id: Int): Result<CambioVisibilidadPublicacion> =
            Result.success(CambioVisibilidadPublicacion(id, true))
        override suspend fun despublicar(id: Int): Result<CambioVisibilidadPublicacion> =
            Result.success(CambioVisibilidadPublicacion(id, false))
    }
}

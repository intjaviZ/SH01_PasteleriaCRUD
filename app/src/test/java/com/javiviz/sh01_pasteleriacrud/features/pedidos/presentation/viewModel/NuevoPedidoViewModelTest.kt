package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.repository.ImagenProcesadorRepository
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.usecase.ProcesarImagenLocalUseCase
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.UbicacionActual
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.repository.LocationRepository
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase.BuscarDireccionesUseCase
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase.ObtenerDireccionDeCoordenadasUseCase
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase.ObtenerUbicacionUseCase
import com.javiviz.sh01_pasteleriacrud.core.navigation.Rutas
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerConfiguracionTamanosUseCase
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerPastelesUseCase
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerRellenosUseCase
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.ImagenSubida
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.repository.ImagenesRepository
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.usecase.SubirImagenUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.CambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.FiltroPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.MetodoPago
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PaginaPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.CrearPedidoUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.CambioVisibilidadPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.NuevaPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPastelerias
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ListarPasteleriasUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class NuevoPedidoViewModelTest {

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
    fun pedidoADomicilioSinImagen_activaCotizacionYOcultaTotalFijo() = runTest {
        val vm = crearViewModel(SavedStateHandle())
        advanceUntilIdle()

        vm.onPastelChange(0, 1)
        vm.onPorcionesChange(0, 20)
        assertFalse(vm.uiState.value.requiereCotizacion)
        assertNotNull(vm.uiState.value.totalEstimado)

        vm.onTipoEntregaChange(TipoEntrega.DOMICILIO)

        assertTrue(vm.uiState.value.requiereCotizacion)
        assertNull(vm.uiState.value.totalEstimado)
    }

    @Test
    fun buscadorDeDireccionesYSeleccion_guardaDireccionLegibleYCoordenadasInternas() = runTest {
        val vm = crearViewModel(SavedStateHandle())
        advanceUntilIdle()

        vm.onTipoEntregaChange(TipoEntrega.DOMICILIO)
        vm.onDireccionChange("Av. Central")
        advanceTimeBy(500)
        advanceUntilIdle()

        val sugerencias = vm.uiState.value.sugerenciasDireccion
        assertEquals(1, sugerencias.size)

        vm.onSugerenciaDireccionClick(sugerencias.first())

        assertEquals("Av. Central 123, Centro, Tuxtla Gutiérrez", vm.uiState.value.direccionTexto)
        assertEquals(16.7531, vm.uiState.value.latitud)
        assertEquals(-93.1161, vm.uiState.value.longitud)
        assertTrue(vm.uiState.value.ubicacionConfirmada)
        assertTrue(vm.uiState.value.sugerenciasDireccion.isEmpty())
    }

    @Test
    fun usarUbicacionActual_traduceCoordenadasADireccionLegible() = runTest {
        val vm = crearViewModel(SavedStateHandle())
        advanceUntilIdle()

        vm.onTipoEntregaChange(TipoEntrega.DOMICILIO)
        vm.obtenerUbicacionActual()
        advanceUntilIdle()

        assertEquals("Calle 5a Norte 45, Terán, Tuxtla Gutiérrez", vm.uiState.value.direccionTexto)
        assertEquals(16.7531, vm.uiState.value.latitud)
        assertEquals(-93.1161, vm.uiState.value.longitud)
        assertTrue(vm.uiState.value.ubicacionConfirmada)
    }

    @Test
    fun precargaDesdePublicacion_conservaImagenPorcionesYRecalculaTotalAlCambiarPorciones() = runTest {
        val imagenUrl = "https://pasteleria.test/api/v1/imagenes/90"
        val handle = SavedStateHandle(
            mapOf(
                Rutas.ARG_PASTELERIA_ID to 4,
                Rutas.ARG_PUBLICACION_ID to 7,
                Rutas.ARG_SABOR_ID to 1,
                Rutas.ARG_PORCIONES to 10,
                Rutas.ARG_PRECIO_BASE to "25.00",
                Rutas.ARG_PUBLICACION_TITULO to Rutas.codificar("Pastel Selva Negra"),
                Rutas.ARG_PUBLICACION_IMAGEN_URL to Rutas.codificar(imagenUrl)
            )
        )
        val vm = crearViewModel(handle)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.pasteleriaBloqueada)
        assertEquals(4, vm.uiState.value.pasteleriaId)
        val item = vm.uiState.value.items.first()
        assertEquals(7, item.publicacionId)
        assertEquals(10, item.porciones)
        assertEquals(imagenUrl, item.publicacionImagenUrl)
        assertEquals("Pastel Selva Negra", item.publicacionTitulo)
        assertEquals(0, BigDecimal("250.00").compareTo(vm.uiState.value.totalEstimado))

        // Al cambiar de 10 a 20 porciones, recalcula con base en el precio por porción de la publicación ($25 × 20 = $500).
        vm.onPorcionesChange(0, 20)
        assertEquals(0, BigDecimal("500.00").compareTo(vm.uiState.value.totalEstimado))
    }

    private fun crearViewModel(savedStateHandle: SavedStateHandle): NuevoPedidoViewModel {
        val config = ConfiguracionTamanos(
            porcionesMinimas = 10,
            porcionesMaximas = 100,
            multiplo = 10,
            opcionesPorciones = listOf(10, 20, 30),
            umbralDistribucion = 50,
            dedicatoriaMaxCaracteres = 50,
            margenMinimoEntregaHoras = 48
        )
        val catalogoRepo = object : CatalogoRepository {
            override suspend fun obtenerPasteles(): Result<List<PastelCatalogo>> =
                Result.success(listOf(PastelCatalogo(1, "Chocolate", true, BigDecimal("45"), true)))
            override suspend fun obtenerRellenos(): Result<List<Relleno>> =
                Result.success(listOf(Relleno(1, "Fresa", true)))
            override suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanos> =
                Result.success(config)
            override suspend fun obtenerCatalogoCompleto(): Result<CatalogoCompleto> =
                Result.success(CatalogoCompleto(emptyList(), emptyList(), config, false))
        }
        val publicacionesRepo = object : PublicacionesRepository {
            override suspend fun listarPastelerias(q: String?, page: Int, limit: Int): Result<PaginaPastelerias> =
                Result.success(PaginaPastelerias(listOf(Pasteleria(4, "Dulce Aroma")), 1, limit, 1, 1))
            override suspend fun obtenerPasteleria(id: Int): Result<Pasteleria> =
                Result.success(Pasteleria(4, "Dulce Aroma"))
            override suspend fun listarPublicaciones(filtro: FiltroPublicaciones): Result<PaginaPublicaciones> =
                Result.success(PaginaPublicaciones(emptyList(), 1, 12, 0, 1))
            override suspend fun obtenerPublicacion(id: Int): Result<Publicacion> =
                Result.failure(IllegalStateException())
            override suspend fun crearPublicacion(nueva: NuevaPublicacion): Result<Publicacion> =
                Result.failure(IllegalStateException())
            override suspend fun editarPublicacion(id: Int, edicion: EditarPublicacion): Result<Publicacion> =
                Result.failure(IllegalStateException())
            override suspend fun publicar(id: Int): Result<CambioVisibilidadPublicacion> =
                Result.failure(IllegalStateException())
            override suspend fun despublicar(id: Int): Result<CambioVisibilidadPublicacion> =
                Result.failure(IllegalStateException())
        }
        val locationRepo = object : LocationRepository {
            override fun tienePermisoUbicacion(): Boolean = true
            override suspend fun obtenerUbicacionActual(): Result<UbicacionActual> =
                Result.success(UbicacionActual(16.7531, -93.1161))
            override suspend fun buscarDirecciones(
                consulta: String,
                latBias: Double?,
                lngBias: Double?
            ): Result<List<SugerenciaDireccion>> = Result.success(
                listOf(
                    SugerenciaDireccion(
                        titulo = "Av. Central 123",
                        subtitulo = "Centro, Tuxtla Gutiérrez",
                        direccionCompleta = "Av. Central 123, Centro, Tuxtla Gutiérrez",
                        latitud = 16.7531,
                        longitud = -93.1161
                    )
                )
            )
            override suspend fun obtenerDireccionDeCoordenadas(
                latitud: Double,
                longitud: Double
            ): Result<String?> = Result.success("Calle 5a Norte 45, Terán, Tuxtla Gutiérrez")
        }
        val imagenProcesadorRepo = object : ImagenProcesadorRepository {
            override suspend fun procesarDesdeUri(
                uriString: String,
                formatosPermitidos: List<String>,
                tamanoMaximoBytes: Long
            ): Result<ImagenLocal> = Result.success(ImagenLocal(ByteArray(10), "ref.jpg", "image/jpeg"))
        }
        val imagenesRepo = object : ImagenesRepository {
            override suspend fun subirImagen(
                imagen: ImagenLocal,
                proposito: PropositoImagen
            ): Result<ImagenSubida> = Result.success(
                ImagenSubida(90, proposito, "https://pasteleria.test/api/v1/imagenes/90", "image/jpeg", 10L, Instant.now())
            )
        }
        val pedidosRepo = object : PedidosRepository {
            override suspend fun listar(filtro: FiltroPedidos): Result<PaginaPedidos> =
                Result.success(PaginaPedidos(emptyList(), 1, 20, 0, 1))
            override suspend fun crear(pedido: NuevoPedido): Result<Pedido> = Result.success(
                Pedido(1, 1, null, null, Instant.now(), pedido.fechaEntregaEsperada, EstadoPedido.PENDIENTE_PRECIO, null, MetodoPago.EFECTIVO_FISICO, pedido.tipoEntrega, pedido.direccionEntrega, pedido.notasEntrega, null, null, null, emptyList())
            )
            override suspend fun obtenerPorId(id: Int): Result<Pedido> = Result.failure(IllegalStateException())
            override suspend fun cotizar(id: Int, precioFinal: BigDecimal, notasCotizacion: String?): Result<CambioEstadoPedido> =
                Result.failure(IllegalStateException())
            override suspend fun aceptarCotizacion(id: Int, totalAceptado: BigDecimal): Result<CambioEstadoPedido> =
                Result.failure(IllegalStateException())
            override suspend fun pagar(id: Int, montoRecibido: BigDecimal?): Result<CambioEstadoPedido> =
                Result.failure(IllegalStateException())
            override suspend fun entregar(id: Int): Result<CambioEstadoPedido> =
                Result.failure(IllegalStateException())
            override suspend fun cancelar(id: Int, motivo: String?): Result<CambioEstadoPedido> =
                Result.failure(IllegalStateException())
        }

        return NuevoPedidoViewModel(
            savedStateHandle = savedStateHandle,
            listarPasteleriasUseCase = ListarPasteleriasUseCase(publicacionesRepo),
            obtenerPastelesUseCase = ObtenerPastelesUseCase(catalogoRepo),
            obtenerRellenosUseCase = ObtenerRellenosUseCase(catalogoRepo),
            obtenerConfiguracionTamanosUseCase = ObtenerConfiguracionTamanosUseCase(catalogoRepo),
            obtenerUbicacionUseCase = ObtenerUbicacionUseCase(locationRepo),
            buscarDireccionesUseCase = BuscarDireccionesUseCase(locationRepo),
            obtenerDireccionDeCoordenadasUseCase = ObtenerDireccionDeCoordenadasUseCase(locationRepo),
            subirImagenUseCase = SubirImagenUseCase(
                ProcesarImagenLocalUseCase(imagenProcesadorRepo, ObtenerConfiguracionTamanosUseCase(catalogoRepo)),
                imagenesRepo
            ),
            crearPedidoUseCase = CrearPedidoUseCase(pedidosRepo)
        )
    }
}

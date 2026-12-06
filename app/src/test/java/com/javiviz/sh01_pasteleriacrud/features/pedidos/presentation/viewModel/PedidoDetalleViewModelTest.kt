package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.navigation.Rutas
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.CambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.FiltroPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.MetodoPago
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PaginaPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.AceptarCotizacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.CancelarPedidoUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.CotizarPedidoUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.EntregarPedidoUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.ObtenerPedidoDetalleUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.PagarPedidoUseCase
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
class PedidoDetalleViewModelTest {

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
    fun reposteraCotizaPedido_actualizaEstadoATotalCotizado() = runTest {
        val repo = FakePedidosDetalleRepository(
            pedidoActual = pedidoBase(EstadoPedido.PENDIENTE_PRECIO, total = null)
        )
        val vm = crearViewModel(repo)
        advanceUntilIdle()

        vm.abrirDialogo(DialogoPedido.COTIZAR)
        vm.confirmarCotizacion("1450.50", "Incluye figura en fondant")
        advanceUntilIdle()

        assertEquals(EstadoPedido.COTIZADO, vm.uiState.value.pedido?.estado)
        assertEquals(0, BigDecimal("1450.50").compareTo(vm.uiState.value.pedido?.totalEstimado))
        assertNull(vm.uiState.value.dialogo)
        assertTrue(vm.uiState.value.pedidoModificado)
    }

    @Test
    fun clienteAceptaCotizacionCon409CotizacionCambiada_refrescaPedidoYMuestraNuevoPrecio() = runTest {
        val repo = FakePedidosDetalleRepository(
            pedidoActual = pedidoBase(EstadoPedido.COTIZADO, total = BigDecimal("1200.00")),
            errorAceptar = DomainError.CotizacionCambiada("El precio cambió."),
            pedidoActualizadoEnServidor = pedidoBase(EstadoPedido.COTIZADO, total = BigDecimal("1350.00"))
        )
        val vm = crearViewModel(repo)
        advanceUntilIdle()

        vm.abrirDialogo(DialogoPedido.ACEPTAR_COTIZACION)
        vm.confirmarAceptarCotizacion()
        advanceUntilIdle()

        assertEquals(0, BigDecimal("1350.00").compareTo(vm.uiState.value.pedido?.totalEstimado))
        assertNull(vm.uiState.value.dialogo)
        assertTrue(vm.uiState.value.mensaje?.contains("actualizó") == true)
        assertTrue(vm.uiState.value.pedidoModificado)
    }

    private fun crearViewModel(repo: PedidosRepository): PedidoDetalleViewModel =
        PedidoDetalleViewModel(
            savedStateHandle = SavedStateHandle(mapOf(Rutas.ARG_PEDIDO_ID to 302)),
            obtenerPedidoDetalleUseCase = ObtenerPedidoDetalleUseCase(repo),
            cotizarPedidoUseCase = CotizarPedidoUseCase(repo),
            aceptarCotizacionUseCase = AceptarCotizacionUseCase(repo),
            pagarPedidoUseCase = PagarPedidoUseCase(repo),
            entregarPedidoUseCase = EntregarPedidoUseCase(repo),
            cancelarPedidoUseCase = CancelarPedidoUseCase(repo)
        )

    private fun pedidoBase(estado: EstadoPedido, total: BigDecimal?): Pedido = Pedido(
        id = 302,
        clienteId = 10,
        cliente = null,
        fechaCreacion = Instant.parse("2026-11-10T10:00:00Z"),
        fechaEntregaEsperada = Instant.parse("2026-11-15T14:00:00Z"),
        estado = estado,
        totalEstimado = total,
        metodoPago = MetodoPago.EFECTIVO_FISICO,
        notasEntrega = null,
        items = emptyList()
    )

    private class FakePedidosDetalleRepository(
        private var pedidoActual: Pedido,
        private val errorAceptar: Throwable? = null,
        private val pedidoActualizadoEnServidor: Pedido? = null
    ) : PedidosRepository {

        override suspend fun obtenerPorId(id: Int): Result<Pedido> = Result.success(pedidoActual)

        override suspend fun cotizar(
            id: Int,
            precioFinal: BigDecimal,
            notasCotizacion: String?
        ): Result<CambioEstadoPedido> {
            pedidoActual = pedidoActual.copy(
                estado = EstadoPedido.COTIZADO,
                totalEstimado = precioFinal,
                notasCotizacion = notasCotizacion
            )
            return Result.success(
                CambioEstadoPedido(
                    id = id,
                    estado = EstadoPedido.COTIZADO,
                    fechaCambio = Instant.now(),
                    totalEstimado = precioFinal,
                    notasCotizacion = notasCotizacion
                )
            )
        }

        override suspend fun aceptarCotizacion(
            id: Int,
            totalAceptado: BigDecimal
        ): Result<CambioEstadoPedido> {
            if (errorAceptar != null) {
                if (pedidoActualizadoEnServidor != null) {
                    pedidoActual = pedidoActualizadoEnServidor
                }
                return Result.failure(errorAceptar)
            }
            pedidoActual = pedidoActual.copy(estado = EstadoPedido.ORDENADO)
            return Result.success(
                CambioEstadoPedido(id = id, estado = EstadoPedido.ORDENADO, fechaCambio = Instant.now())
            )
        }

        override suspend fun listar(filtro: FiltroPedidos): Result<PaginaPedidos> =
            Result.success(PaginaPedidos(emptyList(), 1, 20, 0, 1))
        override suspend fun crear(pedido: NuevoPedido): Result<Pedido> = Result.success(pedidoActual)
        override suspend fun pagar(id: Int, montoRecibido: BigDecimal?): Result<CambioEstadoPedido> =
            Result.success(CambioEstadoPedido(id, EstadoPedido.PAGADO, Instant.now()))
        override suspend fun entregar(id: Int): Result<CambioEstadoPedido> =
            Result.success(CambioEstadoPedido(id, EstadoPedido.ENTREGADO, Instant.now()))
        override suspend fun cancelar(id: Int, motivo: String?): Result<CambioEstadoPedido> =
            Result.success(CambioEstadoPedido(id, EstadoPedido.CANCELADO, Instant.now()))
    }
}

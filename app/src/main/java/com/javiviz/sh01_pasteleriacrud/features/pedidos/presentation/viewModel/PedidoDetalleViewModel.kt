package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.navigation.Rutas
import com.javiviz.sh01_pasteleriacrud.core.ui.mensajeParaUsuario
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.CambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.AceptarCotizacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.CancelarPedidoUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.CotizarPedidoUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.EntregarPedidoUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.ObtenerPedidoDetalleUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.PagarPedidoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

/**
 * Detalle de un pedido y sus operaciones de estado v1.3 (cotizar, aceptar cotización, pagar, entregar y cancelar).
 */
@HiltViewModel
class PedidoDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerPedidoDetalleUseCase: ObtenerPedidoDetalleUseCase,
    private val cotizarPedidoUseCase: CotizarPedidoUseCase,
    private val aceptarCotizacionUseCase: AceptarCotizacionUseCase,
    private val pagarPedidoUseCase: PagarPedidoUseCase,
    private val entregarPedidoUseCase: EntregarPedidoUseCase,
    private val cancelarPedidoUseCase: CancelarPedidoUseCase
) : ViewModel() {

    private val pedidoId: Int = savedStateHandle.get<Int>(Rutas.ARG_PEDIDO_ID) ?: -1

    private val _uiState = MutableStateFlow(PedidoDetalleUiState())
    val uiState: StateFlow<PedidoDetalleUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            obtenerPedidoDetalleUseCase(pedidoId).fold(
                onSuccess = { pedido ->
                    _uiState.update { it.copy(cargando = false, pedido = pedido) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(cargando = false, error = error.mensajeParaUsuario()) }
                }
            )
        }
    }

    fun abrirDialogo(dialogo: DialogoPedido) {
        _uiState.update { it.copy(dialogo = dialogo, errorAccion = null) }
    }

    fun cerrarDialogo() {
        if (_uiState.value.procesando) return
        _uiState.update { it.copy(dialogo = null, errorAccion = null) }
    }

    fun confirmarCotizacion(precioTexto: String, notasTexto: String) {
        val precio = precioTexto.trim().replace(',', '.').toBigDecimalOrNull()
        val decimales = precio?.stripTrailingZeros()?.scale()?.coerceAtLeast(0) ?: 0
        when {
            precioTexto.isBlank() -> {
                _uiState.update { it.copy(errorAccion = "Ingresa el precio final de la cotización.") }
                return
            }
            precio == null || precio <= BigDecimal.ZERO -> {
                _uiState.update { it.copy(errorAccion = "Ingresa un precio válido mayor a 0.") }
                return
            }
            decimales > 2 -> {
                _uiState.update { it.copy(errorAccion = "Usa como máximo 2 decimales.") }
                return
            }
            notasTexto.trim().length > 300 -> {
                _uiState.update { it.copy(errorAccion = "Las notas no pueden superar 300 caracteres.") }
                return
            }
        }
        ejecutar("Cotización enviada al cliente.") {
            cotizarPedidoUseCase(pedidoId, precio, notasTexto.trim().ifEmpty { null })
        }
    }

    fun confirmarAceptarCotizacion() {
        val total = _uiState.value.pedido?.totalEstimado ?: run {
            _uiState.update { it.copy(errorAccion = "No hay un precio cotizado disponible.") }
            return
        }
        ejecutar("Cotización aceptada. Tu pedido pasó a Ordenado.") {
            aceptarCotizacionUseCase(pedidoId, total)
        }
    }

    fun confirmarPago(montoTexto: String) {
        val monto = montoTexto.trim().replace(',', '.').toBigDecimalOrNull()
        if (montoTexto.isNotBlank() && monto == null) {
            _uiState.update { it.copy(errorAccion = "Ingresa un monto válido.") }
            return
        }
        ejecutar("Pago registrado.") { pagarPedidoUseCase(pedidoId, monto) }
    }

    fun confirmarEntrega() {
        ejecutar("Pedido marcado como entregado.") { entregarPedidoUseCase(pedidoId) }
    }

    fun confirmarCancelacion(motivo: String) {
        ejecutar("Pedido cancelado.") { cancelarPedidoUseCase(pedidoId, motivo) }
    }

    fun consumirMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    fun consumirModificado() {
        _uiState.update { it.copy(pedidoModificado = false) }
    }

    private fun ejecutar(
        mensajeExito: String,
        operacion: suspend () -> Result<CambioEstadoPedido>
    ) {
        if (_uiState.value.procesando) return
        _uiState.update { it.copy(procesando = true, errorAccion = null) }

        viewModelScope.launch {
            operacion().fold(
                onSuccess = { cambio ->
                    val actualizado = obtenerPedidoDetalleUseCase(pedidoId).getOrNull()
                    _uiState.update { s ->
                        s.copy(
                            procesando = false,
                            dialogo = null,
                            pedido = actualizado ?: s.pedido?.copy(
                                estado = cambio.estado,
                                totalEstimado = cambio.totalEstimado ?: s.pedido.totalEstimado,
                                notasCotizacion = cambio.notasCotizacion ?: s.pedido.notasCotizacion
                            ),
                            mensaje = mensajeExito,
                            pedidoModificado = true
                        )
                    }
                },
                onFailure = { error ->
                    val requiereRefresco = error is DomainError.TransicionInvalida ||
                        error is DomainError.CotizacionCambiada
                    val actualizado = if (requiereRefresco) {
                        obtenerPedidoDetalleUseCase(pedidoId).getOrNull()
                    } else null

                    val esCotizacionCambiada = error is DomainError.CotizacionCambiada
                    _uiState.update { s ->
                        s.copy(
                            procesando = false,
                            dialogo = if (esCotizacionCambiada && actualizado != null) null else s.dialogo,
                            pedido = actualizado ?: s.pedido,
                            errorAccion = if (esCotizacionCambiada && actualizado != null) null else error.mensajeParaUsuario(),
                            mensaje = if (esCotizacionCambiada && actualizado != null) {
                                "La cotización se actualizó. Revisa el nuevo precio antes de aceptar."
                            } else s.mensaje,
                            pedidoModificado = s.pedidoModificado || actualizado != null
                        )
                    }
                }
            )
        }
    }
}

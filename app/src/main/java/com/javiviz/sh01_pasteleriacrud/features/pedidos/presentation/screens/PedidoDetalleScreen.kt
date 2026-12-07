package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.ClienteResumen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.DireccionEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.DistribucionTorta
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.ItemPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.MetodoPago
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.AccionesPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.AceptarCotizacionDialog
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.CancelarDialog
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.CotizarDialog
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.EntregarDialog
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.PagarDialog
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.PedidoDetalleContenido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.tieneAccionesDisponibles
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.DialogoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.PedidoDetalleViewModel
import com.javiviz.sh01_pasteleriacrud.ui.theme.SH01_PasteleriaCRUDTheme
import java.math.BigDecimal
import java.time.Instant

/**
 * Detalle de un pedido v1.3 para ambos roles.
 */
@Composable
fun PedidoDetalleScreen(
    rol: Rol,
    onPedidoModificado: () -> Unit,
    viewModel: PedidoDetalleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val pedido = uiState.pedido
    val error = uiState.error

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
            viewModel.consumirMensaje()
        }
    }

    LaunchedEffect(uiState.pedidoModificado) {
        if (uiState.pedidoModificado) {
            onPedidoModificado()
            viewModel.consumirModificado()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            pedido == null && uiState.cargando -> EstadoCargando()

            pedido == null -> EstadoError(
                mensaje = error ?: "No se pudo cargar el pedido.",
                onReintentar = viewModel::cargar
            )

            else -> PedidoDetalleLayout(
                pedido = pedido,
                rol = rol,
                procesando = uiState.procesando,
                onAbrirEnMaps = { lat, lng -> context.abrirEnGoogleMaps(lat, lng) },
                onCotizar = { viewModel.abrirDialogo(DialogoPedido.COTIZAR) },
                onAceptarCotizacion = { viewModel.abrirDialogo(DialogoPedido.ACEPTAR_COTIZACION) },
                onPagar = { viewModel.abrirDialogo(DialogoPedido.PAGAR) },
                onEntregar = { viewModel.abrirDialogo(DialogoPedido.ENTREGAR) },
                onCancelar = { viewModel.abrirDialogo(DialogoPedido.CANCELAR) }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (pedido != null) {
        when (uiState.dialogo) {
            DialogoPedido.COTIZAR -> CotizarDialog(
                precioActual = pedido.totalEstimado,
                notasActuales = pedido.notasCotizacion,
                esRecotizacion = pedido.estado == EstadoPedido.COTIZADO,
                error = uiState.errorAccion,
                procesando = uiState.procesando,
                onConfirmar = viewModel::confirmarCotizacion,
                onDismiss = viewModel::cerrarDialogo
            )

            DialogoPedido.ACEPTAR_COTIZACION -> pedido.totalEstimado?.let { total ->
                AceptarCotizacionDialog(
                    totalCotizado = total,
                    notasCotizacion = pedido.notasCotizacion,
                    error = uiState.errorAccion,
                    procesando = uiState.procesando,
                    onConfirmar = viewModel::confirmarAceptarCotizacion,
                    onDismiss = viewModel::cerrarDialogo
                )
            }

            DialogoPedido.PAGAR -> pedido.totalEstimado?.let { total ->
                PagarDialog(
                    total = total,
                    error = uiState.errorAccion,
                    procesando = uiState.procesando,
                    onConfirmar = viewModel::confirmarPago,
                    onDismiss = viewModel::cerrarDialogo
                )
            }

            DialogoPedido.ENTREGAR -> EntregarDialog(
                error = uiState.errorAccion,
                procesando = uiState.procesando,
                onConfirmar = viewModel::confirmarEntrega,
                onDismiss = viewModel::cerrarDialogo
            )

            DialogoPedido.CANCELAR -> CancelarDialog(
                error = uiState.errorAccion,
                procesando = uiState.procesando,
                onConfirmar = viewModel::confirmarCancelacion,
                onDismiss = viewModel::cerrarDialogo
            )

            null -> Unit
        }
    }
}

@Composable
private fun PedidoDetalleLayout(
    pedido: Pedido,
    rol: Rol,
    procesando: Boolean,
    onAbrirEnMaps: (latitud: Double, longitud: Double) -> Unit,
    onCotizar: () -> Unit,
    onAceptarCotizacion: () -> Unit,
    onPagar: () -> Unit,
    onEntregar: () -> Unit,
    onCancelar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val hayAcciones = tieneAccionesDisponibles(pedido.estado, rol)

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PedidoDetalleContenido(
                pedido = pedido,
                rol = rol,
                onAbrirEnMaps = onAbrirEnMaps
            )

            if (rol == Rol.CLIENTE && pedido.estado == EstadoPedido.PENDIENTE_PRECIO) {
                BannerMensaje(
                    texto = "Tu pedido está siendo revisado por la repostera para definir el precio final.",
                    esError = false
                )
            }

            if (rol == Rol.CLIENTE && pedido.estado == EstadoPedido.PAGADO) {
                BannerMensaje(
                    texto = "Tu pedido ya está pagado. Si necesitas cancelarlo, comunícate con la repostera.",
                    esError = false
                )
            }
        }

        if (hayAcciones) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colores.surfaceContainerLowest
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = colores.outlineVariant)
                    AccionesPedido(
                        estado = pedido.estado,
                        rol = rol,
                        procesando = procesando,
                        onCotizar = onCotizar,
                        onAceptarCotizacion = onAceptarCotizacion,
                        onPagar = onPagar,
                        onEntregar = onEntregar,
                        onCancelar = onCancelar,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

private fun Context.abrirEnGoogleMaps(latitud: Double, longitud: Double) {
    val geoIntent = Intent(Intent.ACTION_VIEW, "geo:$latitud,$longitud?q=$latitud,$longitud".toUri())
    val abierto = runCatching { startActivity(geoIntent) }.isSuccess
    if (!abierto) {
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            "https://maps.google.com/?q=$latitud,$longitud".toUri()
        )
        runCatching { startActivity(webIntent) }
    }
}

@Preview(showBackground = true)
@Composable
private fun PedidoDetalleDomicilioPreview() {
    SH01_PasteleriaCRUDTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            PedidoDetalleLayout(
                pedido = Pedido(
                    id = 4,
                    clienteId = 2,
                    cliente = ClienteResumen(id = 2, nombre = "Majito", telefono = "6241230613"),
                    fechaCreacion = Instant.parse("2026-11-09T18:35:00Z"),
                    fechaEntregaEsperada = Instant.parse("2026-11-15T00:00:00Z"),
                    estado = EstadoPedido.ORDENADO,
                    totalEstimado = BigDecimal("500.00"),
                    metodoPago = MetodoPago.EFECTIVO_FISICO,
                    tipoEntrega = TipoEntrega.DOMICILIO,
                    direccionEntrega = DireccionEntrega(
                        direccion = "Av. Paseo de los Marinos #142, Centro",
                        referencias = null,
                        latitud = 22.8905,
                        longitud = -109.9167
                    ),
                    notasEntrega = null,
                    items = listOf(
                        ItemPedido(
                            id = 1,
                            pastelId = 1,
                            pastelNombre = "3 leches",
                            rellenoId = 1,
                            rellenoNombre = "Oreo",
                            porcionesTotales = 20,
                            precioUnitario = BigDecimal("25.00"),
                            colorPrimario = "#CE93D8",
                            colorSecundario = "#90CAF9",
                            dedicatoria = "feliz cumpleaños",
                            distribucion = listOf(DistribucionTorta(cantidad = 1, porcionesTorta = 20))
                        )
                    )
                ),
                rol = Rol.REPOSTERA,
                procesando = false,
                onAbrirEnMaps = { _, _ -> },
                onCotizar = {},
                onAceptarCotizacion = {},
                onPagar = {},
                onEntregar = {},
                onCancelar = {}
            )
        }
    }
}

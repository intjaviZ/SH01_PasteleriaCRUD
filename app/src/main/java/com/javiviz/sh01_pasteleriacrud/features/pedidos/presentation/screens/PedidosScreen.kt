package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoVacio
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.MetodoPago
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PedidoResumen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.FiltroEstadosRow
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.PedidoResumenCard
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.PedidosUiState
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.PedidosViewModel
import com.javiviz.sh01_pasteleriacrud.ui.theme.SH01_PasteleriaCRUDTheme
import java.math.BigDecimal
import java.time.Instant

/**
 * Lista de pedidos para los dos roles:
 *  - CLIENTE: "Mis pedidos", botón para crear uno nuevo.
 *  - REPOSTERA: "Pedidos de clientes", pastelería + conteo en badge, cliente y marca de entregas de hoy.
 */
@Composable
fun PedidosScreen(
    rol: Rol,
    refrescar: Boolean,
    onRefrescado: () -> Unit,
    onPedidoClick: (Int) -> Unit,
    onNuevoPedido: () -> Unit,
    pasteleriaNombre: String? = null,
    viewModel: PedidosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Cuando el detalle o el formulario modifican un pedido, avisan por aquí para recargar la lista.
    LaunchedEffect(refrescar) {
        if (refrescar) {
            viewModel.recargar()
            onRefrescado()
        }
    }

    PedidosContenido(
        rol = rol,
        pasteleriaNombre = pasteleriaNombre,
        uiState = uiState,
        onFiltroEstadoChange = viewModel::onFiltroEstadoChange,
        onFiltroTipoEntregaChange = viewModel::onFiltroTipoEntregaChange,
        onRecargar = viewModel::recargar,
        onCargarMas = viewModel::cargarMas,
        onPedidoClick = onPedidoClick,
        onNuevoPedido = onNuevoPedido
    )
}

@Composable
private fun PedidosContenido(
    rol: Rol,
    pasteleriaNombre: String?,
    uiState: PedidosUiState,
    onFiltroEstadoChange: (EstadoPedido?) -> Unit,
    onFiltroTipoEntregaChange: (TipoEntrega?) -> Unit,
    onRecargar: () -> Unit,
    onCargarMas: () -> Unit,
    onPedidoClick: (Int) -> Unit,
    onNuevoPedido: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val esCliente = rol == Rol.CLIENTE
    val error = uiState.error

    val textoBadge = when {
        uiState.cargando && uiState.pedidos.isEmpty() -> null
        error != null && uiState.pedidos.isEmpty() -> null
        !esCliente && !pasteleriaNombre.isNullOrBlank() -> "$pasteleriaNombre · ${uiState.totalRegistros}"
        uiState.totalRegistros == 1 -> "1 pedido"
        else -> "${uiState.totalRegistros} pedidos"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (esCliente) "Mis pedidos" else "Pedidos de clientes",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colores.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (textoBadge != null) {
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colores.primaryContainer,
                        contentColor = colores.onPrimaryContainer
                    ) {
                        Text(
                            text = textoBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            FiltroEstadosRow(
                seleccionado = uiState.estadoFiltro,
                tipoEntregaSeleccionado = uiState.tipoEntregaFiltro,
                onSeleccionarEstado = onFiltroEstadoChange,
                onSeleccionarTipoEntrega = onFiltroTipoEntregaChange
            )
            Spacer(Modifier.height(12.dp))

            if (uiState.cargando && uiState.pedidos.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when {
                uiState.cargando && uiState.pedidos.isEmpty() -> EstadoCargando()

                error != null && uiState.pedidos.isEmpty() ->
                    EstadoError(mensaje = error, onReintentar = onRecargar)

                uiState.pedidos.isEmpty() -> {
                    if (esCliente && uiState.estadoFiltro == null && uiState.tipoEntregaFiltro == null) {
                        EstadoVacio(
                            titulo = "Aún no tienes pedidos",
                            mensaje = "Elige un pastel, sus porciones y la fecha de entrega.",
                            accion = { Button(onClick = onNuevoPedido) { Text("Hacer mi primer pedido") } }
                        )
                    } else {
                        EstadoVacio(
                            titulo = "Sin resultados",
                            mensaje = "No hay pedidos con este filtro."
                        )
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = if (esCliente) 88.dp else 16.dp // espacio para el botón flotante
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.pedidos, key = { it.id }) { pedido ->
                        PedidoResumenCard(
                            pedido = pedido,
                            rol = rol,
                            onClick = { onPedidoClick(pedido.id) }
                        )
                    }

                    if (uiState.hayMas) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                if (uiState.cargandoMas) {
                                    CircularProgressIndicator()
                                } else {
                                    OutlinedButton(onClick = onCargarMas) { Text("Cargar más") }
                                }
                            }
                        }
                    }

                    if (error != null) {
                        item {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = colores.error
                            )
                        }
                    }
                }
            }
        }

        if (esCliente) {
            ExtendedFloatingActionButton(
                onClick = onNuevoPedido,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo pedido") },
                containerColor = colores.primary,
                contentColor = colores.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PedidosClientesPreview() {
    SH01_PasteleriaCRUDTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            PedidosContenido(
                rol = Rol.REPOSTERA,
                pasteleriaNombre = "Dulce Ciruela",
                uiState = PedidosUiState(
                    pedidos = listOf(
                        PedidoResumen(
                            id = 4,
                            clienteId = 2,
                            fechaCreacion = Instant.parse("2026-11-10T10:00:00Z"),
                            fechaEntregaEsperada = Instant.parse("2026-11-14T18:00:00Z"),
                            estado = EstadoPedido.ORDENADO,
                            totalEstimado = BigDecimal("500.00"),
                            metodoPago = MetodoPago.EFECTIVO_FISICO,
                            notasEntrega = null,
                            totalItems = 1
                        ),
                        PedidoResumen(
                            id = 3,
                            clienteId = 3,
                            fechaCreacion = Instant.parse("2026-11-10T10:00:00Z"),
                            fechaEntregaEsperada = Instant.parse("2026-11-14T17:00:00Z"),
                            estado = EstadoPedido.PAGADO,
                            totalEstimado = BigDecimal("250.00"),
                            metodoPago = MetodoPago.EFECTIVO_FISICO,
                            notasEntrega = null,
                            totalItems = 1
                        ),
                        PedidoResumen(
                            id = 2,
                            clienteId = 2,
                            fechaCreacion = Instant.parse("2026-11-10T10:00:00Z"),
                            fechaEntregaEsperada = Instant.parse("2026-11-12T16:00:00Z"),
                            estado = EstadoPedido.ENTREGADO,
                            totalEstimado = BigDecimal("2240.00"),
                            metodoPago = MetodoPago.EFECTIVO_FISICO,
                            notasEntrega = null,
                            totalItems = 2
                        ),
                        PedidoResumen(
                            id = 1,
                            clienteId = 2,
                            fechaCreacion = Instant.parse("2026-11-10T10:00:00Z"),
                            fechaEntregaEsperada = Instant.parse("2026-11-11T12:00:00Z"),
                            estado = EstadoPedido.CANCELADO,
                            totalEstimado = BigDecimal("900.00"),
                            metodoPago = MetodoPago.EFECTIVO_FISICO,
                            notasEntrega = null,
                            totalItems = 1
                        )
                    ),
                    totalRegistros = 4,
                    cargando = false
                ),
                onFiltroEstadoChange = {},
                onFiltroTipoEntregaChange = {},
                onRecargar = {},
                onCargarMas = {},
                onPedidoClick = {},
                onNuevoPedido = {}
            )
        }
    }
}

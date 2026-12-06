package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.aColorOrNull
import com.javiviz.sh01_pasteleriacrud.core.ui.comoFechaHora
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.ItemPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega

/**
 * Datos completos del pedido v1.3:
 *  - Pastelería, cliente (repostera), tipo de entrega y dirección con acceso a Google Maps.
 *  - Notas de cotización, estado de cancelación e imágenes privadas de referencia (Coil con JWT).
 */
@Composable
fun PedidoDetalleContenido(
    pedido: Pedido,
    rol: Rol,
    onAbrirEnMaps: (latitud: Double, longitud: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Pedido #${pedido.id}", style = MaterialTheme.typography.headlineSmall)
            EstadoPedidoChip(pedido.estado)
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pedido.pasteleria?.let { FilaDato("Pastelería", it.nombre) }
                if (rol == Rol.REPOSTERA) {
                    FilaDato("Cliente", pedido.cliente?.nombre ?: "Cliente #${pedido.clienteId}")
                    pedido.cliente?.telefono?.let { FilaDato("Teléfono", it) }
                }
                FilaDato("Entrega", pedido.tipoEntrega.etiqueta())
                FilaDato("Fecha de entrega", pedido.fechaEntregaEsperada.comoFechaHora())
                FilaDato("Creado", pedido.fechaCreacion.comoFechaHora())
                FilaDato("Pago", "Efectivo físico")
                pedido.notasEntrega?.takeIf { it.isNotBlank() }?.let { FilaDato("Notas", it) }
                pedido.notasCotizacion?.takeIf { it.isNotBlank() }?.let { FilaDato("Notas de cotización", it) }
                FilaDato("Porciones totales", pedido.totalPorciones().toString())
                HorizontalDivider()
                FilaDato(
                    etiqueta = "Total estimado",
                    valor = pedido.totalEstimado?.comoMoneda() ?: "Por cotizar",
                    destacado = true
                )
            }
        }

        if (pedido.tipoEntrega == TipoEntrega.DOMICILIO && pedido.direccionEntrega != null) {
            val dir = pedido.direccionEntrega
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "Entrega a domicilio", style = MaterialTheme.typography.titleSmall)
                    Text(text = dir.direccion, style = MaterialTheme.typography.bodyMedium)
                    dir.referencias?.takeIf { it.isNotBlank() }?.let { ref ->
                        Text(
                            text = "Referencias: $ref",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (rol == Rol.REPOSTERA && dir.latitud != null && dir.longitud != null) {
                        OutlinedButton(
                            onClick = { onAbrirEnMaps(dir.latitud, dir.longitud) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Abrir en Google Maps")
                        }
                    }
                }
            }
        }

        if (pedido.estado == EstadoPedido.CANCELADO &&
            (!pedido.motivoCancelacion.isNullOrBlank() || pedido.canceladoPor != null)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Cancelación",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    pedido.canceladoPor?.let { quien ->
                        val etiquetaQuien = if (quien == Rol.REPOSTERA) "Repostera" else "Cliente"
                        Text(text = "Cancelado por: $etiquetaQuien", style = MaterialTheme.typography.bodyMedium)
                    }
                    pedido.motivoCancelacion?.takeIf { it.isNotBlank() }?.let { motivo ->
                        Text(text = "Motivo: $motivo", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Text(text = "Pasteles", style = MaterialTheme.typography.titleMedium)
        pedido.items.forEach { item -> ItemPedidoCard(item) }
    }
}

@Composable
private fun ItemPedidoCard(item: ItemPedido, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.pastelNombre ?: "Pastel #${item.pastelId}",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = item.subtotal()?.comoMoneda() ?: "Por cotizar",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            item.publicacionTitulo?.takeIf { it.isNotBlank() }?.let { tituloPub ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "Publicación: $tituloPub",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            val precioPorPorcion = item.precioUnitario?.let { "${it.comoMoneda()} c/u" } ?: "Precio por cotizar"
            Text(
                text = "${item.porcionesTotales} porciones · $precioPorPorcion",
                style = MaterialTheme.typography.bodyMedium
            )

            val relleno = item.rellenoNombre ?: item.rellenoId?.let { "Relleno #$it" }
            if (relleno != null) {
                Text(text = "Relleno: $relleno", style = MaterialTheme.typography.bodyMedium)
            }

            if (item.distribucion.isNotEmpty()) {
                val detalle = item.distribucion.joinToString(" · ") { "${it.cantidad} × ${it.porcionesTorta} porc." }
                Text(text = "Tortas: $detalle", style = MaterialTheme.typography.bodyMedium)
            }

            val tienePrimario = !item.colorPrimario.isNullOrBlank()
            val tieneSecundario = !item.colorSecundario.isNullOrBlank()
            if (tienePrimario || tieneSecundario) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Colores: ", style = MaterialTheme.typography.bodyMedium)
                    if (tienePrimario) MuestraColor(item.colorPrimario)
                    if (tieneSecundario) {
                        MuestraColor(
                            hex = item.colorSecundario,
                            modifier = Modifier.padding(start = if (tienePrimario) 6.dp else 0.dp)
                        )
                    }
                }
            }

            if (!item.dedicatoria.isNullOrBlank()) {
                Text(
                    text = "Dedicatoria: “${item.dedicatoria}”",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (!item.imagenReferenciaUrl.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Imagen de referencia",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    // Coil 3 adjunta automáticamente Authorization: Bearer <JWT> mediante OkHttpClient.
                    AsyncImage(
                        model = item.imagenReferenciaUrl,
                        contentDescription = "Imagen de referencia del pastel",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun MuestraColor(hex: String, modifier: Modifier = Modifier) {
    val color = hex.aColorOrNull() ?: Color.Transparent
    Box(
        modifier = modifier
            .size(20.dp)
            .background(color, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
    )
}

@Composable
private fun FilaDato(etiqueta: String, valor: String, destacado: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal
        )
    }
}

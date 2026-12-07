package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
    val colores = MaterialTheme.colorScheme

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pedido #${pedido.id}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colores.onBackground
            )
            EstadoPedidoChip(pedido.estado)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = colores.surfaceContainerHighest,
                contentColor = colores.onSurface
            ),
            border = BorderStroke(1.dp, colores.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pedido.pasteleria?.let { FilaDato("Pastelería", it.nombre) }
                if (rol == Rol.REPOSTERA) {
                    FilaDato("Cliente", pedido.cliente?.nombre ?: "Cliente #${pedido.clienteId}")
                    pedido.cliente?.telefono?.takeIf { it.isNotBlank() }?.let { FilaDato("Teléfono", it) }
                }
                FilaDato("Fecha de entrega", pedido.fechaEntregaEsperada.comoFechaHora())
                FilaDato("Creado", pedido.fechaCreacion.comoFechaHora())
                FilaDato("Pago", "Efectivo físico")
                FilaDato("Porciones totales", pedido.totalPorciones().toString())
                pedido.notasEntrega?.takeIf { it.isNotBlank() }?.let { FilaDato("Notas", it) }
                pedido.notasCotizacion?.takeIf { it.isNotBlank() }?.let {
                    FilaDato("Notas de cotización", it)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Entrega",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colores.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colores.primaryContainer,
                        contentColor = colores.onPrimaryContainer
                    ) {
                        Text(
                            text = pedido.tipoEntrega.etiqueta(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                if (pedido.tipoEntrega == TipoEntrega.DOMICILIO && pedido.direccionEntrega != null) {
                    val dir = pedido.direccionEntrega
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        color = colores.tertiaryContainer,
                        border = BorderStroke(1.dp, colores.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Ubicación de entrega",
                                style = MaterialTheme.typography.labelSmall,
                                color = colores.onSurfaceVariant
                            )
                            Text(
                                text = dir.direccion,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colores.onSurface
                            )
                            dir.referencias?.takeIf { it.isNotBlank() }?.let { ref ->
                                Text(
                                    text = "Referencias: $ref",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colores.onSurfaceVariant
                                )
                            }
                            if (rol == Rol.REPOSTERA && dir.latitud != null && dir.longitud != null) {
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    onClick = { onAbrirEnMaps(dir.latitud, dir.longitud) },
                                    shape = RoundedCornerShape(50),
                                    color = colores.surfaceContainerLowest,
                                    contentColor = colores.primary,
                                    border = BorderStroke(1.dp, colores.outlineVariant)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Map,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Abrir en Google Maps",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = colores.outlineVariant,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total estimado",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colores.onSurface
                    )
                    Text(
                        text = pedido.totalEstimado?.comoMoneda() ?: "Por cotizar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (pedido.totalEstimado == null) colores.secondary else colores.primary
                    )
                }
            }
        }

        if (pedido.estado == EstadoPedido.CANCELADO &&
            (!pedido.motivoCancelacion.isNullOrBlank() || pedido.canceladoPor != null)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = colores.errorContainer,
                contentColor = colores.onErrorContainer,
                border = BorderStroke(1.dp, colores.error.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Cancelación",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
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

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Pasteles",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colores.onBackground
            )
            pedido.items.forEach { item -> ItemPedidoCard(item) }
        }
    }
}

@Composable
private fun ItemPedidoCard(item: ItemPedido, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = colores.surfaceContainerHighest,
            contentColor = colores.onSurface
        ),
        border = BorderStroke(1.dp, colores.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.pastelNombre ?: "Pastel #${item.pastelId}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colores.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.subtotal()?.comoMoneda() ?: "Por cotizar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (item.subtotal() == null) colores.secondary else colores.primary
                )
            }

            item.publicacionTitulo?.takeIf { it.isNotBlank() }?.let { tituloPub ->
                Surface(
                    color = colores.primaryContainer,
                    contentColor = colores.onPrimaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Publicación: $tituloPub",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            val precioPorPorcion = item.precioUnitario?.let { "${it.comoMoneda()} c/u" } ?: "Precio por cotizar"
            Text(
                text = "${item.porcionesTotales} porciones · $precioPorPorcion",
                style = MaterialTheme.typography.bodySmall,
                color = colores.onSurfaceVariant
            )

            val relleno = item.rellenoNombre ?: item.rellenoId?.let { "Relleno #$it" }
            val detalleTortas = if (item.distribucion.isNotEmpty()) {
                item.distribucion.joinToString(", ") { "${it.cantidad} × ${it.porcionesTorta} porc." }
            } else null

            val lineaDetalles = buildList {
                if (relleno != null) add("Relleno: $relleno")
                if (detalleTortas != null) add("Tortas: $detalleTortas")
            }.joinToString(" · ")

            if (lineaDetalles.isNotEmpty()) {
                Text(
                    text = lineaDetalles,
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant
                )
            }

            val tienePrimario = !item.colorPrimario.isNullOrBlank()
            val tieneSecundario = !item.colorSecundario.isNullOrBlank()
            if (tienePrimario || tieneSecundario) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Colores: ",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant
                    )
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
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colores.onSurface
                )
            }

            if (!item.imagenReferenciaUrl.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Imagen de referencia",
                    style = MaterialTheme.typography.labelLarge,
                    color = colores.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(colores.surfaceVariant)
                        .border(1.dp, colores.outlineVariant, MaterialTheme.shapes.small)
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
            .size(16.dp)
            .background(color, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
    )
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    val colores = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = colores.onSurfaceVariant
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colores.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

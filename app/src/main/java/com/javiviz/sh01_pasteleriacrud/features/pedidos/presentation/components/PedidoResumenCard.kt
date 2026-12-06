package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.comoFechaHora
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.core.ui.esHoy
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PedidoResumen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega

/**
 * Tarjeta de la lista. Muestra pastelería (para cliente), tipo de entrega y total o "Por cotizar".
 */
@Composable
fun PedidoResumenCard(
    pedido: PedidoResumen,
    rol: Rol,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esRepostera = rol == Rol.REPOSTERA
    val pendiente = pedido.estado == EstadoPedido.PENDIENTE_PRECIO ||
        pedido.estado == EstadoPedido.COTIZADO ||
        pedido.estado == EstadoPedido.ORDENADO ||
        pedido.estado == EstadoPedido.PAGADO
    val entregaHoy = esRepostera && pendiente && pedido.fechaEntregaEsperada.esHoy()

    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium)
                EstadoPedidoChip(pedido.estado)
            }

            if (esRepostera) {
                Text(text = "Cliente #${pedido.clienteId}", style = MaterialTheme.typography.bodyMedium)
            } else {
                pedido.pasteleria?.let { past ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = past.nombre,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Entrega: ${pedido.fechaEntregaEsperada.comoFechaHora()}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (entregaHoy) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(
                            text = "HOY",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (pedido.tipoEntrega == TipoEntrega.DOMICILIO) {
                        Icons.Default.LocalShipping
                    } else {
                        Icons.Default.Storefront
                    },
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = pedido.tipoEntrega.etiqueta(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (pedido.totalItems == 1) "1 pastel" else "${pedido.totalItems} pasteles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = pedido.totalEstimado?.comoMoneda() ?: "Por cotizar",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (pedido.totalEstimado == null) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

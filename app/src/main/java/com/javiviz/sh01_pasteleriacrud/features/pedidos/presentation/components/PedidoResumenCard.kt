package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.comoFechaHoraCorta
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.core.ui.esHoy
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PedidoResumen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega

/**
 * Tarjeta compacta de pedido: número, badge semántico, cliente/pastelería + fecha, tipo de entrega,
 * cantidad de pasteles y total.
 */
@Composable
fun PedidoResumenCard(
    pedido: PedidoResumen,
    rol: Rol,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    val esRepostera = rol == Rol.REPOSTERA
    val pendiente = pedido.estado == EstadoPedido.PENDIENTE_PRECIO ||
        pedido.estado == EstadoPedido.COTIZADO ||
        pedido.estado == EstadoPedido.ORDENADO ||
        pedido.estado == EstadoPedido.PAGADO
    val entregaHoy = esRepostera && pendiente && pedido.fechaEntregaEsperada.esHoy()

    val fechaCorta = pedido.fechaEntregaEsperada.comoFechaHoraCorta()
    val detallePrincipal = if (esRepostera) {
        "Cliente #${pedido.clienteId} · $fechaCorta"
    } else {
        val past = pedido.pasteleria?.nombre
        if (!past.isNullOrBlank()) "$past · $fechaCorta" else fechaCorta
    }
    val textoPasteles = if (pedido.totalItems == 1) "1 pastel" else "${pedido.totalItems} pasteles"

    Card(
        onClick = onClick,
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
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Pedido #${pedido.id}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colores.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entregaHoy) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colores.primary,
                            contentColor = colores.onPrimary
                        ) {
                            Text(
                                text = "HOY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))
                EstadoPedidoChip(pedido.estado)
            }

            Text(
                text = detallePrincipal,
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (pedido.tipoEntrega == TipoEntrega.DOMICILIO) {
                            Icons.Default.LocalShipping
                        } else {
                            Icons.Default.Storefront
                        },
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = colores.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${pedido.tipoEntrega.etiqueta()} · $textoPasteles",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(12.dp))
                Text(
                    text = pedido.totalEstimado?.comoMoneda() ?: "Por cotizar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (pedido.totalEstimado == null) {
                        colores.secondary
                    } else {
                        colores.primary
                    }
                )
            }
        }
    }
}

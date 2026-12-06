package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega

fun EstadoPedido.etiqueta(): String = when (this) {
    EstadoPedido.PENDIENTE_PRECIO -> "Por cotizar"
    EstadoPedido.COTIZADO -> "Cotizado"
    EstadoPedido.ORDENADO -> "Ordenado"
    EstadoPedido.PAGADO -> "Pagado"
    EstadoPedido.ENTREGADO -> "Entregado"
    EstadoPedido.CANCELADO -> "Cancelado"
}

fun TipoEntrega.etiqueta(): String = when (this) {
    TipoEntrega.RECOGER_EN_LOCAL -> "Recoger en local"
    TipoEntrega.DOMICILIO -> "A domicilio"
}

@Composable
fun EstadoPedidoChip(estado: EstadoPedido, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme
    val fondo = when (estado) {
        EstadoPedido.PENDIENTE_PRECIO -> colores.surfaceVariant
        EstadoPedido.COTIZADO -> colores.secondaryContainer
        EstadoPedido.ORDENADO -> colores.tertiaryContainer
        EstadoPedido.PAGADO -> colores.primaryContainer
        EstadoPedido.ENTREGADO -> colores.secondaryContainer
        EstadoPedido.CANCELADO -> colores.errorContainer
    }
    val contenido = when (estado) {
        EstadoPedido.PENDIENTE_PRECIO -> colores.onSurfaceVariant
        EstadoPedido.COTIZADO -> colores.onSecondaryContainer
        EstadoPedido.ORDENADO -> colores.onTertiaryContainer
        EstadoPedido.PAGADO -> colores.onPrimaryContainer
        EstadoPedido.ENTREGADO -> colores.onSecondaryContainer
        EstadoPedido.CANCELADO -> colores.onErrorContainer
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = fondo,
        contentColor = contenido
    ) {
        Text(
            text = estado.etiqueta(),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

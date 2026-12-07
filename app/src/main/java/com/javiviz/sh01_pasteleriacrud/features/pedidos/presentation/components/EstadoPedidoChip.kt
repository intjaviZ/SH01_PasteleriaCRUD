package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import com.javiviz.sh01_pasteleriacrud.ui.theme.pasteleriaColors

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
    val estados = MaterialTheme.pasteleriaColors
    val coloresEstado = when (estado) {
        EstadoPedido.PENDIENTE_PRECIO -> estados.porCotizar
        EstadoPedido.COTIZADO -> estados.cotizado
        EstadoPedido.ORDENADO -> estados.ordenado
        EstadoPedido.PAGADO -> estados.pagado
        EstadoPedido.ENTREGADO -> estados.entregado
        EstadoPedido.CANCELADO -> estados.cancelado
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = coloresEstado.fondo,
        contentColor = coloresEstado.texto
    ) {
        Text(
            text = estado.etiqueta(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

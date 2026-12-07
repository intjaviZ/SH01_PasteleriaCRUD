package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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

@Composable
fun FiltroEstadosRow(
    seleccionado: EstadoPedido?,
    tipoEntregaSeleccionado: TipoEntrega?,
    onSeleccionarEstado: (EstadoPedido?) -> Unit,
    onSeleccionarTipoEntrega: (TipoEntrega?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ChipFiltroPill(
                    etiqueta = "Todos",
                    seleccionado = seleccionado == null,
                    onClick = { onSeleccionarEstado(null) }
                )
            }
            items(EstadoPedido.entries) { estado ->
                ChipFiltroPill(
                    etiqueta = estado.etiqueta(),
                    seleccionado = seleccionado == estado,
                    onClick = { onSeleccionarEstado(estado) }
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ChipFiltroPill(
                    etiqueta = "Cualquier entrega",
                    seleccionado = tipoEntregaSeleccionado == null,
                    onClick = { onSeleccionarTipoEntrega(null) }
                )
            }
            items(TipoEntrega.entries) { tipo ->
                ChipFiltroPill(
                    etiqueta = tipo.etiqueta(),
                    seleccionado = tipoEntregaSeleccionado == tipo,
                    onClick = { onSeleccionarTipoEntrega(tipo) }
                )
            }
        }
    }
}

@Composable
private fun ChipFiltroPill(
    etiqueta: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (seleccionado) colores.primary else colores.surfaceContainerHighest,
        contentColor = if (seleccionado) colores.onPrimary else colores.onSurfaceVariant,
        border = if (seleccionado) null else BorderStroke(1.dp, colores.outlineVariant)
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = seleccionado == null,
                    onClick = { onSeleccionarEstado(null) },
                    label = { Text("Todos") }
                )
            }
            items(EstadoPedido.entries) { estado ->
                FilterChip(
                    selected = seleccionado == estado,
                    onClick = { onSeleccionarEstado(estado) },
                    label = { Text(estado.etiqueta()) }
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = tipoEntregaSeleccionado == null,
                    onClick = { onSeleccionarTipoEntrega(null) },
                    label = { Text("Cualquier entrega") }
                )
            }
            items(TipoEntrega.entries) { tipo ->
                FilterChip(
                    selected = tipoEntregaSeleccionado == tipo,
                    onClick = { onSeleccionarTipoEntrega(tipo) },
                    label = { Text(tipo.etiqueta()) }
                )
            }
        }
    }
}

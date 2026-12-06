package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.ui.components.CampoSelector
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel.OpcionOrdenPublicaciones

@Composable
fun FiltrosPublicacionesSeccion(
    mostrarFiltroPasteleria: Boolean,
    pastelerias: List<Pasteleria>,
    pasteleriaSeleccionadaId: Int?,
    sabores: List<PastelCatalogo>,
    saborSeleccionadoId: Int?,
    ordenSeleccionado: OpcionOrdenPublicaciones,
    onPasteleriaChange: (Int?) -> Unit,
    onSaborChange: (Int?) -> Unit,
    onOrdenChange: (OpcionOrdenPublicaciones) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (mostrarFiltroPasteleria && pastelerias.isNotEmpty()) {
            val opcionesPastelerias: List<Pasteleria?> = listOf(null) + pastelerias
            val actual = pastelerias.firstOrNull { it.id == pasteleriaSeleccionadaId }
            CampoSelector(
                etiqueta = "Pastelería",
                opciones = opcionesPastelerias,
                seleccionado = actual,
                etiquetaDe = { it?.nombre ?: "Todas las pastelerías" },
                onSeleccion = { onPasteleriaChange(it?.id) },
                placeholder = "Todas las pastelerías",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (sabores.isNotEmpty()) {
                val opcionesSabores: List<PastelCatalogo?> = listOf(null) + sabores
                val saborActual = sabores.firstOrNull { it.id == saborSeleccionadoId }
                CampoSelector(
                    etiqueta = "Sabor",
                    opciones = opcionesSabores,
                    seleccionado = saborActual,
                    etiquetaDe = { it?.nombre ?: "Todos" },
                    onSeleccion = { onSaborChange(it?.id) },
                    placeholder = "Todos",
                    modifier = Modifier.weight(1f)
                )
            }

            CampoSelector(
                etiqueta = "Ordenar por",
                opciones = OpcionOrdenPublicaciones.entries,
                seleccionado = ordenSeleccionado,
                etiquetaDe = { it.etiqueta },
                onSeleccion = onOrdenChange,
                modifier = Modifier.weight(1f)
            )
        }

        if (mostrarFiltroPasteleria && pastelerias.size in 2..8) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = pasteleriaSeleccionadaId == null,
                        onClick = { onPasteleriaChange(null) },
                        label = { Text("Todas") }
                    )
                }
                items(pastelerias, key = { it.id }) { pasteleria ->
                    FilterChip(
                        selected = pasteleriaSeleccionadaId == pasteleria.id,
                        onClick = { onPasteleriaChange(pasteleria.id) },
                        label = { Text(pasteleria.nombre) }
                    )
                }
            }
        }
    }
}

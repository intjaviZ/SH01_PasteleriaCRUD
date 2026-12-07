package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
        if (mostrarFiltroPasteleria && pastelerias.size > 8) {
            val opcionesPastelerias: List<Pasteleria?> = listOf(null) + pastelerias
            val actual = pastelerias.firstOrNull { it.id == pasteleriaSeleccionadaId }
            SelectorFiltroPill(
                icono = Icons.Default.Storefront,
                texto = actual?.nombre ?: "Todas las pastelerías",
                activo = actual != null,
                opciones = opcionesPastelerias,
                seleccionado = actual,
                etiquetaDe = { it?.nombre ?: "Todas las pastelerías" },
                onSeleccion = { onPasteleriaChange(it?.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }

        if (mostrarFiltroPasteleria && pastelerias.size in 2..8) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    ChipPasteleriaPill(
                        etiqueta = "Todas",
                        seleccionado = pasteleriaSeleccionadaId == null,
                        onClick = { onPasteleriaChange(null) }
                    )
                }
                items(pastelerias, key = { it.id }) { pasteleria ->
                    ChipPasteleriaPill(
                        etiqueta = pasteleria.nombre,
                        seleccionado = pasteleriaSeleccionadaId == pasteleria.id,
                        onClick = { onPasteleriaChange(pasteleria.id) }
                    )
                }
            }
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
                SelectorFiltroPill(
                    icono = Icons.Default.Cake,
                    texto = saborActual?.nombre ?: "Sabor: Todos",
                    activo = saborActual != null,
                    opciones = opcionesSabores,
                    seleccionado = saborActual,
                    etiquetaDe = { it?.nombre ?: "Todos los sabores" },
                    onSeleccion = { onSaborChange(it?.id) },
                    modifier = Modifier.weight(1f)
                )
            }

            SelectorFiltroPill(
                icono = Icons.Default.SwapVert,
                texto = ordenSeleccionado.etiqueta,
                activo = ordenSeleccionado != OpcionOrdenPublicaciones.MAS_RECIENTES,
                opciones = OpcionOrdenPublicaciones.entries,
                seleccionado = ordenSeleccionado,
                etiquetaDe = { it.etiqueta },
                onSeleccion = onOrdenChange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun <T> SelectorFiltroPill(
    icono: ImageVector,
    texto: String,
    activo: Boolean,
    opciones: List<T>,
    seleccionado: T?,
    etiquetaDe: (T) -> String,
    onSeleccion: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    var expandido by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expandido = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            color = if (activo) colores.primaryContainer else colores.surfaceContainerHighest,
            contentColor = if (activo) colores.onPrimaryContainer else colores.onSurfaceVariant,
            border = if (activo) null else BorderStroke(1.dp, colores.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = texto,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false },
            containerColor = colores.surfaceContainerHigh
        ) {
            opciones.forEach { opcion ->
                val esActual = opcion == seleccionado
                DropdownMenuItem(
                    text = {
                        Text(
                            text = etiquetaDe(opcion),
                            fontWeight = if (esActual) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (esActual) colores.primary else colores.onSurface
                        )
                    },
                    onClick = {
                        onSeleccion(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ChipPasteleriaPill(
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

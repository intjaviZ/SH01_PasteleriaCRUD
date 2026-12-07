package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.ItemFormUi

/**
 * Solo aparece cuando el pedido llega al umbral de porciones (50 en el contrato).
 * Si el cliente no divide, la API asume una sola torta del tamaño total.
 */
@Composable
fun DistribucionEditor(
    item: ItemFormUi,
    porciones: Int,
    config: ConfiguracionTamanos,
    enabled: Boolean,
    acciones: ItemFormAcciones,
    modifier: Modifier = Modifier
) {
    val opcionesTorta = config.opcionesPorciones.filter { it <= porciones }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dividir en varias tortas",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Opcional a partir de ${config.umbralDistribucion} porciones",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = item.dividirEnTortas,
                    onCheckedChange = acciones.onDividirChange,
                    enabled = enabled
                )
            }

            if (item.dividirEnTortas) {
                item.distribucion.forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            CampoSelectorSuave(
                                etiqueta = "Porciones/torta",
                                opciones = opcionesTorta,
                                seleccionado = fila.porcionesTorta,
                                etiquetaDe = { "$it porc." },
                                etiquetaMenuDe = { "$it porciones" },
                                onSeleccion = { acciones.onFilaPorcionesChange(fila.uid, it) },
                                placeholder = "Elegir",
                                enabled = enabled
                            )
                        }
                        Box(modifier = Modifier.weight(0.65f)) {
                            CampoTextoSuave(
                                valor = fila.cantidad,
                                onValorChange = { acciones.onFilaCantidadChange(fila.uid, it) },
                                etiqueta = "Cantidad",
                                enabled = enabled,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                        IconButton(
                            onClick = { acciones.onQuitarFila(fila.uid) },
                            enabled = enabled
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Quitar torta",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = acciones.onAgregarFila, enabled = enabled) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("Agregar tamaño")
                    }

                    val suma = item.sumaDistribucion()
                    Text(
                        text = "Suma: $suma / $porciones",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (suma == porciones) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                item.errores.distribucion?.let { mensaje ->
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

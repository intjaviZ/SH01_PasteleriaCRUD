package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.core.ui.components.CampoSelector
import com.javiviz.sh01_pasteleriacrud.core.ui.components.CampoTexto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.ItemFormUi
import java.math.BigDecimal

/** Todo lo que un item del formulario puede reportar; la pantalla lo conecta al ViewModel con el uid del item. */
data class ItemFormAcciones(
    val onQuitar: () -> Unit,
    val onPastelChange: (Int) -> Unit,
    val onRellenoChange: (Int) -> Unit,
    val onPorcionesChange: (Int) -> Unit,
    val onColorPrimarioChange: (String) -> Unit,
    val onColorSecundarioChange: (String) -> Unit,
    val onDedicatoriaChange: (String) -> Unit,
    val onSeleccionarImagenReferencia: () -> Unit,
    val onQuitarImagenReferencia: () -> Unit,
    val onDividirChange: (Boolean) -> Unit,
    val onAgregarFila: () -> Unit,
    val onQuitarFila: (Int) -> Unit,
    val onFilaPorcionesChange: (Int, Int) -> Unit,
    val onFilaCantidadChange: (Int, String) -> Unit
)

@Composable
fun ItemPedidoFormulario(
    indice: Int,
    item: ItemFormUi,
    pasteles: List<PastelCatalogo>,
    rellenos: List<Relleno>,
    config: ConfiguracionTamanos,
    puedeQuitar: Boolean,
    enabled: Boolean,
    acciones: ItemFormAcciones,
    modifier: Modifier = Modifier
) {
    val pastel = pasteles.firstOrNull { it.id == item.pastelId }
    val porciones = item.porciones
    val esDePublicacion = item.publicacionId != null
    val tieneReferencia = !item.imagenReferenciaUriLocal.isNullOrBlank()
    val sufijoColor = if (item.coloresOpcionales) " (opcional)" else ""

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Pastel ${indice + 1}", style = MaterialTheme.typography.titleMedium)
                if (puedeQuitar) {
                    TextButton(onClick = acciones.onQuitar, enabled = enabled) { Text("Quitar") }
                }
            }

            if (esDePublicacion) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val precioTxt = item.precioBasePublicacion?.let { " · ${it.comoMoneda()}/porción" }.orEmpty()
                    Text(
                        text = "Publicación: ${item.publicacionTitulo ?: "#${item.publicacionId}"}$precioTxt",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                if (!item.publicacionImagenUrl.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        AsyncImage(
                            model = item.publicacionImagenUrl,
                            contentDescription = item.publicacionTitulo ?: "Diseño de publicación",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Diseño de publicación",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            CampoSelector(
                etiqueta = "Pastel",
                opciones = pasteles,
                seleccionado = pastel,
                etiquetaDe = { "${it.nombre} · ${it.precioBasePorcion.comoMoneda()}/porción" },
                onSeleccion = { acciones.onPastelChange(it.id) },
                error = item.errores.pastel,
                enabled = enabled
            )

            // Regla del contrato: el relleno solo aplica si el pastel lo permite.
            if (pastel != null) {
                if (pastel.permiteRelleno) {
                    CampoSelector(
                        etiqueta = "Relleno",
                        opciones = rellenos,
                        seleccionado = rellenos.firstOrNull { it.id == item.rellenoId },
                        etiquetaDe = { it.nombre },
                        onSeleccion = { acciones.onRellenoChange(it.id) },
                        error = item.errores.relleno,
                        enabled = enabled
                    )
                } else {
                    Text(
                        text = "Este pastel no lleva relleno.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            CampoSelector(
                etiqueta = "Porciones",
                opciones = config.opcionesPorciones,
                seleccionado = porciones,
                etiquetaDe = { "$it porciones" },
                onSeleccion = acciones.onPorcionesChange,
                error = item.errores.porciones,
                enabled = enabled
            )

            // Imagen de referencia (solo si el item no proviene de una publicación).
            if (!esDePublicacion) {
                if (tieneReferencia) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        AsyncImage(
                            model = item.imagenReferenciaUriLocal,
                            contentDescription = "Imagen de referencia",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = acciones.onSeleccionarImagenReferencia,
                            enabled = enabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cambiar foto")
                        }
                        TextButton(
                            onClick = acciones.onQuitarImagenReferencia,
                            enabled = enabled
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Quitar")
                        }
                    }
                    BannerMensaje(
                        texto = "Con imagen de referencia el pedido quedará en Pendiente de precio hasta que la repostera lo cotice.",
                        esError = false
                    )
                } else {
                    OutlinedButton(
                        onClick = acciones.onSeleccionarImagenReferencia,
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Adjuntar imagen de referencia (opcional)")
                    }
                }
            }

            item.errores.origen?.let { BannerMensaje(texto = it, esError = true) }

            CampoSelector(
                etiqueta = "Color principal$sufijoColor",
                opciones = PaletaColores.colores,
                seleccionado = PaletaColores.deHex(item.colorPrimario),
                etiquetaDe = { it.nombre },
                onSeleccion = { acciones.onColorPrimarioChange(it.hex) },
                error = item.errores.colorPrimario,
                enabled = enabled
            )

            CampoSelector(
                etiqueta = "Color secundario$sufijoColor",
                opciones = PaletaColores.colores,
                seleccionado = PaletaColores.deHex(item.colorSecundario),
                etiquetaDe = { it.nombre },
                onSeleccion = { acciones.onColorSecundarioChange(it.hex) },
                error = item.errores.colorSecundario,
                enabled = enabled
            )

            CampoTexto(
                valor = item.dedicatoria,
                onValorChange = acciones.onDedicatoriaChange,
                etiqueta = "Dedicatoria (${item.dedicatoria.length}/${config.dedicatoriaMaxCaracteres})",
                error = item.errores.dedicatoria,
                enabled = enabled
            )

            if (porciones != null && porciones >= config.umbralDistribucion) {
                DistribucionEditor(
                    item = item,
                    porciones = porciones,
                    config = config,
                    enabled = enabled,
                    acciones = acciones
                )
            }

            if (tieneReferencia) {
                Text(
                    text = "Subtotal: Por cotizar",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.align(Alignment.End)
                )
            } else if (porciones != null) {
                val precioUnitario = if (esDePublicacion && item.precioBasePublicacion != null) {
                    item.precioBasePublicacion
                } else {
                    pastel?.precioBasePorcion
                }
                if (precioUnitario != null) {
                    Text(
                        text = "Subtotal: ${precioUnitario.multiply(BigDecimal(porciones)).comoMoneda()}",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

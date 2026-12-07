package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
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
    modifier: Modifier = Modifier,
    pasteleriaNombre: String? = null
) {
    val pastel = pasteles.firstOrNull { it.id == item.pastelId }
    val porciones = item.porciones
    val esDePublicacion = item.publicacionId != null
    val tieneReferencia = !item.imagenReferenciaUriLocal.isNullOrBlank()
    val sufijoColor = if (item.coloresOpcionales) " (opc.)" else ""
    val tituloTarjeta = if (!pasteleriaNombre.isNullOrBlank()) {
        "$pasteleriaNombre · Pastel ${indice + 1}"
    } else {
        "Pastel ${indice + 1}"
    }

    TarjetaSeccionPedido(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tituloTarjeta,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (puedeQuitar) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = enabled, onClick = acciones.onQuitar)
                ) {
                    Text(
                        text = "Quitar",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (esDePublicacion) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val precioTxt = item.precioBasePublicacion?.let { " · ${it.comoMoneda()}/porción" }.orEmpty()
                Text(
                    text = "Publicación: ${item.publicacionTitulo ?: "#${item.publicacionId}"}$precioTxt",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            if (!item.publicacionImagenUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = item.publicacionImagenUrl,
                        contentDescription = item.publicacionTitulo ?: "Diseño de publicación",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Diseño de publicación",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        CampoSelectorSuave(
            etiqueta = "Pastel",
            opciones = pasteles,
            seleccionado = pastel,
            etiquetaDe = { "${it.nombre} · ${it.precioBasePorcion.comoMoneda()}/porción" },
            onSeleccion = { acciones.onPastelChange(it.id) },
            placeholder = "Selecciona un pastel",
            error = item.errores.pastel,
            enabled = enabled
        )

        // Regla del contrato: el relleno solo aplica si el pastel lo permite.
        if (pastel != null && pastel.permiteRelleno) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CampoSelectorSuave(
                    etiqueta = "Relleno",
                    opciones = rellenos,
                    seleccionado = rellenos.firstOrNull { it.id == item.rellenoId },
                    etiquetaDe = { it.nombre },
                    onSeleccion = { acciones.onRellenoChange(it.id) },
                    placeholder = "Elegir",
                    error = item.errores.relleno,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )

                CampoSelectorSuave(
                    etiqueta = "Porciones",
                    opciones = config.opcionesPorciones,
                    seleccionado = porciones,
                    etiquetaDe = { "$it porc." },
                    etiquetaMenuDe = { "$it porciones" },
                    onSeleccion = acciones.onPorcionesChange,
                    placeholder = "Elegir",
                    error = item.errores.porciones,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            if (pastel != null) {
                Text(
                    text = "Este pastel no lleva relleno.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CampoSelectorSuave(
                etiqueta = "Porciones",
                opciones = config.opcionesPorciones,
                seleccionado = porciones,
                etiquetaDe = { "$it porciones" },
                onSeleccion = acciones.onPorcionesChange,
                placeholder = "Selecciona las porciones",
                error = item.errores.porciones,
                enabled = enabled
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CampoSelectorSuave(
                etiqueta = "Color principal$sufijoColor",
                opciones = PaletaColores.colores,
                seleccionado = PaletaColores.deHex(item.colorPrimario),
                etiquetaDe = { it.nombre },
                onSeleccion = { acciones.onColorPrimarioChange(it.hex) },
                placeholder = "Elegir",
                error = item.errores.colorPrimario,
                enabled = enabled,
                leadingSeleccionado = { MuestraColorCirculo(it.hex) },
                modifier = Modifier.weight(1f)
            )

            CampoSelectorSuave(
                etiqueta = "Color secundario$sufijoColor",
                opciones = PaletaColores.colores,
                seleccionado = PaletaColores.deHex(item.colorSecundario),
                etiquetaDe = { it.nombre },
                onSeleccion = { acciones.onColorSecundarioChange(it.hex) },
                placeholder = "Elegir",
                error = item.errores.colorSecundario,
                enabled = enabled,
                leadingSeleccionado = { MuestraColorCirculo(it.hex) },
                modifier = Modifier.weight(1f)
            )
        }

        CampoTextoSuave(
            valor = item.dedicatoria,
            onValorChange = acciones.onDedicatoriaChange,
            etiqueta = "Dedicatoria",
            textoDerecha = "${item.dedicatoria.length}/${config.dedicatoriaMaxCaracteres}",
            placeholder = "Ej. Feliz cumpleaños",
            error = item.errores.dedicatoria,
            enabled = enabled
        )

        // Imagen de referencia (solo si el item no proviene de una publicación).
        if (!esDePublicacion) {
            SeccionImagenReferencia(
                imagenUri = item.imagenReferenciaUriLocal,
                enabled = enabled,
                onSeleccionar = acciones.onSeleccionarImagenReferencia,
                onQuitar = acciones.onQuitarImagenReferencia
            )
        }

        item.errores.origen?.let { BannerMensaje(texto = it, esError = true) }

        if (porciones != null && porciones >= config.umbralDistribucion) {
            DistribucionEditor(
                item = item,
                porciones = porciones,
                config = config,
                enabled = enabled,
                acciones = acciones
            )
        }

        val subtotalTexto = when {
            tieneReferencia -> "Por cotizar"
            porciones != null -> {
                val precioUnitario = if (esDePublicacion && item.precioBasePublicacion != null) {
                    item.precioBasePublicacion
                } else {
                    pastel?.precioBasePorcion
                }
                precioUnitario?.multiply(BigDecimal(porciones))?.comoMoneda()
            }

            else -> null
        }

        if (subtotalTexto != null) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Subtotal pastel ${indice + 1}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = subtotalTexto,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SeccionImagenReferencia(
    imagenUri: String?,
    enabled: Boolean,
    onSeleccionar: () -> Unit,
    onQuitar: () -> Unit
) {
    val tieneReferencia = !imagenUri.isNullOrBlank()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Imagen de referencia (opcional)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (tieneReferencia) "1/1" else "0/1",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (tieneReferencia) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = imagenUri,
                        contentDescription = "Imagen de referencia",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = enabled, onClick = onSeleccionar),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Cambiar foto",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .width(84.dp)
                        .height(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = enabled, onClick = onQuitar),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Quitar",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Con imagen de referencia el pedido quedará en Pendiente de precio hasta que la repostera lo cotice.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .width(96.dp)
                        .height(80.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = enabled, onClick = onSeleccionar),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Agregar",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "Sube una foto de inspiración si quieres un diseño personalizado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

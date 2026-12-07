package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.ui.aColorOrNull

private val FormaCampoSuave = RoundedCornerShape(12.dp)
private val FormaTarjetaSeccion = RoundedCornerShape(16.dp)

/** Tarjeta blanca con borde sutil usada para agrupar secciones del formulario de nuevo pedido. */
@Composable
fun TarjetaSeccionPedido(
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FormaTarjetaSeccion,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido
        )
    }
}

/** Campo de texto con etiqueta externa superior, fondo cálido y borde suave. */
@Composable
fun CampoTextoSuave(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    textoDerecha: String? = null,
    placeholder: String = "",
    error: String? = null,
    textoAyuda: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 3,
    destacado: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    var enfocado by remember { mutableStateOf(false) }

    val colorBorde = when {
        error != null -> MaterialTheme.colorScheme.error
        enfocado || destacado -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val grosorBorde = if (error != null || enfocado) 1.5.dp else 1.dp
    val colorFondo = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        enfocado || destacado -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.background
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        EncabezadoCampoSuave(etiqueta = etiqueta, textoDerecha = textoDerecha)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FormaCampoSuave,
            color = colorFondo,
            border = BorderStroke(grosorBorde, colorBorde)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                leadingContent?.invoke()

                Box(modifier = Modifier.weight(1f)) {
                    if (valor.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = valor,
                        onValueChange = onValorChange,
                        enabled = enabled,
                        singleLine = singleLine,
                        maxLines = maxLines,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = if (enabled) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = keyboardOptions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { enfocado = it.isFocused }
                    )
                }

                trailingContent?.invoke()
            }
        }

        val pie = error ?: textoAyuda
        if (pie != null) {
            Text(
                text = pie,
                style = MaterialTheme.typography.labelSmall,
                color = if (error != null) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

/** Desplegable con etiqueta externa superior, fondo cálido y soporte opcional para icono/muestra. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> CampoSelectorSuave(
    etiqueta: String,
    opciones: List<T>,
    seleccionado: T?,
    etiquetaDe: (T) -> String,
    onSeleccion: (T) -> Unit,
    modifier: Modifier = Modifier,
    etiquetaMenuDe: (T) -> String = etiquetaDe,
    textoDerecha: String? = null,
    placeholder: String = "Seleccionar",
    error: String? = null,
    enabled: Boolean = true,
    leadingSeleccionado: (@Composable (T) -> Unit)? = null,
    leadingOpcion: (@Composable (T) -> Unit)? = leadingSeleccionado
) {
    var expandido by remember { mutableStateOf(false) }

    val colorBorde = when {
        error != null -> MaterialTheme.colorScheme.error
        expandido -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val grosorBorde = if (error != null || expandido) 1.5.dp else 1.dp
    val colorFondo = if (enabled) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        EncabezadoCampoSuave(etiqueta = etiqueta, textoDerecha = textoDerecha)

        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { if (enabled) expandido = !expandido },
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled),
                shape = FormaCampoSuave,
                color = colorFondo,
                border = BorderStroke(grosorBorde, colorBorde)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (seleccionado != null && leadingSeleccionado != null) {
                        leadingSeleccionado(seleccionado)
                    }

                    Text(
                        text = seleccionado?.let(etiquetaDe) ?: placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (seleccionado != null) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (enabled) {
                        Icon(
                            imageVector = if (expandido) {
                                Icons.Default.KeyboardArrowUp
                            } else {
                                Icons.Default.KeyboardArrowDown
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                leadingOpcion?.invoke(opcion)
                                Text(
                                    text = etiquetaMenuDe(opcion),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        },
                        onClick = {
                            onSeleccion(opcion)
                            expandido = false
                        }
                    )
                }
            }
        }

        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

/** Campo clickeable de solo lectura (por ejemplo, selector de fecha con calendario). */
@Composable
fun CampoClickeableSuave(
    etiqueta: String,
    valor: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colorBorde = if (error != null) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val colorFondo = if (enabled) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        EncabezadoCampoSuave(etiqueta = etiqueta)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(FormaCampoSuave)
                .clickable(enabled = enabled, onClick = onClick),
            shape = FormaCampoSuave,
            color = colorFondo,
            border = BorderStroke(if (error != null) 1.5.dp else 1.dp, colorBorde)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = valor.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (valor.isNotBlank()) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                trailingContent?.invoke()
            }
        }

        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

@Composable
private fun EncabezadoCampoSuave(
    etiqueta: String,
    textoDerecha: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = textoDerecha != null)
        )
        if (textoDerecha != null) {
            Text(
                text = textoDerecha,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** Punto circular de muestra para representar un color hexadecimal de pastel. */
@Composable
fun MuestraColorCirculo(
    hex: String,
    modifier: Modifier = Modifier
) {
    val color = hex.aColorOrNull() ?: Color.Transparent
    Box(
        modifier = modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
    )
}

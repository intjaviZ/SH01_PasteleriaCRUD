package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.BannerPermisoDenegado
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.EstadoPermiso
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.ErroresDireccionEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.ValidadorNuevoPedido

@Composable
fun SeccionTipoEntrega(
    tipoEntrega: TipoEntrega,
    direccion: String,
    referencias: String,
    ubicacionConfirmada: Boolean,
    sugerenciasDireccion: List<SugerenciaDireccion>,
    buscandoDirecciones: Boolean,
    obteniendoUbicacion: Boolean,
    errorUbicacion: String?,
    erroresDireccion: ErroresDireccionEntrega,
    estadoPermisoUbicacion: EstadoPermiso,
    enabled: Boolean,
    onTipoEntregaChange: (TipoEntrega) -> Unit,
    onDireccionChange: (String) -> Unit,
    onSugerenciaClick: (SugerenciaDireccion) -> Unit,
    onLimpiarDireccion: () -> Unit,
    onReferenciasChange: (String) -> Unit,
    onSolicitarUbicacionGps: () -> Unit,
    onAbrirAjustesUbicacion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SelectorSegmentadoEntrega(
            tipoEntrega = tipoEntrega,
            enabled = enabled,
            onTipoEntregaChange = onTipoEntregaChange
        )

        if (tipoEntrega == TipoEntrega.DOMICILIO) {
            CampoTextoSuave(
                valor = direccion,
                onValorChange = onDireccionChange,
                etiqueta = "Lugar de entrega",
                placeholder = "Buscar dirección de entrega",
                error = erroresDireccion.direccion,
                enabled = enabled && !obteniendoUbicacion,
                destacado = ubicacionConfirmada || direccion.isNotBlank(),
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary)
                    )
                },
                trailingContent = when {
                    buscandoDirecciones -> {
                        {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    direccion.isNotEmpty() -> {
                        {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = enabled, onClick = onLimpiarDireccion),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Limpiar dirección",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    else -> null
                }
            )

            // Panel agrupado de sugerencias de autocompletado + acción GPS.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    sugerenciasDireccion.forEachIndexed { indice, sugerencia ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = enabled) {
                                    onSugerenciaClick(sugerencia)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = sugerencia.titulo,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (sugerencia.subtitulo.isNotBlank()) {
                                Text(
                                    text = sugerencia.subtitulo,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (indice < sugerenciasDireccion.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }

                    if (sugerenciasDireccion.isNotEmpty()) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = enabled && !obteniendoUbicacion) {
                                onSolicitarUbicacionGps()
                            }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (obteniendoUbicacion) {
                                    "Detectando tu dirección..."
                                } else {
                                    "Usar mi ubicación actual (GPS)"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Detectar punto exacto en mapa",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (obteniendoUbicacion) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (ubicacionConfirmada) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (direccion.isNotBlank()) {
                                "Ubicación confirmada en mapa"
                            } else {
                                "Ubicación GPS lista. Completa tu calle y número arriba."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            BannerPermisoDenegado(
                estado = estadoPermisoUbicacion,
                mensajeRechazo = "Se necesita permiso de ubicación para detectar tu dirección actual.",
                mensajeRechazoPermanente = "El permiso de ubicación está bloqueado. Actívalo en Ajustes para usar tu ubicación actual.",
                onSolicitarDeNuevo = onSolicitarUbicacionGps,
                onAbrirAjustes = onAbrirAjustesUbicacion
            )

            CampoTextoSuave(
                valor = referencias,
                onValorChange = onReferenciasChange,
                etiqueta = "Referencias de dirección (opcional)",
                textoDerecha = "${referencias.length}/${ValidadorNuevoPedido.REFERENCIAS_MAX}",
                placeholder = "Ej. Casa esquina azul, frente al parque",
                error = erroresDireccion.referencias,
                enabled = enabled
            )

            // Aviso de cotización por envío a domicilio.
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Los pedidos a domicilio pasan a cotización para incluir el costo de envío.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            val mensajeErrorUbicacion = erroresDireccion.ubicacion ?: errorUbicacion
            if (mensajeErrorUbicacion != null) {
                BannerMensaje(texto = mensajeErrorUbicacion, esError = true)
            }
        }
    }
}

@Composable
private fun SelectorSegmentadoEntrega(
    tipoEntrega: TipoEntrega,
    enabled: Boolean,
    onTipoEntregaChange: (TipoEntrega) -> Unit
) {
    val opciones = listOf(
        TipoEntrega.DOMICILIO to "Envío a domicilio",
        TipoEntrega.RECOGER_EN_LOCAL to "Recoger en local"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            opciones.forEach { (tipo, etiqueta) ->
                val seleccionado = tipoEntrega == tipo
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = enabled) { onTipoEntregaChange(tipo) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (seleccionado) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.background
                    },
                    contentColor = if (seleccionado) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = etiqueta,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

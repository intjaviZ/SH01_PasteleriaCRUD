package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.BannerPermisoDenegado
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.EstadoPermiso
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.core.ui.components.CampoTexto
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
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "Tipo de entrega", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipoEntrega.entries.forEach { tipo ->
                    FilterChip(
                        selected = tipoEntrega == tipo,
                        onClick = { if (enabled) onTipoEntregaChange(tipo) },
                        enabled = enabled,
                        label = { Text(tipo.etiqueta()) }
                    )
                }
            }

            if (tipoEntrega == TipoEntrega.DOMICILIO) {
                BannerMensaje(
                    texto = "Los pedidos a domicilio pasan a cotización para incluir el costo de envío.",
                    esError = false
                )

                // Buscador de dirección tipo Didi / Google Maps (maneja coordenadas internamente).
                CampoTexto(
                    valor = direccion,
                    onValorChange = onDireccionChange,
                    etiqueta = "Buscar dirección de entrega",
                    error = erroresDireccion.direccion,
                    enabled = enabled && !obteniendoUbicacion,
                    leadingIcon = Icons.Default.Search,
                    trailingContent = when {
                        buscandoDirecciones -> {
                            {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                        direccion.isNotEmpty() -> {
                            {
                                IconButton(
                                    onClick = onLimpiarDireccion,
                                    enabled = enabled
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Limpiar dirección",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        else -> null
                    }
                )

                if (sugerenciasDireccion.isNotEmpty()) {
                    Surface(
                        tonalElevation = 3.dp,
                        shadowElevation = 2.dp,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            sugerenciasDireccion.forEachIndexed { indice, sugerencia ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = enabled) {
                                            onSugerenciaClick(sugerencia)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sugerencia.titulo,
                                            style = MaterialTheme.typography.bodyMedium,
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
                                }
                                if (indice < sugerenciasDireccion.lastIndex) {
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }

                if (ubicacionConfirmada) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = MaterialTheme.shapes.small,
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
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (direccion.isNotBlank()) {
                                    "Ubicación confirmada en mapa"
                                } else {
                                    "Ubicación GPS lista. Completa tu calle y número arriba."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onSolicitarUbicacionGps,
                    enabled = enabled && !obteniendoUbicacion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (obteniendoUbicacion) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Detectando tu dirección...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Usar mi ubicación actual")
                    }
                }

                BannerPermisoDenegado(
                    estado = estadoPermisoUbicacion,
                    mensajeRechazo = "Se necesita permiso de ubicación para detectar tu dirección actual.",
                    mensajeRechazoPermanente = "El permiso de ubicación está bloqueado. Actívalo en Ajustes para usar tu ubicación actual.",
                    onSolicitarDeNuevo = onSolicitarUbicacionGps,
                    onAbrirAjustes = onAbrirAjustesUbicacion
                )

                CampoTexto(
                    valor = referencias,
                    onValorChange = onReferenciasChange,
                    etiqueta = "Referencias opcionales (${referencias.length}/${ValidadorNuevoPedido.REFERENCIAS_MAX})",
                    error = erroresDireccion.referencias,
                    enabled = enabled
                )

                val mensajeErrorUbicacion = erroresDireccion.ubicacion ?: errorUbicacion
                if (mensajeErrorUbicacion != null) {
                    BannerMensaje(texto = mensajeErrorUbicacion, esError = true)
                }
            }
        }
    }
}

package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.comoFecha
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel.PublicacionDetalleViewModel
import com.javiviz.sh01_pasteleriacrud.ui.theme.SH01_PasteleriaCRUDTheme
import com.javiviz.sh01_pasteleriacrud.ui.theme.pasteleriaColors
import java.math.BigDecimal
import java.time.Instant

@Composable
fun PublicacionDetalleScreen(
    rol: Rol,
    refrescar: Boolean,
    onRefrescado: () -> Unit,
    onPublicacionModificada: () -> Unit,
    onPedirEstePastel: (Publicacion) -> Unit,
    onEditarPublicacion: (Int) -> Unit,
    viewModel: PublicacionDetalleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val publicacion = uiState.publicacion
    val error = uiState.error

    LaunchedEffect(refrescar) {
        if (refrescar) {
            viewModel.cargar()
            onRefrescado()
        }
    }

    LaunchedEffect(uiState.publicacionModificada) {
        if (uiState.publicacionModificada) {
            onPublicacionModificada()
            viewModel.consumirModificada()
        }
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumirMensaje()
        }
    }

    when {
        uiState.cargando -> EstadoCargando()
        error != null -> EstadoError(mensaje = error, onReintentar = viewModel::cargar)
        publicacion == null -> EstadoError(
            mensaje = "No se encontró la publicación.",
            onReintentar = viewModel::cargar
        )
        else -> Box(modifier = Modifier.fillMaxSize()) {
            PublicacionDetalleContenido(
                publicacion = publicacion,
                rol = rol,
                procesando = uiState.procesando,
                errorAccion = uiState.errorAccion,
                onPedirEstePastel = { onPedirEstePastel(publicacion) },
                onEditarPublicacion = { onEditarPublicacion(publicacion.id) },
                onAlternarVisibilidad = viewModel::alternarVisibilidad
            )

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 84.dp)
            )
        }
    }
}

@Composable
private fun PublicacionDetalleContenido(
    publicacion: Publicacion,
    rol: Rol,
    procesando: Boolean,
    errorAccion: String?,
    onPedirEstePastel: () -> Unit,
    onEditarPublicacion: () -> Unit,
    onAlternarVisibilidad: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val estados = MaterialTheme.pasteleriaColors

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Imagen principal enmarcada con borde sutil y badge de estado flotante
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                shape = MaterialTheme.shapes.large,
                color = colores.surfaceVariant,
                border = BorderStroke(1.dp, colores.outlineVariant)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = publicacion.imagenUrl,
                        contentDescription = publicacion.titulo,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    if (rol == Rol.REPOSTERA) {
                        val badge = if (publicacion.activa) estados.entregado else estados.cancelado
                        Surface(
                            color = badge.fondo,
                            contentColor = badge.texto,
                            shape = RoundedCornerShape(50),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(badge.texto)
                                )
                                Text(
                                    text = if (publicacion.activa) "Publicada" else "Oculta",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Tarjeta principal de información
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = colores.surfaceContainerHighest,
                    contentColor = colores.onSurface
                ),
                border = BorderStroke(1.dp, colores.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = publicacion.titulo,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colores.onSurface
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = colores.primary
                            )
                            Text(
                                text = publicacion.pasteleriaNombre,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colores.onSurfaceVariant
                            )
                        }
                    }

                    // Destacado de precio y porciones en Crema Vainilla
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        color = colores.tertiaryContainer,
                        border = BorderStroke(1.dp, colores.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Para ${publicacion.porciones} porciones",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colores.onSurface
                                )
                                Text(
                                    text = "${publicacion.precioBasePorcion.comoMoneda()} por porción",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colores.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = publicacion.precioTotal.comoMoneda(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = colores.primary
                            )
                        }
                    }

                    HorizontalDivider(color = colores.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sabor sugerido",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colores.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colores.primaryContainer,
                            contentColor = colores.onPrimaryContainer
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cake,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = publicacion.saborNombre,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (!publicacion.descripcion.isNullOrBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Descripción",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colores.onSurfaceVariant
                            )
                            Text(
                                text = publicacion.descripcion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colores.onSurface
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = colores.onSurfaceVariant
                        )
                        Text(
                            text = "Publicado el ${publicacion.fechaPublicacion.comoFecha()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.onSurfaceVariant
                        )
                    }
                }
            }

            errorAccion?.let {
                BannerMensaje(texto = it, esError = true)
            }
        }

        // Barra inferior fija de acciones
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colores.surfaceContainerLowest
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = colores.outlineVariant)

                if (rol == Rol.CLIENTE) {
                    Button(
                        onClick = onPedirEstePastel,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(50.dp)
                    ) {
                        Text(
                            text = "Pedir este pastel",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onEditarPublicacion,
                            enabled = !procesando,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Editar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        val esActiva = publicacion.activa
                        Button(
                            onClick = onAlternarVisibilidad,
                            enabled = !procesando,
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (esActiva) colores.errorContainer else colores.primaryContainer,
                                contentColor = if (esActiva) colores.onErrorContainer else colores.onPrimaryContainer
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            if (procesando) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (esActiva) {
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (esActiva) "Despublicar" else "Publicar",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PublicacionDetalleReposteraPreview() {
    SH01_PasteleriaCRUDTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            PublicacionDetalleContenido(
                publicacion = Publicacion(
                    id = 1,
                    pasteleriaId = 1,
                    pasteleriaNombre = "Dulce Ciruela",
                    titulo = "Pastel Tres Leches Frutos Rojos",
                    descripcion = "Bizcocho esponjoso bañado en tres leches con crema batida artesanal y selección de frutos rojos frescos.",
                    imagenUrl = "",
                    saborId = 1,
                    saborNombre = "Vainilla",
                    porciones = 20,
                    precioBasePorcion = BigDecimal("45.00"),
                    activa = true,
                    fechaPublicacion = Instant.parse("2026-11-10T10:00:00Z")
                ),
                rol = Rol.REPOSTERA,
                procesando = false,
                errorAccion = null,
                onPedirEstePastel = {},
                onEditarPublicacion = {},
                onAlternarVisibilidad = {}
            )
        }
    }
}

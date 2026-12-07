package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoVacio
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.components.FiltrosPublicacionesSeccion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.components.PublicacionCard
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel.OpcionOrdenPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel.PublicacionesUiState
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel.PublicacionesViewModel
import com.javiviz.sh01_pasteleriacrud.ui.theme.SH01_PasteleriaCRUDTheme
import java.math.BigDecimal
import java.time.Instant

/**
 * Catálogo visual de publicaciones:
 *  - CLIENTE: explora por pastelería, sabor y orden; abre detalle para pedir ese pastel.
 *  - REPOSTERA: gestiona sus publicaciones (activas y ocultas), crea nuevas y cambia visibilidad.
 */
@Composable
fun PublicacionesScreen(
    rol: Rol,
    refrescar: Boolean,
    onRefrescado: () -> Unit,
    onPublicacionClick: (Int) -> Unit,
    onNuevaPublicacion: () -> Unit,
    pasteleriaNombre: String? = null,
    viewModel: PublicacionesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(refrescar) {
        if (refrescar) {
            viewModel.recargar()
            onRefrescado()
        }
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumirMensaje()
        }
    }

    PublicacionesContenido(
        rol = rol,
        pasteleriaNombre = pasteleriaNombre,
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onPasteleriaFiltroChange = viewModel::onPasteleriaFiltroChange,
        onSaborFiltroChange = viewModel::onSaborFiltroChange,
        onOrdenChange = viewModel::onOrdenChange,
        onRecargar = viewModel::recargar,
        onCargarMas = viewModel::cargarMas,
        onPublicacionClick = onPublicacionClick,
        onAlternarVisibilidad = viewModel::alternarVisibilidad,
        onNuevaPublicacion = onNuevaPublicacion
    )
}

@Composable
private fun PublicacionesContenido(
    rol: Rol,
    pasteleriaNombre: String?,
    uiState: PublicacionesUiState,
    snackbarHostState: SnackbarHostState,
    onPasteleriaFiltroChange: (Int?) -> Unit,
    onSaborFiltroChange: (Int?) -> Unit,
    onOrdenChange: (OpcionOrdenPublicaciones) -> Unit,
    onRecargar: () -> Unit,
    onCargarMas: () -> Unit,
    onPublicacionClick: (Int) -> Unit,
    onAlternarVisibilidad: (Publicacion) -> Unit,
    onNuevaPublicacion: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val esRepostera = rol == Rol.REPOSTERA
    val error = uiState.error

    val textoBadge = when {
        uiState.cargando && uiState.publicaciones.isEmpty() -> null
        error != null && uiState.publicaciones.isEmpty() -> null
        esRepostera && !pasteleriaNombre.isNullOrBlank() -> "$pasteleriaNombre · ${uiState.totalRegistros}"
        uiState.totalRegistros == 1 -> "1 publicación"
        else -> "${uiState.totalRegistros} publicaciones"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (esRepostera) "Mis publicaciones" else "Explorar pasteles",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colores.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (textoBadge != null) {
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colores.primaryContainer,
                        contentColor = colores.onPrimaryContainer
                    ) {
                        Text(
                            text = textoBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            FiltrosPublicacionesSeccion(
                mostrarFiltroPasteleria = !esRepostera,
                pastelerias = uiState.pastelerias,
                pasteleriaSeleccionadaId = uiState.pasteleriaFiltroId,
                sabores = uiState.sabores,
                saborSeleccionadoId = uiState.saborFiltroId,
                ordenSeleccionado = uiState.ordenSeleccionado,
                onPasteleriaChange = onPasteleriaFiltroChange,
                onSaborChange = onSaborFiltroChange,
                onOrdenChange = onOrdenChange
            )

            Spacer(Modifier.height(12.dp))

            if (uiState.cargando && uiState.publicaciones.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when {
                uiState.cargando && uiState.publicaciones.isEmpty() -> EstadoCargando()

                error != null && uiState.publicaciones.isEmpty() ->
                    EstadoError(mensaje = error, onReintentar = onRecargar)

                uiState.publicaciones.isEmpty() -> {
                    val sinFiltros = uiState.pasteleriaFiltroId == null && uiState.saborFiltroId == null
                    if (esRepostera && sinFiltros) {
                        EstadoVacio(
                            titulo = "Aún no tienes publicaciones",
                            mensaje = "Sube una foto de tus mejores pasteles para mostrarlos a los clientes.",
                            accion = {
                                Button(onClick = onNuevaPublicacion) {
                                    Text("Crear primera publicación")
                                }
                            }
                        )
                    } else {
                        EstadoVacio(
                            titulo = "Sin resultados",
                            mensaje = "No se encontraron publicaciones con los filtros seleccionados."
                        )
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = if (esRepostera) 88.dp else 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(uiState.publicaciones, key = { it.id }) { publicacion ->
                        PublicacionCard(
                            publicacion = publicacion,
                            rol = rol,
                            procesandoVisibilidad = publicacion.id in uiState.procesandoVisibilidadIds,
                            onClick = { onPublicacionClick(publicacion.id) },
                            onAlternarVisibilidad = { onAlternarVisibilidad(publicacion) }
                        )
                    }

                    if (uiState.hayMas) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                if (uiState.cargandoMas) {
                                    CircularProgressIndicator()
                                } else {
                                    OutlinedButton(onClick = onCargarMas) {
                                        Text("Cargar más")
                                    }
                                }
                            }
                        }
                    }

                    if (error != null) {
                        item {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = colores.error
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (esRepostera) 76.dp else 8.dp)
        )

        if (esRepostera) {
            ExtendedFloatingActionButton(
                onClick = onNuevaPublicacion,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva publicación") },
                containerColor = colores.primary,
                contentColor = colores.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MisPublicacionesPreview() {
    SH01_PasteleriaCRUDTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            PublicacionesContenido(
                rol = Rol.REPOSTERA,
                pasteleriaNombre = "Dulce Ciruela",
                uiState = PublicacionesUiState(
                    cargando = false,
                    totalRegistros = 2,
                    sabores = listOf(
                        PastelCatalogo(1, "Vainilla", true, BigDecimal("45.00"), true),
                        PastelCatalogo(2, "Chocolate", true, BigDecimal("50.00"), true)
                    ),
                    publicaciones = listOf(
                        Publicacion(
                            id = 1,
                            pasteleriaId = 1,
                            pasteleriaNombre = "Dulce Ciruela",
                            titulo = "Pastel Tres Leches Frutos Rojos",
                            descripcion = "Bizcocho esponjoso bañado en tres leches con crema batida y frutos del bosque.",
                            imagenUrl = "",
                            saborId = 1,
                            saborNombre = "Vainilla",
                            porciones = 20,
                            precioBasePorcion = BigDecimal("45.00"),
                            activa = true,
                            fechaPublicacion = Instant.parse("2026-11-10T10:00:00Z")
                        ),
                        Publicacion(
                            id = 2,
                            pasteleriaId = 1,
                            pasteleriaNombre = "Dulce Ciruela",
                            titulo = "Red Velvet con Queso Crema",
                            descripcion = "Clásico terciopelo rojo con betún suave de queso crema y decoración artesanal.",
                            imagenUrl = "",
                            saborId = 2,
                            saborNombre = "Chocolate",
                            porciones = 10,
                            precioBasePorcion = BigDecimal("50.00"),
                            activa = false,
                            fechaPublicacion = Instant.parse("2026-11-08T10:00:00Z")
                        )
                    )
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onPasteleriaFiltroChange = {},
                onSaborFiltroChange = {},
                onOrdenChange = {},
                onRecargar = {},
                onCargarMas = {},
                onPublicacionClick = {},
                onAlternarVisibilidad = {},
                onNuevaPublicacion = {}
            )
        }
    }
}

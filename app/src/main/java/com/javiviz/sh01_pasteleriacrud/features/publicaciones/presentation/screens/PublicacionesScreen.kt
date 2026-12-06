package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoVacio
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.components.FiltrosPublicacionesSeccion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.components.PublicacionCard
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel.PublicacionesViewModel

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
    viewModel: PublicacionesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val esRepostera = rol == Rol.REPOSTERA
    val error = uiState.error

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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)) {
                Text(
                    text = if (esRepostera) "Mis publicaciones" else "Explorar pasteles",
                    style = MaterialTheme.typography.titleLarge
                )
                if (!uiState.cargando && error == null) {
                    Text(
                        text = if (uiState.totalRegistros == 1) {
                            "1 publicación"
                        } else {
                            "${uiState.totalRegistros} publicaciones"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FiltrosPublicacionesSeccion(
                mostrarFiltroPasteleria = !esRepostera,
                pastelerias = uiState.pastelerias,
                pasteleriaSeleccionadaId = uiState.pasteleriaFiltroId,
                sabores = uiState.sabores,
                saborSeleccionadoId = uiState.saborFiltroId,
                ordenSeleccionado = uiState.ordenSeleccionado,
                onPasteleriaChange = viewModel::onPasteleriaFiltroChange,
                onSaborChange = viewModel::onSaborFiltroChange,
                onOrdenChange = viewModel::onOrdenChange
            )

            Spacer(Modifier.height(8.dp))

            if (uiState.cargando && uiState.publicaciones.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when {
                uiState.cargando && uiState.publicaciones.isEmpty() -> EstadoCargando()

                error != null && uiState.publicaciones.isEmpty() ->
                    EstadoError(mensaje = error, onReintentar = viewModel::recargar)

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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.publicaciones, key = { it.id }) { publicacion ->
                        PublicacionCard(
                            publicacion = publicacion,
                            rol = rol,
                            procesandoVisibilidad = publicacion.id in uiState.procesandoVisibilidadIds,
                            onClick = { onPublicacionClick(publicacion.id) },
                            onAlternarVisibilidad = { viewModel.alternarVisibilidad(publicacion) }
                        )
                    }

                    if (uiState.hayMas) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                if (uiState.cargandoMas) {
                                    CircularProgressIndicator()
                                } else {
                                    OutlinedButton(onClick = viewModel::cargarMas) {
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
                                color = MaterialTheme.colorScheme.error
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
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }
}

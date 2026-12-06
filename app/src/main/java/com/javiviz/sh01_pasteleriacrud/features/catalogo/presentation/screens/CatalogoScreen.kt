package com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerSinConexion
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BotonPrincipal
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoVacio
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.components.PastelCard
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.components.RellenosSeccion
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.components.TamanosCard
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.viewModel.CatalogoViewModel

/**
 * Misma información para ambos roles, distinta intención:
 *  - CLIENTE: explora y tiene el botón "Hacer un pedido".
 *  - REPOSTERA: vista de consulta, sin botón de pedido.
 */
@Composable
fun CatalogoScreen(
    rol: Rol,
    onHacerPedido: () -> Unit,
    viewModel: CatalogoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarDialogo by remember { mutableStateOf(true) }
    val error = uiState.error

    when {
        uiState.cargando -> EstadoCargando()
        error != null -> EstadoError(mensaje = error, onReintentar = viewModel::cargar)
        uiState.pasteles.isEmpty() && uiState.rellenos.isEmpty() -> EstadoVacio(
            titulo = "Catálogo vacío",
            mensaje = "Aún no hay pasteles disponibles para mostrar.",
            accion = {
                Button(onClick = viewModel::cargar) {
                    Text("Actualizar")
                }
            }
        )
        else -> {
            val config = uiState.config
            if (mostrarDialogo && config != null) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogo = false },
                    title = { Text(text = "Cómo pedir", style = MaterialTheme.typography.titleMedium) },
                    text = { TamanosCard(config = config) },
                    confirmButton = {
                        TextButton(onClick = { mostrarDialogo = false }) {
                            Text("Entendido")
                        }
                    }
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                if (uiState.modoSinConexion) {
                    BannerSinConexion(
                        mensaje = "Modo sin conexión. Mostrando el catálogo guardado.",
                        refrescando = uiState.refrescando,
                        onReintentar = viewModel::cargar,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Text(text = "Pasteles", style = MaterialTheme.typography.titleLarge) }
                    items(uiState.pasteles, key = { it.id }) { pastel -> PastelCard(pastel) }

                    item { RellenosSeccion(uiState.rellenos) }
                }

                if (rol == Rol.CLIENTE) {
                    Surface(shadowElevation = 4.dp) {
                        BotonPrincipal(
                            texto = "Hacer un pedido",
                            onClick = onHacerPedido,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

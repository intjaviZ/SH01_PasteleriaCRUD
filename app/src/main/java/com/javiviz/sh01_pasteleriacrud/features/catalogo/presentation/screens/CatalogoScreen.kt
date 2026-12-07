package com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerSinConexion
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BotonPrincipal
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoVacio
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.components.PastelCard
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.components.RellenosSeccion
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.components.TamanosCard
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.viewModel.CatalogoViewModel
import com.javiviz.sh01_pasteleriacrud.ui.theme.SH01_PasteleriaCRUDTheme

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
                ComoPedirModal(
                    config = config,
                    onDismiss = { mostrarDialogo = false }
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

@Composable
private fun ComoPedirModal(
    config: ConfiguracionTamanos,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        ComoPedirModalContenido(config = config, onDismiss = onDismiss)
    }
}

@Composable
private fun ComoPedirModalContenido(
    config: ConfiguracionTamanos,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colores.surfaceContainerHigh,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colores.tertiaryContainer,
                contentColor = colores.tertiary
            ) {
                Text(
                    text = "Guía rápida",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Cómo pedir",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colores.onSurface
            )

            Spacer(Modifier.height(16.dp))

            TamanosCard(config = config)

            Spacer(Modifier.height(24.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = onDismiss,
                    shape = MaterialTheme.shapes.small,
                    color = colores.primaryContainer,
                    contentColor = colores.onPrimaryContainer,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Text(
                        text = "Entendido",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ComoPedirModalPreview() {
    SH01_PasteleriaCRUDTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ComoPedirModalContenido(
                config = ConfiguracionTamanos(
                    porcionesMinimas = 10,
                    porcionesMaximas = 100,
                    multiplo = 10,
                    opcionesPorciones = (10..100 step 10).toList(),
                    umbralDistribucion = 50,
                    dedicatoriaMaxCaracteres = 50,
                    margenMinimoEntregaHoras = 48,
                    tiposEntrega = listOf("RECOGER_EN_LOCAL", "DOMICILIO"),
                    metodosPago = listOf("EFECTIVO_FISICO")
                ),
                onDismiss = {}
            )
        }
    }
}

package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.presentation.rememberSelectorImagen
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.presentation.rememberControlPermisoUbicacion
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BotonPrincipal
import com.javiviz.sh01_pasteleriacrud.core.ui.components.CampoSelector
import com.javiviz.sh01_pasteleriacrud.core.ui.components.CampoTexto
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.ItemFormAcciones
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.ItemPedidoFormulario
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.SeccionTipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.SelectorFechaEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.NuevoPedidoViewModel

/** Formulario de pedido v1.3 (solo CLIENTE; la ruta está protegida en MainNavHost). */
@Composable
fun NuevoPedidoScreen(
    onPedidoCreado: (Int) -> Unit,
    viewModel: NuevoPedidoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val config = uiState.config
    val errorCatalogo = uiState.errorCatalogo

    var uidEsperandoImagen by remember { mutableStateOf<Int?>(null) }
    val selectorImagen = rememberSelectorImagen { uri ->
        val uid = uidEsperandoImagen
        if (uid != null) {
            viewModel.onImagenReferenciaSeleccionada(uid, uri)
            uidEsperandoImagen = null
        }
    }
    val permisoUbicacion = rememberControlPermisoUbicacion(
        onPermisoConcedido = viewModel::obtenerUbicacionActual
    )

    LaunchedEffect(uiState.pedidoCreadoId) {
        uiState.pedidoCreadoId?.let { id ->
            onPedidoCreado(id)
            viewModel.consumirPedidoCreado()
        }
    }

    when {
        uiState.cargandoCatalogo -> EstadoCargando()

        errorCatalogo != null -> EstadoError(
            mensaje = errorCatalogo,
            onReintentar = viewModel::cargarCatalogo
        )

        config == null -> EstadoError(
            mensaje = "No se pudo cargar la configuración de tamaños.",
            onReintentar = viewModel::cargarCatalogo
        )

        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    val pasteleriaSeleccionada = uiState.pastelerias.firstOrNull { it.id == uiState.pasteleriaId }
                    CampoSelector(
                        etiqueta = if (uiState.pasteleriaBloqueada) {
                            "Pastelería (de la publicación)"
                        } else {
                            "Pastelería"
                        },
                        opciones = uiState.pastelerias,
                        seleccionado = pasteleriaSeleccionada,
                        etiquetaDe = { it.nombre },
                        onSeleccion = { viewModel.onPasteleriaChange(it.id) },
                        error = uiState.errorPasteleria,
                        enabled = !uiState.enviando && !uiState.pasteleriaBloqueada,
                        placeholder = "Selecciona una pastelería"
                    )
                }

                item {
                    SeccionTipoEntrega(
                        tipoEntrega = uiState.tipoEntrega,
                        direccion = uiState.direccionTexto,
                        referencias = uiState.referenciasDireccion,
                        ubicacionConfirmada = uiState.ubicacionConfirmada,
                        sugerenciasDireccion = uiState.sugerenciasDireccion,
                        buscandoDirecciones = uiState.buscandoDirecciones,
                        obteniendoUbicacion = uiState.obteniendoUbicacion,
                        errorUbicacion = uiState.errorUbicacion,
                        erroresDireccion = uiState.erroresDireccion,
                        estadoPermisoUbicacion = permisoUbicacion.estado,
                        enabled = !uiState.enviando,
                        onTipoEntregaChange = viewModel::onTipoEntregaChange,
                        onDireccionChange = viewModel::onDireccionChange,
                        onSugerenciaClick = viewModel::onSugerenciaDireccionClick,
                        onLimpiarDireccion = viewModel::limpiarDireccion,
                        onReferenciasChange = viewModel::onReferenciasDireccionChange,
                        onSolicitarUbicacionGps = permisoUbicacion.solicitar,
                        onAbrirAjustesUbicacion = permisoUbicacion.abrirAjustes
                    )
                }

                item {
                    SelectorFechaEntrega(
                        fecha = uiState.fechaEntrega,
                        hora = uiState.horaEntrega,
                        errores = uiState.erroresFecha,
                        margenHoras = config.margenMinimoEntregaHoras,
                        enabled = !uiState.enviando,
                        onFechaSeleccionada = viewModel::onFechaSeleccionada,
                        onHoraSeleccionada = viewModel::onHoraSeleccionada
                    )
                }

                item {
                    CampoTexto(
                        valor = uiState.notas,
                        onValorChange = viewModel::onNotasChange,
                        etiqueta = "Notas de entrega (opcional)",
                        enabled = !uiState.enviando
                    )
                }

                itemsIndexed(uiState.items, key = { _, item -> item.uid }) { indice, item ->
                    val uid = item.uid
                    ItemPedidoFormulario(
                        indice = indice,
                        item = item,
                        pasteles = uiState.pasteles,
                        rellenos = uiState.rellenos,
                        config = config,
                        puedeQuitar = uiState.items.size > 1,
                        enabled = !uiState.enviando,
                        acciones = ItemFormAcciones(
                            onQuitar = { viewModel.quitarItem(uid) },
                            onPastelChange = { viewModel.onPastelChange(uid, it) },
                            onRellenoChange = { viewModel.onRellenoChange(uid, it) },
                            onPorcionesChange = { viewModel.onPorcionesChange(uid, it) },
                            onColorPrimarioChange = { viewModel.onColorPrimarioChange(uid, it) },
                            onColorSecundarioChange = { viewModel.onColorSecundarioChange(uid, it) },
                            onDedicatoriaChange = { viewModel.onDedicatoriaChange(uid, it) },
                            onSeleccionarImagenReferencia = {
                                uidEsperandoImagen = uid
                                selectorImagen.abrirGaleria()
                            },
                            onQuitarImagenReferencia = { viewModel.quitarImagenReferencia(uid) },
                            onDividirChange = { viewModel.onDividirChange(uid, it) },
                            onAgregarFila = { viewModel.agregarFila(uid) },
                            onQuitarFila = { viewModel.quitarFila(uid, it) },
                            onFilaPorcionesChange = { filaUid, porciones ->
                                viewModel.onFilaPorcionesChange(uid, filaUid, porciones)
                            },
                            onFilaCantidadChange = { filaUid, texto ->
                                viewModel.onFilaCantidadChange(uid, filaUid, texto)
                            }
                        )
                    )
                }

                item {
                    OutlinedButton(
                        onClick = viewModel::agregarItem,
                        enabled = !uiState.enviando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Agregar otro pastel")
                    }
                }

                item {
                    Text(
                        text = "El pago se realiza en efectivo físico.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(shadowElevation = 4.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.errorGeneral?.let { BannerMensaje(texto = it, esError = true) }

                    if (uiState.subiendoImagenes) {
                        Text(
                            text = "Subiendo imagen de referencia...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total estimado", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = uiState.totalEstimado?.comoMoneda() ?: "Por cotizar",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    BotonPrincipal(
                        texto = if (uiState.requiereCotizacion) {
                            "Solicitar cotización"
                        } else {
                            "Confirmar pedido"
                        },
                        onClick = viewModel::onEnviarClick,
                        cargando = uiState.enviando
                    )
                }
            }
        }
    }
}

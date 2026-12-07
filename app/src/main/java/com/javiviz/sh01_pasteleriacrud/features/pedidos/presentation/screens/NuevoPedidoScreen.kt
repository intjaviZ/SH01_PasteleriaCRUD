package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.presentation.rememberSelectorImagen
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.presentation.rememberControlPermisoUbicacion
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.EstadoPermiso
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.CampoSelectorSuave
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.CampoTextoSuave
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.ItemFormAcciones
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.ItemPedidoFormulario
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.SeccionTipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.SelectorFechaEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components.TarjetaSeccionPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.ItemFormUi
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.NuevoPedidoUiState
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel.NuevoPedidoViewModel
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.ui.theme.SH01_PasteleriaCRUDTheme
import java.math.BigDecimal
import java.time.LocalDate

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

        else -> NuevoPedidoContenido(
            uiState = uiState,
            config = config,
            estadoPermisoUbicacion = permisoUbicacion.estado,
            onPasteleriaChange = viewModel::onPasteleriaChange,
            onTipoEntregaChange = viewModel::onTipoEntregaChange,
            onDireccionChange = viewModel::onDireccionChange,
            onSugerenciaClick = viewModel::onSugerenciaDireccionClick,
            onLimpiarDireccion = viewModel::limpiarDireccion,
            onReferenciasChange = viewModel::onReferenciasDireccionChange,
            onSolicitarUbicacionGps = permisoUbicacion.solicitar,
            onAbrirAjustesUbicacion = permisoUbicacion.abrirAjustes,
            onFechaSeleccionada = viewModel::onFechaSeleccionada,
            onHoraSeleccionada = viewModel::onHoraSeleccionada,
            onNotasChange = viewModel::onNotasChange,
            onAgregarItem = viewModel::agregarItem,
            onEnviarClick = viewModel::onEnviarClick,
            accionesItem = { uid ->
                ItemFormAcciones(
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
            }
        )
    }
}

@Composable
private fun NuevoPedidoContenido(
    uiState: NuevoPedidoUiState,
    config: ConfiguracionTamanos,
    estadoPermisoUbicacion: EstadoPermiso,
    onPasteleriaChange: (Int) -> Unit,
    onTipoEntregaChange: (TipoEntrega) -> Unit,
    onDireccionChange: (String) -> Unit,
    onSugerenciaClick: (SugerenciaDireccion) -> Unit,
    onLimpiarDireccion: () -> Unit,
    onReferenciasChange: (String) -> Unit,
    onSolicitarUbicacionGps: () -> Unit,
    onAbrirAjustesUbicacion: () -> Unit,
    onFechaSeleccionada: (LocalDate) -> Unit,
    onHoraSeleccionada: (Int) -> Unit,
    onNotasChange: (String) -> Unit,
    onAgregarItem: () -> Unit,
    onEnviarClick: () -> Unit,
    accionesItem: (Int) -> ItemFormAcciones
) {
    val pasteleriaSeleccionada = uiState.pastelerias.firstOrNull { it.id == uiState.pasteleriaId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tarjeta 1: Entrega (tipo de entrega, dirección/GPS, fecha y hora, notas).
            item {
                TarjetaSeccionPedido {
                    Text(
                        text = "Entrega",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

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
                        estadoPermisoUbicacion = estadoPermisoUbicacion,
                        enabled = !uiState.enviando,
                        onTipoEntregaChange = onTipoEntregaChange,
                        onDireccionChange = onDireccionChange,
                        onSugerenciaClick = onSugerenciaClick,
                        onLimpiarDireccion = onLimpiarDireccion,
                        onReferenciasChange = onReferenciasChange,
                        onSolicitarUbicacionGps = onSolicitarUbicacionGps,
                        onAbrirAjustesUbicacion = onAbrirAjustesUbicacion
                    )

                    SelectorFechaEntrega(
                        fecha = uiState.fechaEntrega,
                        hora = uiState.horaEntrega,
                        errores = uiState.erroresFecha,
                        margenHoras = config.margenMinimoEntregaHoras,
                        enabled = !uiState.enviando,
                        onFechaSeleccionada = onFechaSeleccionada,
                        onHoraSeleccionada = onHoraSeleccionada
                    )

                    CampoTextoSuave(
                        valor = uiState.notas,
                        onValorChange = onNotasChange,
                        etiqueta = "Notas de entrega (opcional)",
                        placeholder = "Ej. Portón blanco, tocar timbre",
                        enabled = !uiState.enviando
                    )
                }
            }

            // Selección de pastelería destino (siempre visible y editable salvo publicación bloqueada).
            item {
                TarjetaSeccionPedido {
                    CampoSelectorSuave(
                        etiqueta = if (uiState.pasteleriaBloqueada) {
                            "Pastelería (de la publicación)"
                        } else {
                            "Pastelería"
                        },
                        opciones = uiState.pastelerias,
                        seleccionado = pasteleriaSeleccionada,
                        etiquetaDe = { it.nombre },
                        onSeleccion = { onPasteleriaChange(it.id) },
                        placeholder = "Selecciona una pastelería",
                        error = uiState.errorPasteleria,
                        enabled = !uiState.enviando && !uiState.pasteleriaBloqueada
                    )
                }
            }

            // Tarjetas de pasteles del pedido.
            itemsIndexed(uiState.items, key = { _, item -> item.uid }) { indice, item ->
                ItemPedidoFormulario(
                    indice = indice,
                    item = item,
                    pasteles = uiState.pasteles,
                    rellenos = uiState.rellenos,
                    config = config,
                    puedeQuitar = uiState.items.size > 1,
                    enabled = !uiState.enviando,
                    acciones = accionesItem(item.uid),
                    pasteleriaNombre = pasteleriaSeleccionada?.nombre
                )
            }

            // Botón secundario "+ Agregar otro pastel".
            item {
                OutlinedButton(
                    onClick = onAgregarItem,
                    enabled = !uiState.enviando,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "+ Agregar otro pastel",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                Text(
                    text = "El pago se realiza en efectivo físico.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // Barra inferior fija con resumen de total y acción principal.
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    uiState.errorGeneral?.let { BannerMensaje(texto = it, esError = true) }

                    if (uiState.subiendoImagenes) {
                        Text(
                            text = "Subiendo imagen de referencia...",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total estimado",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = uiState.totalEstimado?.comoMoneda() ?: "Por cotizar",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(
                        onClick = onEnviarClick,
                        enabled = !uiState.enviando,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (uiState.enviando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current
                            )
                        } else {
                            Text(
                                text = if (uiState.requiereCotizacion) {
                                    "Solicitar cotización"
                                } else {
                                    "Confirmar pedido"
                                },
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

@Preview(showBackground = true, heightDp = 1520)
@Composable
private fun NuevoPedidoPreview() {
    val pastelerias = listOf(
        Pasteleria(id = 1, nombre = "Dulce Ciruela"),
        Pasteleria(id = 2, nombre = "Vainilla & Flor")
    )
    val pasteles = listOf(
        PastelCatalogo(1, "3 leches", true, BigDecimal("25.00"), true),
        PastelCatalogo(2, "Chocolate", true, BigDecimal("28.00"), true)
    )
    val rellenos = listOf(
        Relleno(1, "Oreo", true),
        Relleno(2, "Fresa", true)
    )
    val config = ConfiguracionTamanos(
        porcionesMinimas = 10,
        porcionesMaximas = 100,
        multiplo = 10,
        opcionesPorciones = (10..100 step 10).toList(),
        umbralDistribucion = 50,
        dedicatoriaMaxCaracteres = 50,
        margenMinimoEntregaHoras = 48
    )
    val uiState = NuevoPedidoUiState(
        cargandoCatalogo = false,
        pastelerias = pastelerias,
        pasteles = pasteles,
        rellenos = rellenos,
        config = config,
        pasteleriaId = 1,
        tipoEntrega = TipoEntrega.DOMICILIO,
        direccionTexto = "Av. Paseo de los Marinos #142",
        sugerenciasDireccion = listOf(
            SugerenciaDireccion(
                titulo = "Av. Paseo de los Marinos #142",
                subtitulo = "Centro · 1.4 km",
                direccionCompleta = "Av. Paseo de los Marinos #142, Centro",
                latitud = 22.89,
                longitud = -109.91
            )
        ),
        fechaEntrega = LocalDate.of(2026, 11, 14),
        horaEntrega = 18,
        items = listOf(
            ItemFormUi(
                uid = 0,
                pastelId = 1,
                rellenoId = 1,
                porciones = 20,
                colorPrimario = "#CE93D8",
                colorSecundario = "#90CAF9",
                dedicatoria = "feliz cumpleaños"
            )
        )
    )

    SH01_PasteleriaCRUDTheme(dynamicColor = false) {
        NuevoPedidoContenido(
            uiState = uiState,
            config = config,
            estadoPermisoUbicacion = EstadoPermiso.NO_SOLICITADO,
            onPasteleriaChange = {},
            onTipoEntregaChange = {},
            onDireccionChange = {},
            onSugerenciaClick = {},
            onLimpiarDireccion = {},
            onReferenciasChange = {},
            onSolicitarUbicacionGps = {},
            onAbrirAjustesUbicacion = {},
            onFechaSeleccionada = {},
            onHoraSeleccionada = {},
            onNotasChange = {},
            onAgregarItem = {},
            onEnviarClick = {},
            accionesItem = {
                ItemFormAcciones(
                    onQuitar = {},
                    onPastelChange = {},
                    onRellenoChange = {},
                    onPorcionesChange = {},
                    onColorPrimarioChange = {},
                    onColorSecundarioChange = {},
                    onDedicatoriaChange = {},
                    onSeleccionarImagenReferencia = {},
                    onQuitarImagenReferencia = {},
                    onDividirChange = {},
                    onAgregarFila = {},
                    onQuitarFila = {},
                    onFilaPorcionesChange = { _, _ -> },
                    onFilaCantidadChange = { _, _ -> }
                )
            }
        )
    }
}

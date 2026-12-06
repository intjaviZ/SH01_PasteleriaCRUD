package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.presentation.rememberSelectorImagen
import com.javiviz.sh01_pasteleriacrud.core.ui.comoMoneda
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BotonPrincipal
import com.javiviz.sh01_pasteleriacrud.core.ui.components.CampoSelector
import com.javiviz.sh01_pasteleriacrud.core.ui.components.CampoTexto
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoCargando
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EstadoError
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.components.SelectorFotoPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel.FormularioPublicacionViewModel
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel.ValidadorPublicacion

/** Formulario para crear o editar una publicación (solo REPOSTERA). */
@Composable
fun FormularioPublicacionScreen(
    onGuardadoExitoso: () -> Unit,
    viewModel: FormularioPublicacionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectorImagen = rememberSelectorImagen(onImagenSeleccionada = viewModel::onImagenSeleccionada)
    val errorCarga = uiState.errorCarga

    LaunchedEffect(uiState.guardadoExitoso) {
        if (uiState.guardadoExitoso) {
            onGuardadoExitoso()
            viewModel.consumirGuardado()
        }
    }

    when {
        uiState.cargandoInicial -> EstadoCargando()
        errorCarga != null -> EstadoError(mensaje = errorCarga, onReintentar = viewModel::cargarInicial)
        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SelectorFotoPublicacion(
                    imagenUriLocal = uiState.imagenUriLocal,
                    imagenUrlActual = uiState.imagenUrlActual,
                    error = uiState.errores.imagen,
                    enabled = !uiState.guardando,
                    onElegirFoto = selectorImagen.abrirGaleria
                )

                CampoTexto(
                    valor = uiState.titulo,
                    onValorChange = viewModel::onTituloChange,
                    etiqueta = "Título (${uiState.titulo.length}/${ValidadorPublicacion.TITULO_MAX})",
                    error = uiState.errores.titulo,
                    enabled = !uiState.guardando
                )

                val saborSeleccionado = uiState.sabores.firstOrNull { it.id == uiState.saborId }
                CampoSelector(
                    etiqueta = "Sabor base",
                    opciones = uiState.sabores,
                    seleccionado = saborSeleccionado,
                    etiquetaDe = { it.nombre },
                    onSeleccion = { viewModel.onSaborChange(it.id) },
                    error = uiState.errores.sabor,
                    enabled = !uiState.guardando
                )

                CampoSelector(
                    etiqueta = "Porciones del pastel",
                    opciones = uiState.opcionesPorciones,
                    seleccionado = uiState.porciones,
                    etiquetaDe = { "$it porciones" },
                    onSeleccion = viewModel::onPorcionesChange,
                    error = uiState.errores.porciones,
                    enabled = !uiState.guardando
                )

                CampoTexto(
                    valor = uiState.precioTexto,
                    onValorChange = viewModel::onPrecioChange,
                    etiqueta = "Precio por rebanada / porción (MXN)",
                    error = uiState.errores.precio,
                    enabled = !uiState.guardando,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                uiState.precioTotalCalculado?.let { total ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Precio total (${uiState.porciones} porciones)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = total.comoMoneda(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.descripcion,
                    onValueChange = viewModel::onDescripcionChange,
                    label = {
                        Text("Descripción opcional (${uiState.descripcion.length}/${ValidadorPublicacion.DESCRIPCION_MAX})")
                    },
                    enabled = !uiState.guardando,
                    minLines = 3,
                    maxLines = 5,
                    isError = uiState.errores.descripcion != null,
                    supportingText = uiState.errores.descripcion?.let { err -> { Text(err) } },
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.subiendoImagen) {
                    Text(
                        text = "Subiendo fotografía...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Surface(shadowElevation = 4.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.errorGeneral?.let { BannerMensaje(texto = it, esError = true) }

                    BotonPrincipal(
                        texto = if (uiState.esEdicion) "Guardar cambios" else "Publicar pastel",
                        onClick = viewModel::onGuardarClick,
                        cargando = uiState.guardando
                    )
                }
            }
        }
    }
}

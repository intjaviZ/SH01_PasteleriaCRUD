package com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.model.Usuario
import com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.components.AccionesContactoDirectoCard
import com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.components.FormularioContactoCard
import com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.components.HistorialMensajesContactoSeccion
import com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.viewModel.ContactoViewModel
import kotlinx.coroutines.launch

@Composable
fun ContactoScreen(
    usuario: Usuario,
    viewModel: ContactoViewModel = hiltViewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(usuario.id) {
        viewModel.inicializarConUsuario(usuario)
    }

    val mostrarAviso: (String) -> Unit = { texto ->
        scope.launch { snackbarHostState.showSnackbar(texto) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AccionesContactoDirectoCard(
                cargando = estado.cargandoInfo,
                infoContacto = estado.infoContacto,
                error = estado.errorInfo,
                onReintentar = viewModel::cargarInfoContacto,
                onAbrirCorreo = { email ->
                    abrirIntentSeguro(
                        context = context,
                        intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:$email")
                            putExtra(Intent.EXTRA_SUBJECT, "Consulta desde la app de Pastelería")
                        },
                        mensajeError = "No se encontró una aplicación de correo instalada.",
                        onError = mostrarAviso
                    )
                },
                onAbrirTelefono = { telefono ->
                    abrirIntentSeguro(
                        context = context,
                        intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono")),
                        mensajeError = "No se encontró una aplicación de teléfono disponible.",
                        onError = mostrarAviso
                    )
                },
                onAbrirWhatsapp = { whatsapp ->
                    val digitos = whatsapp.filter { it.isDigit() }
                    abrirIntentSeguro(
                        context = context,
                        intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digitos")),
                        mensajeError = "No se pudo abrir WhatsApp o el navegador.",
                        onError = mostrarAviso
                    )
                }
            )

            FormularioContactoCard(
                estado = estado,
                onNombreChange = viewModel::onNombreChange,
                onEmailChange = viewModel::onEmailChange,
                onTelefonoChange = viewModel::onTelefonoChange,
                onPasteleriaChange = viewModel::onPasteleriaChange,
                onAsuntoChange = viewModel::onAsuntoChange,
                onMensajeChange = viewModel::onMensajeChange,
                onEnviarClick = viewModel::onEnviarClick
            )

            HistorialMensajesContactoSeccion(
                cargando = estado.cargandoHistorial,
                mensajes = estado.mensajes,
                error = estado.errorHistorial,
                onReintentar = viewModel::cargarHistorial
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

private fun abrirIntentSeguro(
    context: Context,
    intent: Intent,
    mensajeError: String,
    onError: (String) -> Unit
) {
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError(mensajeError)
    }
}

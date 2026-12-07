package com.javiviz.sh01_pasteleriacrud.features.login.presentation.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BannerMensaje
import com.javiviz.sh01_pasteleriacrud.core.ui.components.EncabezadoAuth
import com.javiviz.sh01_pasteleriacrud.features.login.presentation.components.LoginFormulario
import com.javiviz.sh01_pasteleriacrud.features.login.presentation.viewModel.LoginViewModel

@Composable
fun LoginScreen(
    registroExitoso: Boolean,
    onIrASignup: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = "file:///android_asset/logo.png",
                contentDescription = "Logo de Pastelería",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(132.dp)
                    .clip(MaterialTheme.shapes.large)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = MaterialTheme.shapes.large
                    )
            )
            Spacer(Modifier.height(16.dp))

            EncabezadoAuth(
                titulo = "Pastelería",
                subtitulo = "Inicia sesión para continuar"
            )
            Spacer(Modifier.height(24.dp))

            if (registroExitoso) {
                BannerMensaje(texto = "Cuenta creada. Ahora inicia sesión.", esError = false)
                Spacer(Modifier.height(12.dp))
            }

            LoginFormulario(
                uiState = uiState,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onSubmit = viewModel::onLoginClick
            )

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onIrASignup, enabled = !uiState.cargando) {
                Text("¿No tienes cuenta? Regístrate")
            }
        }
    }
}

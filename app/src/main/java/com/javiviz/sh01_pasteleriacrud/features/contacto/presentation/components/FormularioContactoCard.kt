package com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.viewModel.ContactoUiState
import com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.viewModel.ContactoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioContactoCard(
    estado: ContactoUiState,
    onNombreChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onTelefonoChange: (String) -> Unit,
    onPasteleriaChange: (Int?) -> Unit,
    onAsuntoChange: (String) -> Unit,
    onMensajeChange: (String) -> Unit,
    onEnviarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    var menuPasteleriaAbierto by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colores.surfaceContainerLow,
        border = BorderStroke(1.dp, colores.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Envíanos un mensaje",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colores.onSurface
            )

            OutlinedTextField(
                value = estado.nombre,
                onValueChange = onNombreChange,
                label = { Text("Nombre") },
                singleLine = true,
                enabled = !estado.enviando,
                isError = estado.nombreError != null,
                supportingText = estado.nombreError?.let { error -> { Text(error) } },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.email,
                onValueChange = onEmailChange,
                label = { Text("Correo electrónico") },
                singleLine = true,
                enabled = !estado.enviando,
                isError = estado.emailError != null,
                supportingText = estado.emailError?.let { error -> { Text(error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.telefono,
                onValueChange = onTelefonoChange,
                label = { Text("Teléfono (opcional)") },
                singleLine = true,
                enabled = !estado.enviando,
                isError = estado.telefonoError != null,
                supportingText = estado.telefonoError?.let { error -> { Text(error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            if (estado.pastelerias.isNotEmpty()) {
                val pasteleriaActual = estado.pastelerias
                    .firstOrNull { it.id == estado.pasteleriaSeleccionadaId }
                    ?.nombre ?: "Soporte general"

                ExposedDropdownMenuBox(
                    expanded = menuPasteleriaAbierto,
                    onExpandedChange = { if (!estado.enviando) menuPasteleriaAbierto = !menuPasteleriaAbierto }
                ) {
                    OutlinedTextField(
                        value = pasteleriaActual,
                        onValueChange = {},
                        readOnly = true,
                        enabled = !estado.enviando,
                        label = { Text("Destinatario (opcional)") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuPasteleriaAbierto)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = menuPasteleriaAbierto,
                        onDismissRequest = { menuPasteleriaAbierto = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Soporte general") },
                            onClick = {
                                onPasteleriaChange(null)
                                menuPasteleriaAbierto = false
                            }
                        )
                        estado.pastelerias.forEach { pasteleria ->
                            DropdownMenuItem(
                                text = { Text(pasteleria.nombre) },
                                onClick = {
                                    onPasteleriaChange(pasteleria.id)
                                    menuPasteleriaAbierto = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = estado.asunto,
                onValueChange = onAsuntoChange,
                label = { Text("Asunto") },
                singleLine = true,
                enabled = !estado.enviando,
                isError = estado.asuntoError != null,
                supportingText = estado.asuntoError?.let { error -> { Text(error) } },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.mensaje,
                onValueChange = onMensajeChange,
                label = { Text("Mensaje") },
                minLines = 4,
                maxLines = 7,
                enabled = !estado.enviando,
                isError = estado.mensajeError != null,
                supportingText = {
                    val texto = estado.mensajeError ?: "${estado.mensaje.length}/${ContactoViewModel.MAX_MENSAJE}"
                    Text(texto)
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            if (estado.errorEnvio != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colores.errorContainer,
                    contentColor = colores.onErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = estado.errorEnvio,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (estado.mensajeExito != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colores.primaryContainer,
                    contentColor = colores.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = estado.mensajeExito,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onEnviarClick,
                enabled = !estado.enviando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.enviando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = colores.onPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Enviando...")
                } else {
                    Text("Enviar mensaje")
                }
            }
        }
    }
}

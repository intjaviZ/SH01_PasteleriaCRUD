package com.javiviz.sh01_pasteleriacrud.core.hardware.permisos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Muestra feedback claro ante rechazo simple o rechazo permanente de un permiso en runtime,
 * con acceso directo a reintentar o abrir Ajustes de la aplicación.
 */
@Composable
fun BannerPermisoDenegado(
    estado: EstadoPermiso,
    mensajeRechazo: String,
    mensajeRechazoPermanente: String,
    onSolicitarDeNuevo: () -> Unit,
    onAbrirAjustes: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (estado != EstadoPermiso.RECHAZADO && estado != EstadoPermiso.RECHAZADO_PERMANENTEMENTE) {
        return
    }

    val esPermanente = estado == EstadoPermiso.RECHAZADO_PERMANENTEMENTE
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (esPermanente) mensajeRechazoPermanente else mensajeRechazo,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(
                onClick = if (esPermanente) onAbrirAjustes else onSolicitarDeNuevo
            ) {
                Text(if (esPermanente) "Ajustes" else "Reintentar")
            }
        }
    }
}

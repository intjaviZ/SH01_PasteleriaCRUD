package com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.ui.comoFechaHoraCorta
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.EstadoMensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.MensajeContacto

@Composable
fun HistorialMensajesContactoSeccion(
    cargando: Boolean,
    mensajes: List<MensajeContacto>,
    error: String?,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Mensajes recientes",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colores.onSurface
        )

        when {
            cargando -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "Cargando mensajes...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colores.onSurfaceVariant
                    )
                }
            }

            error != null -> {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = colores.errorContainer,
                    contentColor = colores.onErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = error, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = onReintentar) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            mensajes.isEmpty() -> {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = colores.surfaceContainerLow,
                    border = BorderStroke(1.dp, colores.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aún no has enviado mensajes de contacto.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colores.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            else -> {
                mensajes.forEach { item ->
                    MensajeContactoItemCard(mensaje = item)
                }
            }
        }
    }
}

@Composable
private fun MensajeContactoItemCard(
    mensaje: MensajeContacto,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colores.surfaceContainerLow,
        border = BorderStroke(1.dp, colores.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mensaje.asunto,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colores.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colores.secondaryContainer,
                    contentColor = colores.onSecondaryContainer
                ) {
                    Text(
                        text = etiquetaEstado(mensaje.estado),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = mensaje.mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = mensaje.fechaCreacion.comoFechaHoraCorta(),
                style = MaterialTheme.typography.labelSmall,
                color = colores.onSurfaceVariant
            )
        }
    }
}

private fun etiquetaEstado(estado: EstadoMensajeContacto): String = when (estado) {
    EstadoMensajeContacto.RECIBIDO -> "Recibido"
    EstadoMensajeContacto.LEIDO -> "Leído"
    EstadoMensajeContacto.RESPONDIDO -> "Respondido"
}

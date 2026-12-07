package com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos

/** Resume las reglas de tamaño, entrega y pago que valida la API, para que el usuario las conozca antes de pedir. */
@Composable
fun TamanosCard(config: ConfiguracionTamanos, modifier: Modifier = Modifier) {
    val colorTexto = MaterialTheme.colorScheme.onSurfaceVariant
    val estilo = MaterialTheme.typography.bodyMedium

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "• Porciones: de ${config.porcionesMinimas} a ${config.porcionesMaximas}, de ${config.multiplo} en ${config.multiplo}.",
            style = estilo,
            color = colorTexto
        )
        Text(
            text = "• Desde ${config.umbralDistribucion} porciones puedes dividir el pedido en varias tortas.",
            style = estilo,
            color = colorTexto
        )
        Text(
            text = "• Dedicatoria de hasta ${config.dedicatoriaMaxCaracteres} caracteres.",
            style = estilo,
            color = colorTexto
        )
        Text(
            text = "• Pide con al menos ${config.margenMinimoEntregaHoras} horas de anticipación.",
            style = estilo,
            color = colorTexto
        )
        if (config.tiposEntrega.isNotEmpty()) {
            val entregas = config.tiposEntrega.joinToString(", ") { etiquetaTipoEntrega(it) }
            Text(
                text = "• Entrega disponible: $entregas.",
                style = estilo,
                color = colorTexto
            )
        }
        if (config.metodosPago.isNotEmpty()) {
            val pagos = config.metodosPago.joinToString(", ") { etiquetaMetodoPago(it) }
            Text(
                text = "• Pago: $pagos.",
                style = estilo,
                color = colorTexto
            )
        }
    }
}

private fun etiquetaTipoEntrega(valor: String): String = when (valor) {
    "RECOGER_EN_LOCAL" -> "recoger en local"
    "DOMICILIO" -> "a domicilio"
    else -> valor.lowercase().replace('_', ' ')
}

private fun etiquetaMetodoPago(valor: String): String = when (valor) {
    "EFECTIVO_FISICO" -> "efectivo físico"
    else -> valor.lowercase().replace('_', ' ')
}

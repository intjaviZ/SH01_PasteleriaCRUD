package com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos

/** Resume las reglas de tamaño, entrega y pago que valida la API, para que el usuario las conozca antes de pedir. */
@Composable
fun TamanosCard(config: ConfiguracionTamanos, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Porciones: de ${config.porcionesMinimas} a ${config.porcionesMaximas}, de ${config.multiplo} en ${config.multiplo}.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Desde ${config.umbralDistribucion} porciones puedes dividir el pedido en varias tortas.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Dedicatoria de hasta ${config.dedicatoriaMaxCaracteres} caracteres.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Pide con al menos ${config.margenMinimoEntregaHoras} horas de anticipación.",
            style = MaterialTheme.typography.bodyMedium
        )
        if (config.tiposEntrega.isNotEmpty()) {
            val entregas = config.tiposEntrega.joinToString(", ") { etiquetaTipoEntrega(it) }
            Text(
                text = "Entrega disponible: $entregas.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (config.metodosPago.isNotEmpty()) {
            val pagos = config.metodosPago.joinToString(", ") { etiquetaMetodoPago(it) }
            Text(
                text = "Pago: $pagos.",
                style = MaterialTheme.typography.bodyMedium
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

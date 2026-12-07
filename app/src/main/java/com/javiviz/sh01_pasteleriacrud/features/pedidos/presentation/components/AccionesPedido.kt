package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido

fun tieneAccionesDisponibles(estado: EstadoPedido, rol: Rol): Boolean {
    val puedeCotizar = rol == Rol.REPOSTERA && estado.puedeCotizar()
    val puedeAceptar = rol == Rol.CLIENTE && estado.puedeAceptarCotizacion()
    val puedePagar = rol == Rol.REPOSTERA && estado.puedePagar()
    val puedeEntregar = rol == Rol.REPOSTERA && estado.puedeEntregar()
    val puedeCancelar = estado.puedeCancelarPor(rol)
    return puedeCotizar || puedeAceptar || puedePagar || puedeEntregar || puedeCancelar
}

/**
 * Botones según rol y estado (contrato v1.3):
 *  - REPOSTERA: cotizar/recotizar (PENDIENTE_PRECIO | COTIZADO), pagar (ORDENADO), entregar (PAGADO), cancelar (hasta PAGADO).
 *  - CLIENTE: aceptar cotización (COTIZADO) y rechazar/cancelar (PENDIENTE_PRECIO | COTIZADO | ORDENADO).
 */
@Composable
fun AccionesPedido(
    estado: EstadoPedido,
    rol: Rol,
    procesando: Boolean,
    onCotizar: () -> Unit,
    onAceptarCotizacion: () -> Unit,
    onPagar: () -> Unit,
    onEntregar: () -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    val shapeBoton = MaterialTheme.shapes.small
    val puedeCotizar = rol == Rol.REPOSTERA && estado.puedeCotizar()
    val puedeAceptar = rol == Rol.CLIENTE && estado.puedeAceptarCotizacion()
    val puedePagar = rol == Rol.REPOSTERA && estado.puedePagar()
    val puedeEntregar = rol == Rol.REPOSTERA && estado.puedeEntregar()
    val puedeCancelar = estado.puedeCancelarPor(rol)

    if (!puedeCotizar && !puedeAceptar && !puedePagar && !puedeEntregar && !puedeCancelar) return

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (puedeCotizar) {
            BotonAccionPrimaria(
                texto = if (estado == EstadoPedido.COTIZADO) "Recotizar pedido" else "Cotizar pedido",
                enabled = !procesando,
                onClick = onCotizar
            )
        }
        if (puedeAceptar) {
            BotonAccionPrimaria(
                texto = "Aceptar cotización",
                enabled = !procesando,
                onClick = onAceptarCotizacion
            )
        }
        if (puedePagar) {
            BotonAccionPrimaria(
                texto = "Registrar pago",
                enabled = !procesando,
                onClick = onPagar
            )
        }
        if (puedeEntregar) {
            BotonAccionPrimaria(
                texto = "Marcar como entregado",
                enabled = !procesando,
                onClick = onEntregar
            )
        }
        if (puedeCancelar) {
            val etiquetaCancelar = if (rol == Rol.CLIENTE && estado == EstadoPedido.COTIZADO) {
                "Rechazar cotización / Cancelar"
            } else {
                "Cancelar pedido"
            }
            Button(
                onClick = onCancelar,
                enabled = !procesando,
                shape = shapeBoton,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colores.errorContainer,
                    contentColor = colores.onErrorContainer
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = etiquetaCancelar,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun BotonAccionPrimaria(
    texto: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

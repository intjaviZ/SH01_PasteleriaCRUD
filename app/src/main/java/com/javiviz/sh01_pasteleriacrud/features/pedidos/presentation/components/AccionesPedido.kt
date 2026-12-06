package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.components.BotonPrincipal
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido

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
    val puedeCotizar = rol == Rol.REPOSTERA && estado.puedeCotizar()
    val puedeAceptar = rol == Rol.CLIENTE && estado.puedeAceptarCotizacion()
    val puedePagar = rol == Rol.REPOSTERA && estado.puedePagar()
    val puedeEntregar = rol == Rol.REPOSTERA && estado.puedeEntregar()
    val puedeCancelar = estado.puedeCancelarPor(rol)

    if (!puedeCotizar && !puedeAceptar && !puedePagar && !puedeEntregar && !puedeCancelar) return

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (puedeCotizar) {
            BotonPrincipal(
                texto = if (estado == EstadoPedido.COTIZADO) "Recotizar pedido" else "Cotizar pedido",
                onClick = onCotizar,
                enabled = !procesando
            )
        }
        if (puedeAceptar) {
            BotonPrincipal(
                texto = "Aceptar cotización",
                onClick = onAceptarCotizacion,
                enabled = !procesando
            )
        }
        if (puedePagar) {
            BotonPrincipal(texto = "Registrar pago", onClick = onPagar, enabled = !procesando)
        }
        if (puedeEntregar) {
            BotonPrincipal(texto = "Marcar como entregado", onClick = onEntregar, enabled = !procesando)
        }
        if (puedeCancelar) {
            val etiquetaCancelar = if (rol == Rol.CLIENTE && estado == EstadoPedido.COTIZADO) {
                "Rechazar cotización / Cancelar"
            } else {
                "Cancelar pedido"
            }
            OutlinedButton(
                onClick = onCancelar,
                enabled = !procesando,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(etiquetaCancelar)
            }
        }
    }
}

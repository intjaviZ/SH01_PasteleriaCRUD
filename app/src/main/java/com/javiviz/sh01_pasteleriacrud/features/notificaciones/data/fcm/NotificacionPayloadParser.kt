package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.fcm

import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.model.NotificacionPedidoPayload
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.model.TipoEventoNotificacion

/**
 * Convierte el mapa `data` y `notification` de FCM en un `NotificacionPedidoPayload` seguro.
 * Kotlin puro para facilitar pruebas unitarias.
 */
object NotificacionPayloadParser {

    const val CLAVE_PEDIDO_ID = "pedido_id"
    const val CLAVE_TIPO = "tipo"
    const val CLAVE_ESTADO = "estado"

    fun parsear(
        data: Map<String, String>,
        tituloNotificacion: String?,
        cuerpoNotificacion: String?
    ): NotificacionPedidoPayload? {
        val pedidoId = data[CLAVE_PEDIDO_ID]?.trim()?.toIntOrNull()?.takeIf { it > 0 } ?: return null
        val tipo = TipoEventoNotificacion.desdeTexto(data[CLAVE_TIPO])
        val estado = data[CLAVE_ESTADO]?.trim()?.takeIf { it.isNotEmpty() }

        val titulo = tituloNotificacion?.trim()?.takeIf { it.isNotEmpty() }
            ?: tituloPorDefecto(tipo, pedidoId)
        val cuerpo = cuerpoNotificacion?.trim()?.takeIf { it.isNotEmpty() }
            ?: cuerpoPorDefecto(tipo, pedidoId, estado)

        return NotificacionPedidoPayload(
            pedidoId = pedidoId,
            tipo = tipo,
            estado = estado,
            titulo = titulo,
            cuerpo = cuerpo
        )
    }

    private fun tituloPorDefecto(tipo: TipoEventoNotificacion?, pedidoId: Int): String = when (tipo) {
        TipoEventoNotificacion.NUEVO_PEDIDO -> "Nuevo pedido #$pedidoId"
        TipoEventoNotificacion.COTIZACION_LISTA -> "Cotización lista · Pedido #$pedidoId"
        TipoEventoNotificacion.COTIZACION_ACEPTADA -> "Cotización aceptada · Pedido #$pedidoId"
        TipoEventoNotificacion.PEDIDO_CANCELADO -> "Pedido #$pedidoId cancelado"
        TipoEventoNotificacion.PEDIDO_ENTREGADO -> "Pedido #$pedidoId entregado"
        null -> "Actualización del pedido #$pedidoId"
    }

    private fun cuerpoPorDefecto(
        tipo: TipoEventoNotificacion?,
        pedidoId: Int,
        estado: String?
    ): String = when (tipo) {
        TipoEventoNotificacion.NUEVO_PEDIDO ->
            if (estado == "PENDIENTE_PRECIO") {
                "Tienes un nuevo pedido pendiente de cotizar."
            } else {
                "Recibiste un nuevo pedido. Toca para ver los detalles."
            }
        TipoEventoNotificacion.COTIZACION_LISTA ->
            "Tu pedido ya tiene precio cotizado. Toca para revisarlo y aceptar."
        TipoEventoNotificacion.COTIZACION_ACEPTADA ->
            "El cliente aceptó la cotización del pedido #$pedidoId."
        TipoEventoNotificacion.PEDIDO_CANCELADO ->
            "El pedido #$pedidoId fue cancelado. Toca para ver el motivo."
        TipoEventoNotificacion.PEDIDO_ENTREGADO ->
            "Tu pedido #$pedidoId fue marcado como entregado."
        null -> "Toca para ver el estado actualizado de tu pedido."
    }
}

package com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.model

enum class TipoEventoNotificacion {
    NUEVO_PEDIDO,
    COTIZACION_LISTA,
    COTIZACION_ACEPTADA,
    PEDIDO_CANCELADO,
    PEDIDO_ENTREGADO;

    companion object {
        fun desdeTexto(valor: String?): TipoEventoNotificacion? =
            entries.firstOrNull { it.name == valor?.trim()?.uppercase() }
    }
}

data class NotificacionPedidoPayload(
    val pedidoId: Int,
    val tipo: TipoEventoNotificacion?,
    val estado: String?,
    val titulo: String,
    val cuerpo: String
)

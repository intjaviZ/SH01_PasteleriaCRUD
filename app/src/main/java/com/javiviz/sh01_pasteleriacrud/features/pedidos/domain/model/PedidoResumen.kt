package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model

import java.math.BigDecimal
import java.time.Instant

/** Fila de GET /pedidos: pedido sin items, con resumen de pastelería, tipo de entrega y conteo. */
data class PedidoResumen(
    val id: Int,
    val clienteId: Int,
    val pasteleria: PasteleriaResumen? = null,
    val fechaCreacion: Instant,
    val fechaEntregaEsperada: Instant,
    val estado: EstadoPedido,
    val totalEstimado: BigDecimal?,
    val metodoPago: MetodoPago,
    val tipoEntrega: TipoEntrega = TipoEntrega.RECOGER_EN_LOCAL,
    val notasEntrega: String?,
    val totalItems: Int
)

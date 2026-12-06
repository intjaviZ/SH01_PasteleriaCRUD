package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model

import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import java.math.BigDecimal
import java.time.Instant

/** Pedido completo (detalle / creación). `totalEstimado` es null mientras está en `PENDIENTE_PRECIO`. */
data class Pedido(
    val id: Int,
    val clienteId: Int,
    val cliente: ClienteResumen?,
    val pasteleria: PasteleriaResumen? = null,
    val fechaCreacion: Instant,
    val fechaEntregaEsperada: Instant,
    val estado: EstadoPedido,
    val totalEstimado: BigDecimal?,
    val metodoPago: MetodoPago,
    val tipoEntrega: TipoEntrega = TipoEntrega.RECOGER_EN_LOCAL,
    val direccionEntrega: DireccionEntrega? = null,
    val notasEntrega: String?,
    val notasCotizacion: String? = null,
    val motivoCancelacion: String? = null,
    val canceladoPor: Rol? = null,
    val items: List<ItemPedido>
) {
    fun totalPorciones(): Int = items.sumOf { it.porcionesTotales }
}

data class ClienteResumen(
    val id: Int,
    val nombre: String,
    val telefono: String?
)

package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model

import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import java.math.BigDecimal
import java.time.Instant

/** Respuesta resumida de /cotizar, /aceptar-cotizacion, /pagar, /entregar y /cancelar. */
data class CambioEstadoPedido(
    val id: Int,
    val estado: EstadoPedido,
    val fechaCambio: Instant?,
    val totalEstimado: BigDecimal? = null,
    val notasCotizacion: String? = null,
    val montoRecibido: BigDecimal? = null,
    val motivoCancelacion: String? = null,
    val canceladoPor: Rol? = null
)

package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model

import com.javiviz.sh01_pasteleriacrud.core.model.Rol

/**
 * Máquina de estados v1.3:
 *  - Con imagen de referencia: PENDIENTE_PRECIO -> (/cotizar) -> COTIZADO -> (/aceptar-cotizacion) -> ORDENADO
 *  - Sin imagen de referencia: ORDENADO -> (/pagar) -> PAGADO -> (/entregar) -> ENTREGADO
 *  - Cancelación: CLIENTE hasta ORDENADO; REPOSTERA hasta PAGADO.
 */
enum class EstadoPedido {
    PENDIENTE_PRECIO,
    COTIZADO,
    ORDENADO,
    PAGADO,
    ENTREGADO,
    CANCELADO;

    fun puedeCotizar(): Boolean = this == PENDIENTE_PRECIO || this == COTIZADO

    fun puedeAceptarCotizacion(): Boolean = this == COTIZADO

    fun puedePagar(): Boolean = this == ORDENADO

    fun puedeEntregar(): Boolean = this == PAGADO

    fun puedeCancelarPor(rol: Rol): Boolean = when (rol) {
        Rol.REPOSTERA -> this == PENDIENTE_PRECIO || this == COTIZADO || this == ORDENADO || this == PAGADO
        Rol.CLIENTE -> this == PENDIENTE_PRECIO || this == COTIZADO || this == ORDENADO
    }
}

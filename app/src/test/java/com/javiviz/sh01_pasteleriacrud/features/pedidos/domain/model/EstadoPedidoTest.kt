package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model

import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EstadoPedidoTest {

    @Test
    fun reglasDeTransicionV13PorRolYEstado() {
        assertTrue(EstadoPedido.PENDIENTE_PRECIO.puedeCotizar())
        assertTrue(EstadoPedido.COTIZADO.puedeCotizar())
        assertFalse(EstadoPedido.ORDENADO.puedeCotizar())

        assertTrue(EstadoPedido.COTIZADO.puedeAceptarCotizacion())
        assertFalse(EstadoPedido.PENDIENTE_PRECIO.puedeAceptarCotizacion())

        assertTrue(EstadoPedido.PENDIENTE_PRECIO.puedeCancelarPor(Rol.CLIENTE))
        assertTrue(EstadoPedido.COTIZADO.puedeCancelarPor(Rol.CLIENTE))
        assertTrue(EstadoPedido.ORDENADO.puedeCancelarPor(Rol.CLIENTE))
        assertFalse(EstadoPedido.PAGADO.puedeCancelarPor(Rol.CLIENTE))

        assertTrue(EstadoPedido.PAGADO.puedeCancelarPor(Rol.REPOSTERA))
        assertFalse(EstadoPedido.ENTREGADO.puedeCancelarPor(Rol.REPOSTERA))
    }
}

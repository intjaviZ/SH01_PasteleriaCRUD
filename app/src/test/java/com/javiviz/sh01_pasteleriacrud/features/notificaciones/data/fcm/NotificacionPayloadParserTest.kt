package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.fcm

import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.model.TipoEventoNotificacion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificacionPayloadParserTest {

    @Test
    fun payloadCompleto_parseaPedidoTipoEstadoYTextos() {
        val payload = NotificacionPayloadParser.parsear(
            data = mapOf(
                "tipo" to "COTIZACION_LISTA",
                "pedido_id" to "302",
                "estado" to "COTIZADO"
            ),
            tituloNotificacion = "Tu cotización está lista",
            cuerpoNotificacion = "El precio final es $1,450.00"
        )

        assertNotNull(payload)
        assertEquals(302, payload?.pedidoId)
        assertEquals(TipoEventoNotificacion.COTIZACION_LISTA, payload?.tipo)
        assertEquals("COTIZADO", payload?.estado)
        assertEquals("Tu cotización está lista", payload?.titulo)
        assertEquals("El precio final es $1,450.00", payload?.cuerpo)
    }

    @Test
    fun mensajeSoloData_generaTituloYCuerpoPorDefecto() {
        val payload = NotificacionPayloadParser.parsear(
            data = mapOf(
                "tipo" to "NUEVO_PEDIDO",
                "pedido_id" to "45",
                "estado" to "PENDIENTE_PRECIO"
            ),
            tituloNotificacion = null,
            cuerpoNotificacion = null
        )

        assertNotNull(payload)
        assertEquals(45, payload?.pedidoId)
        assertTrue(payload?.titulo?.contains("45") == true)
        assertTrue(payload?.cuerpo?.contains("cotizar") == true)
    }

    @Test
    fun sinPedidoIdValido_devuelveNull() {
        assertNull(NotificacionPayloadParser.parsear(emptyMap(), "Hola", "Mundo"))
        assertNull(NotificacionPayloadParser.parsear(mapOf("pedido_id" to "abc"), "Hola", "Mundo"))
    }
}

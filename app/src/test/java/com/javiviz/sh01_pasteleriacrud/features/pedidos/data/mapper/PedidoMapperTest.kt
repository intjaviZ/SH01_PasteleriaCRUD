package com.javiviz.sh01_pasteleriacrud.features.pedidos.data.mapper

import com.javiviz.sh01_pasteleriacrud.core.network.NetworkConfig
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.NuevoPedidoRequestDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.PedidoDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.DireccionEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.EstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoItemPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class PedidoMapperTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun pedidoPendientePrecio_mapeaNulosYResuelveImagenReferencia() {
        val raw = """
            {
              "id": 302,
              "cliente_id": 10,
              "pasteleria": { "id": 4, "nombre": "Dulce Aroma" },
              "fecha_creacion": "2026-11-10T10:00:00Z",
              "fecha_entrega_esperada": "2026-11-15T14:00:00Z",
              "estado": "PENDIENTE_PRECIO",
              "total_estimado": null,
              "metodo_pago": "EFECTIVO_FISICO",
              "tipo_entrega": "DOMICILIO",
              "direccion_entrega": {
                "direccion": "Av. Central 123",
                "referencias": "Portón verde",
                "latitud": 16.7531,
                "longitud": -93.1161
              },
              "items": [
                {
                  "id": 1,
                  "pastel_catalogo_id": 2,
                  "pastel_nombre": "Chocolate",
                  "porciones_totales": 30,
                  "precio_unitario": null,
                  "imagen_referencia_id": 90,
                  "imagen_referencia_url": "/api/v1/imagenes/90"
                }
              ]
            }
        """.trimIndent()

        val pedido = json.decodeFromString(PedidoDto.serializer(), raw).toPedido()

        assertEquals(EstadoPedido.PENDIENTE_PRECIO, pedido.estado)
        assertNull(pedido.totalEstimado)
        assertEquals("Dulce Aroma", pedido.pasteleria?.nombre)
        assertEquals(TipoEntrega.DOMICILIO, pedido.tipoEntrega)
        assertEquals(16.7531, pedido.direccionEntrega?.latitud)
        assertEquals(
            "${NetworkConfig.SERVER_ORIGIN}/api/v1/imagenes/90",
            pedido.items.first().imagenReferenciaUrl
        )
        assertNull(pedido.items.first().subtotal())
    }

    @Test
    fun recogerEnLocal_omiteDireccionEntregaEnJson() {
        val request = NuevoPedido(
            pasteleriaId = 4,
            fechaEntregaEsperada = Instant.parse("2026-11-15T14:00:00Z"),
            tipoEntrega = TipoEntrega.RECOGER_EN_LOCAL,
            direccionEntrega = DireccionEntrega("Calle Falsa 123", latitud = 16.0, longitud = -93.0),
            notasEntrega = null,
            items = listOf(
                NuevoItemPedido(
                    pastelId = 1,
                    rellenoId = 2,
                    porcionesTotales = 20,
                    publicacionId = 7
                )
            )
        ).toRequestDto()

        val encoded = json.encodeToString(NuevoPedidoRequestDto.serializer(), request)

        assertTrue(encoded.contains("\"pasteleria_id\":4"))
        assertTrue(encoded.contains("\"tipo_entrega\":\"RECOGER_EN_LOCAL\""))
        assertFalse(encoded.contains("direccion_entrega"))
        assertTrue(encoded.contains("\"publicacion_id\":7"))
    }
}

package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.mapper

import com.javiviz.sh01_pasteleriacrud.core.network.NetworkConfig
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.EditarPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionesPaginadasDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class PublicacionesMapperTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun publicacionesPaginadas_deserializaYResuelveImagenRelativa() {
        val raw = """
            {
              "data": [
                {
                  "id": 7,
                  "pasteleria_id": 4,
                  "pasteleria_nombre": "Dulce Aroma",
                  "titulo": "Pastel Selva Negra",
                  "descripcion": "Bizcocho de chocolate con cerezas",
                  "imagen_url": "/api/v1/imagenes/90",
                  "sabor_id": 2,
                  "sabor_nombre": "Chocolate",
                  "porciones": 10,
                  "precio_base_porcion": 25.0,
                  "precio_total": 250.0,
                  "activa": true,
                  "fecha_publicacion": "2026-11-15T14:00:00Z",
                  "fecha_actualizacion": "2026-11-16T10:00:00Z"
                }
              ],
              "paginacion": {
                "page": 1,
                "limit": 12,
                "total_registros": 1,
                "total_paginas": 1
              }
            }
        """.trimIndent()

        val pagina = json.decodeFromString(PublicacionesPaginadasDto.serializer(), raw)
            .toPaginaPublicaciones()

        assertEquals(1, pagina.data.size)
        val pub = pagina.data.first()
        assertEquals("Dulce Aroma", pub.pasteleriaNombre)
        assertEquals("${NetworkConfig.SERVER_ORIGIN}/api/v1/imagenes/90", pub.imagenUrl)
        assertEquals(10, pub.porciones)
        assertEquals(0, BigDecimal("25.0").compareTo(pub.precioBasePorcion))
        assertEquals(0, BigDecimal("250.0").compareTo(pub.precioTotal))
        assertTrue(pub.activa)
    }

    @Test
    fun editarPublicacion_serializaSoloCamposModificados() {
        val dto = EditarPublicacion(
            titulo = "Nuevo título",
            precioBasePorcion = BigDecimal("52.00")
        ).toRequestDto()

        val encoded = json.encodeToString(EditarPublicacionRequestDto.serializer(), dto)

        assertTrue(encoded.contains("\"titulo\":\"Nuevo título\""))
        assertTrue(encoded.contains("\"precio_base_porcion\":52.0"))
        assertFalse(encoded.contains("imagen_id"))
        assertFalse(encoded.contains("sabor_id"))
        assertFalse(encoded.contains("descripcion"))
    }
}

package com.javiviz.sh01_pasteleriacrud.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlImagenesHelperTest {

    @Test
    fun rutaRelativaConApiV1_noDuplicaSegmento() {
        val url = UrlImagenesHelper.resolverUrl(
            ruta = "/api/v1/imagenes/90",
            origenServidor = "https://pasteleria.test",
            baseUrl = "https://pasteleria.test/api/v1/"
        )
        assertEquals("https://pasteleria.test/api/v1/imagenes/90", url)
    }

    @Test
    fun rutaRelativaSinBarraInicial_resuelveCorrectamente() {
        val conApi = UrlImagenesHelper.resolverUrl(
            ruta = "api/v1/imagenes/15",
            origenServidor = "https://pasteleria.test",
            baseUrl = "https://pasteleria.test/api/v1/"
        )
        val soloRecurso = UrlImagenesHelper.resolverUrl(
            ruta = "imagenes/15",
            origenServidor = "https://pasteleria.test",
            baseUrl = "https://pasteleria.test/api/v1/"
        )
        assertEquals("https://pasteleria.test/api/v1/imagenes/15", conApi)
        assertEquals("https://pasteleria.test/api/v1/imagenes/15", soloRecurso)
    }

    @Test
    fun urlAbsoluta_seMantieneIntacta() {
        val url = UrlImagenesHelper.resolverUrl("https://cdn.otro.test/img/1.webp")
        assertEquals("https://cdn.otro.test/img/1.webp", url)
    }

    @Test
    fun rutaNulaOVacia_devuelveNull() {
        assertNull(UrlImagenesHelper.resolverUrl(null))
        assertNull(UrlImagenesHelper.resolverUrl("   "))
    }

    @Test
    fun urlPorId_construyeRutaCompleta() {
        assertEquals(
            "https://pasteleria.test/api/v1/imagenes/42",
            UrlImagenesHelper.urlPorId(42, origenServidor = "https://pasteleria.test/")
        )
    }
}

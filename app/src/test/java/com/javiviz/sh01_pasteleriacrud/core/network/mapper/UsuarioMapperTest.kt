package com.javiviz.sh01_pasteleriacrud.core.network.mapper

import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.network.dto.UsuarioDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsuarioMapperTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun repostera_deserializaYMapeaDatosDePasteleria() {
        val raw = """
            {
              "id": 3,
              "nombre": "María Pérez",
              "email": "maria@dulcearoma.com",
              "rol": "REPOSTERA",
              "pasteleria_id": 4,
              "pasteleria_nombre": "Dulce Aroma"
            }
        """.trimIndent()

        val usuario = json.decodeFromString(UsuarioDto.serializer(), raw).toUsuario()

        assertEquals(3, usuario.id)
        assertEquals("María Pérez", usuario.nombre)
        assertEquals(Rol.REPOSTERA, usuario.rol)
        assertEquals(4, usuario.pasteleriaId)
        assertEquals("Dulce Aroma", usuario.pasteleriaNombre)
    }

    @Test
    fun cliente_mapeaCamposDePasteleriaComoNulos() {
        val raw = """
            {
              "id": 10,
              "nombre": "Ana López",
              "email": "ana@correo.com",
              "rol": "CLIENTE",
              "pasteleria_id": null,
              "pasteleria_nombre": null
            }
        """.trimIndent()

        val usuario = json.decodeFromString(UsuarioDto.serializer(), raw).toUsuario()

        assertEquals(Rol.CLIENTE, usuario.rol)
        assertNull(usuario.pasteleriaId)
        assertNull(usuario.pasteleriaNombre)
    }
}

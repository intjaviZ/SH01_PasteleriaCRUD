package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorPublicacionTest {

    @Test
    fun formularioCreacionValido_noProduceErrores() {
        val estado = FormularioPublicacionUiState(
            esEdicion = false,
            titulo = "Pastel Tres Leches",
            descripcion = "Decorado con fruta fresca",
            saborId = 1,
            precioTexto = "45.50",
            imagenUriLocal = "content://media/picker/1"
        )

        val errores = ValidadorPublicacion.validar(estado)

        assertFalse(errores.hayErrores())
    }

    @Test
    fun creacionSinImagenYTituloCortoYPrecioInvalido_reportaErrores() {
        val estado = FormularioPublicacionUiState(
            esEdicion = false,
            titulo = "Ab",
            descripcion = "x".repeat(501),
            saborId = null,
            precioTexto = "12.345",
            imagenUriLocal = null
        )

        val errores = ValidadorPublicacion.validar(estado)

        assertTrue(errores.hayErrores())
        assertNotNull(errores.titulo)
        assertNotNull(errores.descripcion)
        assertNotNull(errores.sabor)
        assertNotNull(errores.precio)
        assertNotNull(errores.imagen)
    }

    @Test
    fun edicionConImagenExistenteYSinNuevaUri_esValida() {
        val estado = FormularioPublicacionUiState(
            esEdicion = true,
            titulo = "Pastel Red Velvet",
            saborId = 2,
            precioTexto = "60",
            imagenUrlActual = "https://pasteleria.test/api/v1/imagenes/12",
            imagenUriLocal = null
        )

        val errores = ValidadorPublicacion.validar(estado)

        assertNull(errores.imagen)
        assertFalse(errores.hayErrores())
    }
}

package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import java.math.BigDecimal

/**
 * Validaciones de negocio del formulario de publicación según el contrato API v1.3:
 *  - titulo: 3 a 80 caracteres
 *  - descripcion: opcional, máx. 500 caracteres
 *  - saborId: obligatorio
 *  - porciones: obligatorio y dentro de las opciones permitidas (múltiplo de 10 entre 10 y 100)
 *  - precioBasePorcion: > 0, máx. 2 decimales
 *  - imagen: obligatoria al crear; opcional al editar si ya existe una foto previa
 */
object ValidadorPublicacion {

    const val TITULO_MIN = 3
    const val TITULO_MAX = 80
    const val DESCRIPCION_MAX = 500

    fun validar(state: FormularioPublicacionUiState): ErroresPublicacion {
        val tituloLimpio = state.titulo.trim()
        val errorTitulo = when {
            tituloLimpio.isEmpty() -> "Ingresa un título para la publicación."
            tituloLimpio.length < TITULO_MIN -> "El título debe tener al menos $TITULO_MIN caracteres."
            tituloLimpio.length > TITULO_MAX -> "El título no puede superar $TITULO_MAX caracteres."
            else -> null
        }

        val errorDescripcion = if (state.descripcion.trim().length > DESCRIPCION_MAX) {
            "La descripción no puede superar $DESCRIPCION_MAX caracteres."
        } else null

        val errorSabor = if (state.saborId == null) {
            "Selecciona el sabor base del pastel."
        } else null

        val errorPorciones = when {
            state.porciones == null -> "Selecciona para cuántas porciones es el pastel."
            state.opcionesPorciones.isNotEmpty() && state.porciones !in state.opcionesPorciones ->
                "Selecciona una cantidad válida de porciones."
            else -> null
        }

        val errorPrecio = validarPrecio(state.precioTexto)

        val tieneImagen = !state.imagenUriLocal.isNullOrBlank() ||
            (state.esEdicion && !state.imagenUrlActual.isNullOrBlank())
        val errorImagen = if (!tieneImagen) {
            "Selecciona una foto del pastel desde tu galería."
        } else null

        return ErroresPublicacion(
            titulo = errorTitulo,
            descripcion = errorDescripcion,
            sabor = errorSabor,
            porciones = errorPorciones,
            precio = errorPrecio,
            imagen = errorImagen
        )
    }

    fun parsearPrecio(texto: String): BigDecimal? =
        texto.trim().replace(',', '.').toBigDecimalOrNull()

    private fun validarPrecio(texto: String): String? {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return "Ingresa el precio por porción."
        val valor = parsearPrecio(limpio) ?: return "Ingresa un precio numérico válido."
        if (valor <= BigDecimal.ZERO) return "El precio debe ser mayor a 0."
        val decimales = valor.stripTrailingZeros().scale().coerceAtLeast(0)
        if (decimales > 2) return "Usa como máximo 2 decimales."
        return null
    }
}

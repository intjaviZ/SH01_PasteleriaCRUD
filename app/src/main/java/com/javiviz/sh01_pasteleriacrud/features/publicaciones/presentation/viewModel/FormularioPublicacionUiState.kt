package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import java.math.BigDecimal

data class ErroresPublicacion(
    val titulo: String? = null,
    val descripcion: String? = null,
    val sabor: String? = null,
    val porciones: String? = null,
    val precio: String? = null,
    val imagen: String? = null
) {
    fun hayErrores(): Boolean =
        listOf(titulo, descripcion, sabor, porciones, precio, imagen).any { it != null }
}

data class FormularioPublicacionUiState(
    val esEdicion: Boolean = false,
    val cargandoInicial: Boolean = true,
    val errorCarga: String? = null,
    val sabores: List<PastelCatalogo> = emptyList(),
    val opcionesPorciones: List<Int> = OPCIONES_PORCIONES_DEFECTO,

    val titulo: String = "",
    val descripcion: String = "",
    val saborId: Int? = null,
    val porciones: Int? = null,
    val precioTexto: String = "",
    val imagenUrlActual: String? = null,
    val imagenUriLocal: String? = null,

    val errores: ErroresPublicacion = ErroresPublicacion(),
    val guardando: Boolean = false,
    val subiendoImagen: Boolean = false,
    val errorGeneral: String? = null,
    val guardadoExitoso: Boolean = false
) {
    /** Vista previa del precio total que verá el cliente en la publicación (`precioPorcion × porciones`). */
    val precioTotalCalculado: BigDecimal?
        get() {
            val porc = porciones ?: return null
            val precio = ValidadorPublicacion.parsearPrecio(precioTexto) ?: return null
            if (precio <= BigDecimal.ZERO) return null
            return precio.multiply(BigDecimal(porc))
        }

    companion object {
        val OPCIONES_PORCIONES_DEFECTO = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
    }
}

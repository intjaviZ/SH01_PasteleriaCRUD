package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo

data class ErroresPublicacion(
    val titulo: String? = null,
    val descripcion: String? = null,
    val sabor: String? = null,
    val precio: String? = null,
    val imagen: String? = null
) {
    fun hayErrores(): Boolean =
        listOf(titulo, descripcion, sabor, precio, imagen).any { it != null }
}

data class FormularioPublicacionUiState(
    val esEdicion: Boolean = false,
    val cargandoInicial: Boolean = true,
    val errorCarga: String? = null,
    val sabores: List<PastelCatalogo> = emptyList(),

    val titulo: String = "",
    val descripcion: String = "",
    val saborId: Int? = null,
    val precioTexto: String = "",
    val imagenUrlActual: String? = null,
    val imagenUriLocal: String? = null,

    val errores: ErroresPublicacion = ErroresPublicacion(),
    val guardando: Boolean = false,
    val subiendoImagen: Boolean = false,
    val errorGeneral: String? = null,
    val guardadoExitoso: Boolean = false
)

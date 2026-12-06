package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion

data class PublicacionDetalleUiState(
    val cargando: Boolean = true,
    val publicacion: Publicacion? = null,
    val error: String? = null,
    val procesando: Boolean = false,
    val errorAccion: String? = null,
    val mensaje: String? = null,
    val publicacionModificada: Boolean = false
)

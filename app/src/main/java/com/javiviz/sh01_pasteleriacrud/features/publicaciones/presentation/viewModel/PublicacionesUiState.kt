package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.DireccionOrden
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.OrdenPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion

enum class OpcionOrdenPublicaciones(
    val etiqueta: String,
    val orden: OrdenPublicaciones,
    val direccion: DireccionOrden
) {
    MAS_RECIENTES("Más recientes", OrdenPublicaciones.FECHA, DireccionOrden.DESC),
    MAS_ANTIGUAS("Más antiguas", OrdenPublicaciones.FECHA, DireccionOrden.ASC),
    MENOR_PRECIO("Menor precio", OrdenPublicaciones.PRECIO, DireccionOrden.ASC),
    MAYOR_PRECIO("Mayor precio", OrdenPublicaciones.PRECIO, DireccionOrden.DESC)
}

data class PublicacionesUiState(
    val cargando: Boolean = true,
    val cargandoMas: Boolean = false,
    val publicaciones: List<Publicacion> = emptyList(),
    val pastelerias: List<Pasteleria> = emptyList(),
    val sabores: List<PastelCatalogo> = emptyList(),
    val pasteleriaFiltroId: Int? = null,
    val saborFiltroId: Int? = null,
    val ordenSeleccionado: OpcionOrdenPublicaciones = OpcionOrdenPublicaciones.MAS_RECIENTES,
    val paginaActual: Int = 1,
    val hayMas: Boolean = false,
    val totalRegistros: Int = 0,
    val procesandoVisibilidadIds: Set<Int> = emptySet(),
    val error: String? = null,
    val mensaje: String? = null
)

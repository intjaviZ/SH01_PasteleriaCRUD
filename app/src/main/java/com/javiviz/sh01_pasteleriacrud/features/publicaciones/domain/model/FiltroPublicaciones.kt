package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model

enum class OrdenPublicaciones(val valorApi: String) {
    FECHA("fecha"),
    PRECIO("precio")
}

enum class DireccionOrden(val valorApi: String) {
    DESC("desc"),
    ASC("asc")
}

data class FiltroPublicaciones(
    val pasteleriaId: Int? = null,
    val saborId: Int? = null,
    val orden: OrdenPublicaciones = OrdenPublicaciones.FECHA,
    val direccion: DireccionOrden = DireccionOrden.DESC,
    val incluirInactivas: Boolean = false,
    val page: Int = 1,
    val limit: Int = 12
)

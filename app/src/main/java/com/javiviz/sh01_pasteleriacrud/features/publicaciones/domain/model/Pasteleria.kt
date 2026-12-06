package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model

data class Pasteleria(
    val id: Int,
    val nombre: String,
    val descripcion: String? = null,
    val direccion: String? = null,
    val telefono: String? = null,
    val activa: Boolean = true
)

data class PaginaPastelerias(
    val data: List<Pasteleria>,
    val page: Int,
    val limit: Int,
    val totalRegistros: Int,
    val totalPaginas: Int
)

package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model

import java.math.BigDecimal
import java.time.Instant

data class Publicacion(
    val id: Int,
    val pasteleriaId: Int,
    val pasteleriaNombre: String,
    val titulo: String,
    val descripcion: String?,
    val imagenUrl: String,
    val saborId: Int,
    val saborNombre: String,
    val porciones: Int = 10,
    val precioBasePorcion: BigDecimal,
    val precioTotal: BigDecimal = precioBasePorcion.multiply(BigDecimal(porciones)),
    val activa: Boolean,
    val fechaPublicacion: Instant,
    val fechaActualizacion: Instant? = null
)

data class PaginaPublicaciones(
    val data: List<Publicacion>,
    val page: Int,
    val limit: Int,
    val totalRegistros: Int,
    val totalPaginas: Int
)

data class CambioVisibilidadPublicacion(
    val id: Int,
    val activa: Boolean,
    val fechaActualizacion: Instant? = null
)

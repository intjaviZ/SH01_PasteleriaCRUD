package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaginacionPublicacionesDto(
    val page: Int = 1,
    val limit: Int = 12,
    @SerialName("total_registros") val totalRegistros: Int = 0,
    @SerialName("total_paginas") val totalPaginas: Int = 1
)

@Serializable
data class PasteleriaDto(
    val id: Int,
    val nombre: String,
    val descripcion: String? = null,
    val direccion: String? = null,
    val telefono: String? = null,
    val activa: Boolean = true
)

@Serializable
data class PasteleriasPaginadasDto(
    val data: List<PasteleriaDto>,
    val paginacion: PaginacionPublicacionesDto? = null
)

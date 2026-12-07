package com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MensajeContactoDto(
    val id: Int,
    @SerialName("usuario_id") val usuarioId: Int,
    @SerialName("pasteleria_id") val pasteleriaId: Int? = null,
    val nombre: String,
    val email: String,
    val telefono: String? = null,
    val asunto: String,
    val mensaje: String,
    val estado: String,
    @SerialName("fecha_creacion") val fechaCreacion: String
)

@Serializable
data class PaginacionContactoDto(
    val page: Int = 1,
    val limit: Int = 20,
    @SerialName("total_registros") val totalRegistros: Int = 0,
    @SerialName("total_paginas") val totalPaginas: Int = 1
)

@Serializable
data class MensajesContactoPaginadosDto(
    val data: List<MensajeContactoDto>,
    val paginacion: PaginacionContactoDto? = null
)

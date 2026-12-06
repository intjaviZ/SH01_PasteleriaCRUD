package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PublicacionDto(
    val id: Int,
    @SerialName("pasteleria_id") val pasteleriaId: Int,
    @SerialName("pasteleria_nombre") val pasteleriaNombre: String,
    val titulo: String,
    val descripcion: String? = null,
    @SerialName("imagen_url") val imagenUrl: String,
    @SerialName("sabor_id") val saborId: Int,
    @SerialName("sabor_nombre") val saborNombre: String,
    val porciones: Int = 10,
    @SerialName("precio_base_porcion") val precioBasePorcion: Double,
    @SerialName("precio_total") val precioTotal: Double? = null,
    val activa: Boolean = true,
    @SerialName("fecha_publicacion") val fechaPublicacion: String,
    @SerialName("fecha_actualizacion") val fechaActualizacion: String? = null
)

@Serializable
data class PublicacionesPaginadasDto(
    val data: List<PublicacionDto>,
    val paginacion: PaginacionPublicacionesDto? = null
)

/** Funciona tanto si `/publicar` o `/despublicar` devuelven solo campos de cambio o el recurso completo. */
@Serializable
data class CambioVisibilidadPublicacionDto(
    val id: Int,
    val activa: Boolean,
    @SerialName("fecha_actualizacion") val fechaActualizacion: String? = null
)

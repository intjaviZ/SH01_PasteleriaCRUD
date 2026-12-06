package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CrearPublicacionRequestDto(
    val titulo: String,
    val descripcion: String? = null,
    @SerialName("sabor_id") val saborId: Int,
    val porciones: Int,
    @SerialName("precio_base_porcion") val precioBasePorcion: Double,
    @SerialName("imagen_id") val imagenId: Int
)

/** Los campos nulos se omiten en JSON (`explicitNulls = false`) para respetar `PATCH` parcial. */
@Serializable
data class EditarPublicacionRequestDto(
    val titulo: String? = null,
    val descripcion: String? = null,
    @SerialName("sabor_id") val saborId: Int? = null,
    val porciones: Int? = null,
    @SerialName("precio_base_porcion") val precioBasePorcion: Double? = null,
    @SerialName("imagen_id") val imagenId: Int? = null
)

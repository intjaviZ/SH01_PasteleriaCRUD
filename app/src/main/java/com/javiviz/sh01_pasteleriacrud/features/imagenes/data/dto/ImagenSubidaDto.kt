package com.javiviz.sh01_pasteleriacrud.features.imagenes.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ImagenSubidaDto(
    val id: Int,
    val proposito: String,
    val url: String,
    @SerialName("tipo_mime") val tipoMime: String,
    @SerialName("tamano_bytes") val tamanoBytes: Long,
    @SerialName("fecha_subida") val fechaSubida: String
)

package com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactoRequestDto(
    val nombre: String,
    val email: String,
    val telefono: String? = null,
    val asunto: String,
    val mensaje: String,
    @SerialName("pasteleria_id") val pasteleriaId: Int? = null
)

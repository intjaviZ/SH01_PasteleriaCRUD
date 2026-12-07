package com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactoInfoDto(
    @SerialName("nombre_negocio") val nombreNegocio: String,
    val email: String,
    val telefono: String,
    val whatsapp: String,
    @SerialName("horario_atencion") val horarioAtencion: String? = null
)

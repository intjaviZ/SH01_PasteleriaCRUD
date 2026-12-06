package com.javiviz.sh01_pasteleriacrud.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val telefono: String? = null,
    val email: String,
    val rol: String,
    @SerialName("pasteleria_id") val pasteleriaId: Int? = null,
    @SerialName("pasteleria_nombre") val pasteleriaNombre: String? = null
)

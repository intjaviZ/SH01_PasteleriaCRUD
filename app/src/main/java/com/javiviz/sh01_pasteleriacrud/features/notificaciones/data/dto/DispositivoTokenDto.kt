package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegistrarTokenRequestDto(
    val token: String,
    val plataforma: String = "ANDROID"
)

@Serializable
data class EliminarTokenRequestDto(
    val token: String
)

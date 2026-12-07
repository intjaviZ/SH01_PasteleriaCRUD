package com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model

data class NuevoMensajeContacto(
    val nombre: String,
    val email: String,
    val telefono: String? = null,
    val asunto: String,
    val mensaje: String,
    val pasteleriaId: Int? = null
)

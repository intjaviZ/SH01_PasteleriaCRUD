package com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model

import java.time.Instant

data class MensajeContacto(
    val id: Int,
    val usuarioId: Int,
    val pasteleriaId: Int?,
    val nombre: String,
    val email: String,
    val telefono: String?,
    val asunto: String,
    val mensaje: String,
    val estado: EstadoMensajeContacto,
    val fechaCreacion: Instant
)

package com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model

data class ContactoInfo(
    val nombreNegocio: String,
    val email: String,
    val telefono: String,
    val whatsapp: String,
    val horarioAtencion: String?
)

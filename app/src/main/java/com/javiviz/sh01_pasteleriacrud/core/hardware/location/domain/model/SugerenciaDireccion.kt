package com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model

/** Sugerencia de dirección legible para autocompletado, manteniendo coordenadas internamente. */
data class SugerenciaDireccion(
    val titulo: String,
    val subtitulo: String,
    val direccionCompleta: String,
    val latitud: Double,
    val longitud: Double
)

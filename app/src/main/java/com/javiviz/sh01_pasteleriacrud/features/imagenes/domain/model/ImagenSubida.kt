package com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model

import java.time.Instant

data class ImagenSubida(
    val id: Int,
    val proposito: PropositoImagen,
    val url: String,
    val tipoMime: String,
    val tamanoBytes: Long,
    val fechaSubida: Instant
)

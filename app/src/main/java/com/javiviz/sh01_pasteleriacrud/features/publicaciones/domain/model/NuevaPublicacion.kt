package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model

import java.math.BigDecimal

data class NuevaPublicacion(
    val titulo: String,
    val descripcion: String?,
    val saborId: Int,
    val porciones: Int,
    val precioBasePorcion: BigDecimal,
    val imagenId: Int
)

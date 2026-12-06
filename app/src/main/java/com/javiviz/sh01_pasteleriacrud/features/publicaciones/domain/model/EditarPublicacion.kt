package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model

import java.math.BigDecimal

/** Campos opcionales para `PATCH /api/v1/publicaciones/{id}`; los nulos no se envían. */
data class EditarPublicacion(
    val titulo: String? = null,
    val descripcion: String? = null,
    val saborId: Int? = null,
    val porciones: Int? = null,
    val precioBasePorcion: BigDecimal? = null,
    val imagenId: Int? = null
)

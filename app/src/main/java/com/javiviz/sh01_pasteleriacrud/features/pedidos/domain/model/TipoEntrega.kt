package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model

enum class TipoEntrega {
    RECOGER_EN_LOCAL,
    DOMICILIO
}

data class DireccionEntrega(
    val direccion: String,
    val referencias: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null
) {
    fun tieneCoordenadas(): Boolean = latitud != null && longitud != null
}

data class PasteleriaResumen(
    val id: Int,
    val nombre: String
)

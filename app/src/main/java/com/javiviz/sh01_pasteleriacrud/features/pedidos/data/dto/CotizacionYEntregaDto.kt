package com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DireccionEntregaDto(
    val direccion: String,
    val referencias: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null
)

@Serializable
data class PasteleriaResumenDto(
    val id: Int,
    val nombre: String
)

@Serializable
data class CotizarRequestDto(
    @SerialName("precio_final") val precioFinal: Double,
    @SerialName("notas_cotizacion") val notasCotizacion: String? = null
)

@Serializable
data class AceptarCotizacionRequestDto(
    @SerialName("total_aceptado") val totalAceptado: Double
)

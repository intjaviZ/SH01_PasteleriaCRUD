package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConfiguracionImagenesDto(
    @SerialName("formatos_permitidos") val formatosPermitidos: List<String> = DEFAULT_FORMATOS_PERMITIDOS,
    @SerialName("tamano_maximo_bytes") val tamanoMaximoBytes: Long = DEFAULT_TAMANO_MAXIMO_BYTES
) {
    companion object {
        val DEFAULT_FORMATOS_PERMITIDOS = listOf("image/jpeg", "image/png", "image/webp")
        const val DEFAULT_TAMANO_MAXIMO_BYTES = 5_242_880L
    }
}

@Serializable
data class ConfiguracionTamanosDto(
    @SerialName("porciones_minimas") val porcionesMinimas: Int,
    @SerialName("porciones_maximas") val porcionesMaximas: Int,
    val multiplo: Int,
    @SerialName("opciones_porciones") val opcionesPorciones: List<Int>,
    @SerialName("umbral_distribucion") val umbralDistribucion: Int,
    @SerialName("dedicatoria_max_caracteres") val dedicatoriaMaxCaracteres: Int,
    @SerialName("margen_minimo_entrega_horas") val margenMinimoEntregaHoras: Int,
    @SerialName("metodos_pago") val metodosPago: List<String> = listOf("EFECTIVO_FISICO"),
    @SerialName("tipos_entrega") val tiposEntrega: List<String> = listOf("RECOGER_EN_LOCAL", "DOMICILIO"),
    val imagenes: ConfiguracionImagenesDto = ConfiguracionImagenesDto()
)

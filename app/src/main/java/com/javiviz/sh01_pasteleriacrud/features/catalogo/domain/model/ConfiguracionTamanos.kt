package com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model

/** Límites de carga de imágenes provistos dinámicamente por la API. */
data class ConfiguracionImagenes(
    val formatosPermitidos: List<String> = FORMATOS_POR_DEFECTO,
    val tamanoMaximoBytes: Long = TAMANO_MAXIMO_POR_DEFECTO
) {
    companion object {
        val FORMATOS_POR_DEFECTO = listOf("image/jpeg", "image/png", "image/webp")
        const val TAMANO_MAXIMO_POR_DEFECTO = 5_242_880L
    }
}

/** Límites que usarán las validaciones del pedido (porciones, dedicatoria, entrega e imágenes). */
data class ConfiguracionTamanos(
    val porcionesMinimas: Int,
    val porcionesMaximas: Int,
    val multiplo: Int,
    val opcionesPorciones: List<Int>,
    val umbralDistribucion: Int,
    val dedicatoriaMaxCaracteres: Int,
    val margenMinimoEntregaHoras: Int,
    val metodosPago: List<String> = listOf("EFECTIVO_FISICO"),
    val tiposEntrega: List<String> = listOf("RECOGER_EN_LOCAL", "DOMICILIO"),
    val imagenes: ConfiguracionImagenes = ConfiguracionImagenes()
)

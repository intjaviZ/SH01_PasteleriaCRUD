package com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model

/**
 * Instantánea completa del catálogo junto con su origen (`desdeCache`)
 * para que la UI pueda informar al usuario cuando está viendo datos guardados sin conexión.
 */
data class CatalogoCompleto(
    val pasteles: List<PastelCatalogo>,
    val rellenos: List<Relleno>,
    val config: ConfiguracionTamanos?,
    val desdeCache: Boolean
)

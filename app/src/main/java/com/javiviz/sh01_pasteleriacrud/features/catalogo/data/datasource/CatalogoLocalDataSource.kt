package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno

interface CatalogoLocalDataSource {
    suspend fun obtenerPasteles(): List<PastelCatalogo>
    suspend fun guardarPasteles(pasteles: List<PastelCatalogo>)
    suspend fun obtenerRellenos(): List<Relleno>
    suspend fun guardarRellenos(rellenos: List<Relleno>)
    suspend fun obtenerConfiguracionTamanos(): ConfiguracionTamanos?
    suspend fun guardarConfiguracionTamanos(config: ConfiguracionTamanos)
}

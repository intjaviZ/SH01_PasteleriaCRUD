package com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno

interface CatalogoRepository {
    suspend fun obtenerPasteles(): Result<List<PastelCatalogo>>
    suspend fun obtenerRellenos(): Result<List<Relleno>>
    suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanos>
    suspend fun obtenerCatalogoCompleto(): Result<CatalogoCompleto>
}

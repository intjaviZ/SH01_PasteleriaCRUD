package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource

import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.dao.CatalogoDao
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.mapper.toDomain
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.mapper.toEntity
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import javax.inject.Inject

class CatalogoLocalDataSourceImpl @Inject constructor(
    private val catalogoDao: CatalogoDao
) : CatalogoLocalDataSource {

    override suspend fun obtenerPasteles(): List<PastelCatalogo> =
        catalogoDao.obtenerPasteles().map { it.toDomain() }

    override suspend fun guardarPasteles(pasteles: List<PastelCatalogo>) {
        catalogoDao.reemplazarPasteles(pasteles.map { it.toEntity() })
    }

    override suspend fun obtenerRellenos(): List<Relleno> =
        catalogoDao.obtenerRellenos().map { it.toDomain() }

    override suspend fun guardarRellenos(rellenos: List<Relleno>) {
        catalogoDao.reemplazarRellenos(rellenos.map { it.toEntity() })
    }

    override suspend fun obtenerConfiguracionTamanos(): ConfiguracionTamanos? =
        catalogoDao.obtenerConfiguracionTamanos()?.toDomain()

    override suspend fun guardarConfiguracionTamanos(config: ConfiguracionTamanos) {
        catalogoDao.guardarConfiguracionTamanos(config.toEntity())
    }
}

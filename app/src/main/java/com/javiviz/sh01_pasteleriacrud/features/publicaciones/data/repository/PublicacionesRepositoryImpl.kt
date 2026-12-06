package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.repository

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.datasource.PublicacionesRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.mapper.toCambioVisibilidad
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.mapper.toPaginaPastelerias
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.mapper.toPaginaPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.mapper.toPasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.mapper.toPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.mapper.toRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.CambioVisibilidadPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.NuevaPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPastelerias
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import javax.inject.Inject

class PublicacionesRepositoryImpl @Inject constructor(
    private val remoteDataSource: PublicacionesRemoteDataSource
) : PublicacionesRepository {

    override suspend fun listarPastelerias(
        q: String?,
        page: Int,
        limit: Int
    ): Result<PaginaPastelerias> =
        remoteDataSource.listarPastelerias(q = q, page = page, limit = limit)
            .mapCatching { it.toPaginaPastelerias() }

    override suspend fun obtenerPasteleria(id: Int): Result<Pasteleria> =
        remoteDataSource.obtenerPasteleria(id)
            .mapCatching { it.toPasteleria() }

    override suspend fun listarPublicaciones(
        filtro: FiltroPublicaciones
    ): Result<PaginaPublicaciones> =
        remoteDataSource.listarPublicaciones(filtro)
            .mapCatching { it.toPaginaPublicaciones() }

    override suspend fun obtenerPublicacion(id: Int): Result<Publicacion> =
        remoteDataSource.obtenerPublicacion(id)
            .mapCatching { it.toPublicacion() }

    override suspend fun crearPublicacion(nueva: NuevaPublicacion): Result<Publicacion> =
        remoteDataSource.crearPublicacion(nueva.toRequestDto())
            .mapCatching { it.toPublicacion() }

    override suspend fun editarPublicacion(
        id: Int,
        edicion: EditarPublicacion
    ): Result<Publicacion> =
        remoteDataSource.editarPublicacion(id, edicion.toRequestDto())
            .mapCatching { it.toPublicacion() }

    override suspend fun publicar(id: Int): Result<CambioVisibilidadPublicacion> =
        remoteDataSource.publicar(id)
            .mapCatching { it.toCambioVisibilidad() }

    override suspend fun despublicar(id: Int): Result<CambioVisibilidadPublicacion> =
        remoteDataSource.despublicar(id)
            .mapCatching { it.toCambioVisibilidad() }
}

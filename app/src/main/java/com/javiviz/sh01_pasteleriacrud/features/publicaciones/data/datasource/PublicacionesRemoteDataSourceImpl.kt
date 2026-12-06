package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.datasource

import com.javiviz.sh01_pasteleriacrud.core.network.ApiCaller
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.CambioVisibilidadPublicacionDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.CrearPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.EditarPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PasteleriaDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PasteleriasPaginadasDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionesPaginadasDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones
import javax.inject.Inject

class PublicacionesRemoteDataSourceImpl @Inject constructor(
    private val api: PublicacionesApiService,
    private val apiCaller: ApiCaller
) : PublicacionesRemoteDataSource {

    override suspend fun listarPastelerias(
        q: String?,
        page: Int,
        limit: Int
    ): Result<PasteleriasPaginadasDto> = apiCaller.execute {
        api.listarPastelerias(
            q = q?.trim()?.takeIf { it.isNotEmpty() },
            page = page,
            limit = limit
        )
    }

    override suspend fun obtenerPasteleria(id: Int): Result<PasteleriaDto> =
        apiCaller.execute { api.obtenerPasteleria(id) }

    override suspend fun listarPublicaciones(
        filtro: FiltroPublicaciones
    ): Result<PublicacionesPaginadasDto> = apiCaller.execute {
        api.listarPublicaciones(
            pasteleriaId = filtro.pasteleriaId,
            saborId = filtro.saborId,
            orden = filtro.orden.valorApi,
            direccion = filtro.direccion.valorApi,
            incluirInactivas = if (filtro.incluirInactivas) true else null,
            page = filtro.page,
            limit = filtro.limit
        )
    }

    override suspend fun obtenerPublicacion(id: Int): Result<PublicacionDto> =
        apiCaller.execute { api.obtenerPublicacion(id) }

    override suspend fun crearPublicacion(
        request: CrearPublicacionRequestDto
    ): Result<PublicacionDto> = apiCaller.execute { api.crearPublicacion(request) }

    override suspend fun editarPublicacion(
        id: Int,
        request: EditarPublicacionRequestDto
    ): Result<PublicacionDto> = apiCaller.execute { api.editarPublicacion(id, request) }

    override suspend fun publicar(id: Int): Result<CambioVisibilidadPublicacionDto> =
        apiCaller.execute { api.publicar(id) }

    override suspend fun despublicar(id: Int): Result<CambioVisibilidadPublicacionDto> =
        apiCaller.execute { api.despublicar(id) }
}

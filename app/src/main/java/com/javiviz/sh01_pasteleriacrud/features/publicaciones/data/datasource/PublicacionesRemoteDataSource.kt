package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.datasource

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.CambioVisibilidadPublicacionDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.CrearPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.EditarPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PasteleriaDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PasteleriasPaginadasDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionesPaginadasDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones

interface PublicacionesRemoteDataSource {
    suspend fun listarPastelerias(q: String?, page: Int, limit: Int): Result<PasteleriasPaginadasDto>
    suspend fun obtenerPasteleria(id: Int): Result<PasteleriaDto>
    suspend fun listarPublicaciones(filtro: FiltroPublicaciones): Result<PublicacionesPaginadasDto>
    suspend fun obtenerPublicacion(id: Int): Result<PublicacionDto>
    suspend fun crearPublicacion(request: CrearPublicacionRequestDto): Result<PublicacionDto>
    suspend fun editarPublicacion(id: Int, request: EditarPublicacionRequestDto): Result<PublicacionDto>
    suspend fun publicar(id: Int): Result<CambioVisibilidadPublicacionDto>
    suspend fun despublicar(id: Int): Result<CambioVisibilidadPublicacionDto>
}

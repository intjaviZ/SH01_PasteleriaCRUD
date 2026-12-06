package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.CambioVisibilidadPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.NuevaPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPastelerias
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion

interface PublicacionesRepository {
    suspend fun listarPastelerias(
        q: String? = null,
        page: Int = 1,
        limit: Int = 50
    ): Result<PaginaPastelerias>

    suspend fun obtenerPasteleria(id: Int): Result<Pasteleria>

    suspend fun listarPublicaciones(filtro: FiltroPublicaciones): Result<PaginaPublicaciones>

    suspend fun obtenerPublicacion(id: Int): Result<Publicacion>

    suspend fun crearPublicacion(nueva: NuevaPublicacion): Result<Publicacion>

    suspend fun editarPublicacion(id: Int, edicion: EditarPublicacion): Result<Publicacion>

    suspend fun publicar(id: Int): Result<CambioVisibilidadPublicacion>

    suspend fun despublicar(id: Int): Result<CambioVisibilidadPublicacion>
}

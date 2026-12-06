package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.datasource

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.CambioVisibilidadPublicacionDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.CrearPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.EditarPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PasteleriaDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PasteleriasPaginadasDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionesPaginadasDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PublicacionesApiService {

    @GET("pastelerias")
    suspend fun listarPastelerias(
        @Query("q") q: String?,
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): PasteleriasPaginadasDto

    @GET("pastelerias/{id}")
    suspend fun obtenerPasteleria(@Path("id") id: Int): PasteleriaDto

    @GET("publicaciones")
    suspend fun listarPublicaciones(
        @Query("pasteleria_id") pasteleriaId: Int?,
        @Query("sabor_id") saborId: Int?,
        @Query("orden") orden: String,
        @Query("direccion") direccion: String,
        @Query("incluir_inactivas") incluirInactivas: Boolean?,
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): PublicacionesPaginadasDto

    @GET("publicaciones/{id}")
    suspend fun obtenerPublicacion(@Path("id") id: Int): PublicacionDto

    @POST("publicaciones")
    suspend fun crearPublicacion(@Body request: CrearPublicacionRequestDto): PublicacionDto

    @PATCH("publicaciones/{id}")
    suspend fun editarPublicacion(
        @Path("id") id: Int,
        @Body request: EditarPublicacionRequestDto
    ): PublicacionDto

    @POST("publicaciones/{id}/publicar")
    suspend fun publicar(@Path("id") id: Int): CambioVisibilidadPublicacionDto

    @POST("publicaciones/{id}/despublicar")
    suspend fun despublicar(@Path("id") id: Int): CambioVisibilidadPublicacionDto
}

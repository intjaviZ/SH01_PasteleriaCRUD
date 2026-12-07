package com.javiviz.sh01_pasteleriacrud.features.contacto.data.datasource

import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.ContactoInfoDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.ContactoRequestDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.MensajeContactoDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.MensajesContactoPaginadosDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ContactoApiService {

    @GET("contacto/info")
    suspend fun obtenerInfoContacto(): ContactoInfoDto

    @POST("contacto")
    suspend fun enviarMensaje(@Body request: ContactoRequestDto): MensajeContactoDto

    @GET("contacto")
    suspend fun listarMensajes(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): MensajesContactoPaginadosDto
}

package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource

import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.dto.EliminarTokenRequestDto
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.dto.RegistrarTokenRequestDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.HTTP
import retrofit2.http.POST

interface DispositivosApiService {

    @POST("dispositivos/token")
    suspend fun registrarToken(@Body request: RegistrarTokenRequestDto): Response<ResponseBody>

    /** Retrofit exige `@HTTP(hasBody = true)` para peticiones DELETE con cuerpo JSON. */
    @HTTP(method = "DELETE", path = "dispositivos/token", hasBody = true)
    suspend fun eliminarToken(@Body request: EliminarTokenRequestDto): Response<ResponseBody>
}

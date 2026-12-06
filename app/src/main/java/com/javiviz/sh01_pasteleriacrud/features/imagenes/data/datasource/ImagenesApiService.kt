package com.javiviz.sh01_pasteleriacrud.features.imagenes.data.datasource

import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.dto.ImagenSubidaDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ImagenesApiService {

    @Multipart
    @POST("imagenes")
    suspend fun subirImagen(
        @Part archivo: MultipartBody.Part,
        @Part("proposito") proposito: RequestBody
    ): ImagenSubidaDto
}

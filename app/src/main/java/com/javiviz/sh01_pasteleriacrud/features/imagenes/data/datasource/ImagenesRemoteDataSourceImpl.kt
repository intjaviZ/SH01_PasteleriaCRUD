package com.javiviz.sh01_pasteleriacrud.features.imagenes.data.datasource

import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.network.ApiCaller
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.dto.ImagenSubidaDto
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class ImagenesRemoteDataSourceImpl @Inject constructor(
    private val api: ImagenesApiService,
    private val apiCaller: ApiCaller
) : ImagenesRemoteDataSource {

    override suspend fun subirImagen(
        imagen: ImagenLocal,
        proposito: PropositoImagen
    ): Result<ImagenSubidaDto> = apiCaller.execute {
        val mediaType = imagen.tipoMime.toMediaTypeOrNull() ?: "application/octet-stream".toMediaType()
        val cuerpoArchivo = imagen.bytes.toRequestBody(mediaType)
        val parteArchivo = MultipartBody.Part.createFormData(
            name = "archivo",
            filename = imagen.nombreArchivo,
            body = cuerpoArchivo
        )
        val parteProposito = proposito.name.toRequestBody("text/plain".toMediaType())
        api.subirImagen(archivo = parteArchivo, proposito = parteProposito)
    }
}

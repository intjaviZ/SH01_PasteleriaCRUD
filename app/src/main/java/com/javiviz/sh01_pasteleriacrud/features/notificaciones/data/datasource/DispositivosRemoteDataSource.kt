package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource

import com.javiviz.sh01_pasteleriacrud.core.network.ApiCaller
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.dto.EliminarTokenRequestDto
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.dto.RegistrarTokenRequestDto
import retrofit2.HttpException
import javax.inject.Inject

interface DispositivosRemoteDataSource {
    suspend fun registrarToken(token: String): Result<Unit>
    suspend fun eliminarToken(token: String): Result<Unit>
}

class DispositivosRemoteDataSourceImpl @Inject constructor(
    private val api: DispositivosApiService,
    private val apiCaller: ApiCaller
) : DispositivosRemoteDataSource {

    override suspend fun registrarToken(token: String): Result<Unit> = apiCaller.execute {
        val respuesta = api.registrarToken(RegistrarTokenRequestDto(token = token))
        respuesta.body()?.close()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    override suspend fun eliminarToken(token: String): Result<Unit> = apiCaller.execute {
        val respuesta = api.eliminarToken(EliminarTokenRequestDto(token = token))
        respuesta.body()?.close()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}

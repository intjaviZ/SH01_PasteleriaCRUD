package com.javiviz.sh01_pasteleriacrud.features.contacto.data.datasource

import com.javiviz.sh01_pasteleriacrud.core.network.ApiCaller
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.ContactoInfoDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.ContactoRequestDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.MensajeContactoDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.MensajesContactoPaginadosDto
import javax.inject.Inject

class ContactoRemoteDataSourceImpl @Inject constructor(
    private val api: ContactoApiService,
    private val caller: ApiCaller
) : ContactoRemoteDataSource {

    override suspend fun obtenerInfoContacto(): Result<ContactoInfoDto> =
        caller.execute { api.obtenerInfoContacto() }

    override suspend fun enviarMensaje(request: ContactoRequestDto): Result<MensajeContactoDto> =
        caller.execute { api.enviarMensaje(request) }

    override suspend fun listarMensajes(
        page: Int,
        limit: Int
    ): Result<MensajesContactoPaginadosDto> =
        caller.execute { api.listarMensajes(page = page, limit = limit) }
}

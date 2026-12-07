package com.javiviz.sh01_pasteleriacrud.features.contacto.data.datasource

import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.ContactoInfoDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.ContactoRequestDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.MensajeContactoDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.MensajesContactoPaginadosDto

interface ContactoRemoteDataSource {

    suspend fun obtenerInfoContacto(): Result<ContactoInfoDto>

    suspend fun enviarMensaje(request: ContactoRequestDto): Result<MensajeContactoDto>

    suspend fun listarMensajes(page: Int, limit: Int): Result<MensajesContactoPaginadosDto>
}

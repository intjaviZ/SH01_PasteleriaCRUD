package com.javiviz.sh01_pasteleriacrud.features.contacto.data.repository

import com.javiviz.sh01_pasteleriacrud.features.contacto.data.datasource.ContactoRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.mapper.toDomain
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.mapper.toDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.ContactoInfo
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.MensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.NuevoMensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.repository.ContactoRepository
import javax.inject.Inject

class ContactoRepositoryImpl @Inject constructor(
    private val remote: ContactoRemoteDataSource
) : ContactoRepository {

    override suspend fun obtenerInfoContacto(): Result<ContactoInfo> =
        remote.obtenerInfoContacto().mapCatching { it.toDomain() }

    override suspend fun enviarMensaje(solicitud: NuevoMensajeContacto): Result<MensajeContacto> =
        remote.enviarMensaje(solicitud.toDto()).mapCatching { it.toDomain() }

    override suspend fun listarMensajes(page: Int, limit: Int): Result<List<MensajeContacto>> =
        remote.listarMensajes(page = page, limit = limit).mapCatching { respuesta ->
            respuesta.data.map { it.toDomain() }
        }
}

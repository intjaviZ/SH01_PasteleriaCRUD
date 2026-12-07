package com.javiviz.sh01_pasteleriacrud.features.contacto.domain.repository

import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.ContactoInfo
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.MensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.NuevoMensajeContacto

interface ContactoRepository {

    suspend fun obtenerInfoContacto(): Result<ContactoInfo>

    suspend fun enviarMensaje(solicitud: NuevoMensajeContacto): Result<MensajeContacto>

    suspend fun listarMensajes(page: Int = 1, limit: Int = 20): Result<List<MensajeContacto>>
}

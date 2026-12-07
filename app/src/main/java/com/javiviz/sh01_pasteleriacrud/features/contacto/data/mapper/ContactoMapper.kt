package com.javiviz.sh01_pasteleriacrud.features.contacto.data.mapper

import com.javiviz.sh01_pasteleriacrud.core.network.mapper.toEnumOrThrow
import com.javiviz.sh01_pasteleriacrud.core.network.mapper.toInstantOrThrow
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.ContactoInfoDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.ContactoRequestDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.data.dto.MensajeContactoDto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.ContactoInfo
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.EstadoMensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.MensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.NuevoMensajeContacto

fun ContactoInfoDto.toDomain(): ContactoInfo = ContactoInfo(
    nombreNegocio = nombreNegocio,
    email = email,
    telefono = telefono,
    whatsapp = whatsapp,
    horarioAtencion = horarioAtencion
)

fun NuevoMensajeContacto.toDto(): ContactoRequestDto = ContactoRequestDto(
    nombre = nombre,
    email = email,
    telefono = telefono,
    asunto = asunto,
    mensaje = mensaje,
    pasteleriaId = pasteleriaId
)

fun MensajeContactoDto.toDomain(): MensajeContacto = MensajeContacto(
    id = id,
    usuarioId = usuarioId,
    pasteleriaId = pasteleriaId,
    nombre = nombre,
    email = email,
    telefono = telefono,
    asunto = asunto,
    mensaje = mensaje,
    estado = estado.toEnumOrThrow<EstadoMensajeContacto>("estado"),
    fechaCreacion = fechaCreacion.toInstantOrThrow()
)

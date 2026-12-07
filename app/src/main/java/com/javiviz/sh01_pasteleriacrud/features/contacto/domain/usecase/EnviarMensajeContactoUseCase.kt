package com.javiviz.sh01_pasteleriacrud.features.contacto.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.MensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.NuevoMensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.repository.ContactoRepository
import javax.inject.Inject

class EnviarMensajeContactoUseCase @Inject constructor(
    private val repository: ContactoRepository
) {
    suspend operator fun invoke(solicitud: NuevoMensajeContacto): Result<MensajeContacto> =
        repository.enviarMensaje(
            solicitud.copy(
                nombre = solicitud.nombre.trim(),
                email = solicitud.email.trim(),
                telefono = solicitud.telefono?.trim()?.takeIf { it.isNotEmpty() },
                asunto = solicitud.asunto.trim(),
                mensaje = solicitud.mensaje.trim()
            )
        )
}

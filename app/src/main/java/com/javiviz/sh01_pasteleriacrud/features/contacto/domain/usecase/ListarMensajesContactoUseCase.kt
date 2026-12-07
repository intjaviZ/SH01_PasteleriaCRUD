package com.javiviz.sh01_pasteleriacrud.features.contacto.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.MensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.repository.ContactoRepository
import javax.inject.Inject

class ListarMensajesContactoUseCase @Inject constructor(
    private val repository: ContactoRepository
) {
    suspend operator fun invoke(page: Int = 1, limit: Int = 20): Result<List<MensajeContacto>> =
        repository.listarMensajes(page = page, limit = limit)
}

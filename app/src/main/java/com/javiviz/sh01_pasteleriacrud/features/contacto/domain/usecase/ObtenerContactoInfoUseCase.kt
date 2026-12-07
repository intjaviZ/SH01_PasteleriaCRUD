package com.javiviz.sh01_pasteleriacrud.features.contacto.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.ContactoInfo
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.repository.ContactoRepository
import javax.inject.Inject

class ObtenerContactoInfoUseCase @Inject constructor(
    private val repository: ContactoRepository
) {
    suspend operator fun invoke(): Result<ContactoInfo> = repository.obtenerInfoContacto()
}

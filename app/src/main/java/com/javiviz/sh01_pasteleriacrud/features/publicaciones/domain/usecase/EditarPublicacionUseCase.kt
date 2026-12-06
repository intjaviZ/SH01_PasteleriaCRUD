package com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.repository.PublicacionesRepository
import javax.inject.Inject

class EditarPublicacionUseCase @Inject constructor(
    private val repository: PublicacionesRepository
) {
    suspend operator fun invoke(id: Int, edicion: EditarPublicacion): Result<Publicacion> =
        repository.editarPublicacion(id, edicion)
}

package com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.repository.DispositivosRepository
import javax.inject.Inject

class EliminarTokenDispositivoUseCase @Inject constructor(
    private val repository: DispositivosRepository
) {
    suspend operator fun invoke(token: String? = null): Result<Unit> =
        repository.eliminarToken(token)
}

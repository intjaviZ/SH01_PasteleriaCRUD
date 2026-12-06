package com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.login.domain.repository.LoginRepository
import javax.inject.Inject

class CerrarSesionUseCase @Inject constructor(
    private val repository: LoginRepository
) {
    suspend operator fun invoke() = repository.cerrarSesion()
}

package com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.model.Sesion
import com.javiviz.sh01_pasteleriacrud.features.login.domain.repository.LoginRepository
import javax.inject.Inject

class IniciarSesionUseCase @Inject constructor(
    private val repository: LoginRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Sesion> =
        repository.login(email, password)
}

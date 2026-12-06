package com.javiviz.sh01_pasteleriacrud.features.signup.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.model.Usuario
import com.javiviz.sh01_pasteleriacrud.features.signup.domain.repository.SignupRepository
import javax.inject.Inject

class RegistrarUsuarioUseCase @Inject constructor(
    private val repository: SignupRepository
) {
    suspend operator fun invoke(
        nombre: String,
        telefono: String,
        email: String,
        password: String
    ): Result<Usuario> = repository.registrar(nombre, telefono, email, password)
}

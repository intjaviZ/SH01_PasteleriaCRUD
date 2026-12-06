package com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase

import com.javiviz.sh01_pasteleriacrud.core.model.Sesion
import com.javiviz.sh01_pasteleriacrud.features.login.domain.repository.LoginRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarSesionUseCase @Inject constructor(
    private val repository: LoginRepository
) {
    operator fun invoke(): Flow<Sesion?> = repository.observarSesion()
}

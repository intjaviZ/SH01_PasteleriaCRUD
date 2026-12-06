package com.javiviz.sh01_pasteleriacrud.core.storage

import com.javiviz.sh01_pasteleriacrud.core.model.Sesion
import kotlinx.coroutines.flow.Flow

/** Contrato mínimo que necesita el interceptor para leer el JWT (Interface Segregation). */
interface TokenProvider {
    suspend fun obtenerToken(): String?
}

/** Contrato mínimo que necesita el interceptor para invalidar una sesión ante HTTP 401. */
interface SessionInvalidator {
    suspend fun limpiar()
}

/** Abstracción de la persistencia de sesión; DataStore es solo un detalle de implementación. */
interface SessionStorage : TokenProvider, SessionInvalidator {
    fun observarSesion(): Flow<Sesion?>
    suspend fun obtenerSesion(): Sesion?
    suspend fun guardar(sesion: Sesion)
}

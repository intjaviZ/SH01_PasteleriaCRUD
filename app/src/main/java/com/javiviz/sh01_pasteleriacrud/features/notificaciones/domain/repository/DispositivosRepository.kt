package com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.repository

interface DispositivosRepository {
    suspend fun obtenerTokenActual(): Result<String>
    suspend fun registrarToken(token: String? = null): Result<Unit>
    suspend fun eliminarToken(token: String? = null): Result<Unit>
}

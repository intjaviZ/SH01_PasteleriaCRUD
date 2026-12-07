package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.repository

import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.DispositivosRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.FcmTokenDataSource
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.repository.DispositivosRepository
import javax.inject.Inject

class DispositivosRepositoryImpl @Inject constructor(
    private val fcmTokenDataSource: FcmTokenDataSource,
    private val remoteDataSource: DispositivosRemoteDataSource
) : DispositivosRepository {

    override suspend fun obtenerTokenActual(): Result<String> =
        fcmTokenDataSource.obtenerTokenActual()

    override suspend fun registrarToken(token: String?): Result<Unit> {
        val tokenFinal = resolverToken(token).getOrElse { return Result.failure(it) }
        return remoteDataSource.registrarToken(tokenFinal)
    }

    override suspend fun eliminarToken(token: String?): Result<Unit> {
        val tokenFinal = resolverToken(token).getOrElse { return Result.failure(it) }
        return remoteDataSource.eliminarToken(tokenFinal)
    }

    private suspend fun resolverToken(tokenExplicito: String?): Result<String> {
        val limpio = tokenExplicito?.trim()?.takeIf { it.isNotEmpty() }
        if (limpio != null) return Result.success(limpio)
        return fcmTokenDataSource.obtenerTokenActual().mapCatching { obtenido ->
            obtenido.trim().takeIf { it.isNotEmpty() }
                ?: throw DomainError.Desconocido("Token FCM vacío.")
        }
    }
}

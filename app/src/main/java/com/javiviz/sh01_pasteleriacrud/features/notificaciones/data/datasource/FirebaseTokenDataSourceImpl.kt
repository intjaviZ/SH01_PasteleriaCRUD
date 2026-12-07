package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource

import com.google.firebase.messaging.FirebaseMessaging
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class FirebaseTokenDataSourceImpl @Inject constructor() : FcmTokenDataSource {

    @Suppress("DEPRECATION")
    override suspend fun obtenerTokenActual(): Result<String> =
        suspendCancellableCoroutine { continuation ->
            runCatching {
                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { token ->
                        if (continuation.isActive) {
                            if (!token.isNullOrBlank()) {
                                continuation.resume(Result.success(token))
                            } else {
                                continuation.resume(
                                    Result.failure(DomainError.Desconocido("No se pudo obtener el token FCM."))
                                )
                            }
                        }
                    }
                    .addOnFailureListener { error ->
                        if (continuation.isActive) {
                            continuation.resume(
                                Result.failure(
                                    DomainError.Desconocido(error.message ?: "No se pudo obtener el token FCM.")
                                )
                            )
                        }
                    }
            }.onFailure { error ->
                if (continuation.isActive) {
                    continuation.resume(
                        Result.failure(
                            DomainError.Desconocido(error.message ?: "Firebase Messaging no está disponible.")
                        )
                    )
                }
            }
        }
}

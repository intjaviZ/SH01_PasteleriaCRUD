package com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.UbicacionActual
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.tienePermisoUbicacion
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Implementación sobre `FusedLocationProviderClient`.
 * Libera el `CancellationTokenSource` y el `LocationCallback` automáticamente si la corrutina
 * se cancela (por ejemplo, al salir de la pantalla) o al recibir la primera ubicación.
 */
class FusedLocationDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) : LocationDataSource {

    override fun tienePermisoUbicacion(): Boolean = context.tienePermisoUbicacion()

    @SuppressLint("MissingPermission")
    override suspend fun obtenerUbicacionActual(): Result<UbicacionActual> {
        if (!tienePermisoUbicacion()) {
            return Result.failure(DomainError.PermisoUbicacionDenegado)
        }

        return try {
            val ubicacion = withTimeoutOrNull(TIMEOUT_MS) {
                obtenerUbicacionRapida() ?: solicitarActualizacionUnica()
            }
            if (ubicacion != null) {
                Result.success(
                    UbicacionActual(
                        latitud = ubicacion.latitude,
                        longitud = ubicacion.longitude
                    )
                )
            } else {
                Result.failure(DomainError.UbicacionNoDisponible)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            Result.failure(DomainError.PermisoUbicacionDenegado)
        } catch (_: Exception) {
            Result.failure(DomainError.UbicacionNoDisponible)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun obtenerUbicacionRapida(): Location? =
        suspendCancellableCoroutine { continuation ->
            val cts = CancellationTokenSource()
            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setMaxUpdateAgeMillis(MAX_AGE_MS)
                .setDurationMillis(CURRENT_LOCATION_DURATION_MS)
                .build()

            continuation.invokeOnCancellation { cts.cancel() }

            fusedLocationClient.getCurrentLocation(request, cts.token)
                .addOnSuccessListener { location ->
                    if (continuation.isActive) continuation.resume(location)
                }
                .addOnFailureListener {
                    if (continuation.isActive) continuation.resume(null)
                }
                .addOnCanceledListener {
                    if (continuation.isActive) continuation.resume(null)
                }
        }

    @SuppressLint("MissingPermission")
    private suspend fun solicitarActualizacionUnica(): Location? =
        suspendCancellableCoroutine { continuation ->
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, INTERVALO_ACTUALIZACION_MS)
                .setMinUpdateIntervalMillis(INTERVALO_ACTUALIZACION_MS)
                .setMaxUpdates(1)
                .build()

            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    fusedLocationClient.removeLocationUpdates(this)
                    if (continuation.isActive) {
                        continuation.resume(result.lastLocation)
                    }
                }
            }

            continuation.invokeOnCancellation {
                fusedLocationClient.removeLocationUpdates(callback)
            }

            fusedLocationClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
                .addOnFailureListener {
                    fusedLocationClient.removeLocationUpdates(callback)
                    if (continuation.isActive) continuation.resume(null)
                }
        }

    private companion object {
        const val TIMEOUT_MS = 15_000L
        const val CURRENT_LOCATION_DURATION_MS = 10_000L
        const val MAX_AGE_MS = 30_000L
        const val INTERVALO_ACTUALIZACION_MS = 2_000L
    }
}

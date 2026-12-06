package com.javiviz.sh01_pasteleriacrud.core.model

/**
 * Errores que entiende la capa de presentación, sin depender de HTTP ni de Retrofit.
 * Se devuelven dentro de Result.failure(...).
 */
sealed class DomainError(override val message: String) : Exception(message) {
    data object SinConexion : DomainError("No hay conexión con el servidor.")
    data object CredencialesInvalidas : DomainError("Email o contraseña incorrectos.")
    data object NoAutenticado : DomainError("Tu sesión no es válida o expiró. Inicia sesión de nuevo.")
    data object SinPermiso : DomainError("No tienes permiso para realizar esta acción.")
    data object NoEncontrado : DomainError("No se encontró el recurso solicitado.")
    data object EmailDuplicado : DomainError("Ya existe una cuenta con ese email.")
    data object PasswordDebil : DomainError("La contraseña debe tener al menos 8 caracteres.")
    data object ImagenDemasiadoGrande : DomainError("La imagen supera el tamaño máximo permitido (5 MB).")
    data object FormatoImagenNoSoportado : DomainError("Formato de imagen no soportado. Usa JPG, PNG o WEBP.")
    data object PermisoUbicacionDenegado : DomainError("No se otorgó permiso de ubicación.")
    data object UbicacionNoDisponible : DomainError("No se pudo obtener tu ubicación actual. Verifica que el GPS esté activo.")

    /** 409: el pedido no puede pasar a ese estado desde el actual. */
    data class TransicionInvalida(val detalle: String) : DomainError(detalle)

    /** 409: la repostera actualizó el precio cotizado mientras el cliente revisaba el pedido. */
    data class CotizacionCambiada(val detalle: String) : DomainError(detalle)

    /** 400 / 422 que no tienen un tipo propio todavía. */
    data class SolicitudInvalida(
        val codigo: String?,
        val detalle: String,
        val campos: List<String>
    ) : DomainError(detalle)

    data class Desconocido(val detalle: String) : DomainError(detalle)
}

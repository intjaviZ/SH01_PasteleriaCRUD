package com.javiviz.sh01_pasteleriacrud.core.network

/**
 * Resuelve rutas relativas de imágenes devueltas por la API (ej. `/api/v1/imagenes/90`)
 * hacia una URL absoluta sin duplicar `/api/v1`.
 */
object UrlImagenesHelper {

    fun resolverUrl(
        ruta: String?,
        origenServidor: String = NetworkConfig.SERVER_ORIGIN,
        baseUrl: String = NetworkConfig.BASE_URL
    ): String? {
        val limpia = ruta?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (limpia.startsWith("http://", ignoreCase = true) ||
            limpia.startsWith("https://", ignoreCase = true)
        ) {
            return limpia
        }

        val origenSinBarra = origenServidor.trimEnd('/')
        val baseConBarra = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        return when {
            limpia.startsWith("/") -> "$origenSinBarra$limpia"
            limpia.startsWith("api/v1/") -> "$origenSinBarra/$limpia"
            else -> "$baseConBarra$limpia"
        }
    }

    fun urlPorId(
        imagenId: Int,
        origenServidor: String = NetworkConfig.SERVER_ORIGIN
    ): String = "${origenServidor.trimEnd('/')}/api/v1/imagenes/$imagenId"
}

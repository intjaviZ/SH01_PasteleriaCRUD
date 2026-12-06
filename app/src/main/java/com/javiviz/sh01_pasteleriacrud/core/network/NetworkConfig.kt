package com.javiviz.sh01_pasteleriacrud.core.network

/** Única fuente de verdad de la URL del servidor para Retrofit y resolución de imágenes. */
object NetworkConfig {
    const val SERVER_ORIGIN = "https://100-62-219-231.sslip.io"
    const val BASE_URL = "$SERVER_ORIGIN/api/v1/"
}

package com.javiviz.sh01_pasteleriacrud.core.network

import com.javiviz.sh01_pasteleriacrud.core.storage.SessionInvalidator
import com.javiviz.sh01_pasteleriacrud.core.storage.TokenProvider
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Adjunta el JWT en peticiones fuera de `/auth/` y limpia la sesión automáticamente
 * si el servidor responde HTTP 401 (token vencido o revocado).
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenProvider: TokenProvider,
    private val sessionInvalidator: SessionInvalidator
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        if (request.url.encodedPath.contains("/auth/")) {
            return chain.proceed(request)
        }

        val token = runBlocking { tokenProvider.obtenerToken() }
        val requestFinal = if (token != null) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }

        val response = chain.proceed(requestFinal)

        if (response.code == 401 && token != null) {
            runBlocking {
                runCatching {
                    // Evita limpiar una sesión nueva si la respuesta 401 pertenecía a un token previo.
                    if (tokenProvider.obtenerToken() == token) {
                        sessionInvalidator.limpiar()
                    }
                }
            }
        }

        return response
    }
}

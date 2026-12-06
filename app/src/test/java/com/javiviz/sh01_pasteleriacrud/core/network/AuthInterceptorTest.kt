package com.javiviz.sh01_pasteleriacrud.core.network

import com.javiviz.sh01_pasteleriacrud.core.storage.SessionInvalidator
import com.javiviz.sh01_pasteleriacrud.core.storage.TokenProvider
import okhttp3.Call
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.TimeUnit

class AuthInterceptorTest {

    @Test
    fun rutaProtegida_con401_limpiaSesion() {
        val fakeStorage = FakeAuthStorage(tokenInicial = "jwt-expirado")
        val interceptor = AuthInterceptor(fakeStorage, fakeStorage)
        val chain = FakeChain(
            url = "https://ejemplo.test/api/v1/pedidos",
            responseCode = 401
        )

        val response = interceptor.intercept(chain)

        assertEquals(401, response.code)
        assertEquals("Bearer jwt-expirado", chain.requestRecibida?.header("Authorization"))
        assertEquals(1, fakeStorage.vecesLimpiado)
        assertNull(fakeStorage.token)
    }

    @Test
    fun rutaAuth_con401_noAdjuntaTokenNiLimpiaSesion() {
        val fakeStorage = FakeAuthStorage(tokenInicial = "jwt-activo")
        val interceptor = AuthInterceptor(fakeStorage, fakeStorage)
        val chain = FakeChain(
            url = "https://ejemplo.test/api/v1/auth/login",
            responseCode = 401
        )

        val response = interceptor.intercept(chain)

        assertEquals(401, response.code)
        assertNull(chain.requestRecibida?.header("Authorization"))
        assertEquals(0, fakeStorage.vecesLimpiado)
        assertEquals("jwt-activo", fakeStorage.token)
    }

    @Test
    fun rutaProtegida_con401DeTokenAnterior_noLimpiaSesionNueva() {
        val fakeStorage = FakeAuthStorage(tokenInicial = "jwt-viejo")
        val interceptor = AuthInterceptor(fakeStorage, fakeStorage)
        val chain = FakeChain(
            url = "https://ejemplo.test/api/v1/pedidos",
            responseCode = 401,
            alProcesar = {
                // Simula un nuevo login ocurrido mientras viajaba la petición anterior.
                fakeStorage.token = "jwt-nuevo"
            }
        )

        interceptor.intercept(chain)

        assertEquals(0, fakeStorage.vecesLimpiado)
        assertEquals("jwt-nuevo", fakeStorage.token)
    }

    @Test
    fun rutaProtegida_con200_noLimpiaSesion() {
        val fakeStorage = FakeAuthStorage(tokenInicial = "jwt-valido")
        val interceptor = AuthInterceptor(fakeStorage, fakeStorage)
        val chain = FakeChain(
            url = "https://ejemplo.test/api/v1/pedidos",
            responseCode = 200
        )

        val response = interceptor.intercept(chain)

        assertEquals(200, response.code)
        assertEquals("Bearer jwt-valido", chain.requestRecibida?.header("Authorization"))
        assertEquals(0, fakeStorage.vecesLimpiado)
    }

    private class FakeAuthStorage(tokenInicial: String?) : TokenProvider, SessionInvalidator {
        var token: String? = tokenInicial
        var vecesLimpiado: Int = 0

        override suspend fun obtenerToken(): String? = token

        override suspend fun limpiar() {
            vecesLimpiado++
            token = null
        }
    }

    private class FakeChain(
        url: String,
        private val responseCode: Int,
        private val alProcesar: () -> Unit = {}
    ) : Interceptor.Chain {

        private val requestInicial = Request.Builder().url(url).build()
        var requestRecibida: Request? = null

        override fun request(): Request = requestInicial

        override fun proceed(request: Request): Response {
            requestRecibida = request
            alProcesar()
            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(responseCode)
                .message("Test")
                .body("{}".toResponseBody())
                .build()
        }

        override fun connection(): Connection? = null
        override fun call(): Call = throw UnsupportedOperationException()
        override fun connectTimeoutMillis(): Int = 0
        override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun readTimeoutMillis(): Int = 0
        override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun writeTimeoutMillis(): Int = 0
        override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
    }
}

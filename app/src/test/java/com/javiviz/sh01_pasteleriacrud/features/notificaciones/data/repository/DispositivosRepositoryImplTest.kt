package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.repository

import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.DispositivosRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource.FcmTokenDataSource
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.usecase.EliminarTokenDispositivoUseCase
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.usecase.RegistrarTokenDispositivoUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DispositivosRepositoryImplTest {

    @Test
    fun registrarSinTokenExplicito_consultaFirebaseYEnviaAlBackend() = runTest {
        val fcm = FakeFcmTokenDataSource("fcm-token-123")
        val remote = FakeDispositivosRemoteDataSource()
        val useCase = RegistrarTokenDispositivoUseCase(DispositivosRepositoryImpl(fcm, remote))

        val resultado = useCase()

        assertTrue(resultado.isSuccess)
        assertEquals(1, fcm.consultas)
        assertEquals(listOf("fcm-token-123"), remote.tokensRegistrados)
    }

    @Test
    fun registrarDesdeOnNewToken_usaTokenExplicitoSinConsultarFirebase() = runTest {
        val fcm = FakeFcmTokenDataSource("fcm-viejo")
        val remote = FakeDispositivosRemoteDataSource()
        val useCase = RegistrarTokenDispositivoUseCase(DispositivosRepositoryImpl(fcm, remote))

        val resultado = useCase("fcm-rotado-456")

        assertTrue(resultado.isSuccess)
        assertEquals(0, fcm.consultas)
        assertEquals(listOf("fcm-rotado-456"), remote.tokensRegistrados)
    }

    @Test
    fun eliminarToken_obtieneTokenActualYLoDesvinculaEnApi() = runTest {
        val fcm = FakeFcmTokenDataSource("fcm-token-123")
        val remote = FakeDispositivosRemoteDataSource()
        val useCase = EliminarTokenDispositivoUseCase(DispositivosRepositoryImpl(fcm, remote))

        val resultado = useCase()

        assertTrue(resultado.isSuccess)
        assertEquals(listOf("fcm-token-123"), remote.tokensEliminados)
    }

    private class FakeFcmTokenDataSource(private val token: String) : FcmTokenDataSource {
        var consultas = 0
        override suspend fun obtenerTokenActual(): Result<String> {
            consultas++
            return Result.success(token)
        }
    }

    private class FakeDispositivosRemoteDataSource : DispositivosRemoteDataSource {
        val tokensRegistrados = mutableListOf<String>()
        val tokensEliminados = mutableListOf<String>()

        override suspend fun registrarToken(token: String): Result<Unit> {
            tokensRegistrados += token
            return Result.success(Unit)
        }

        override suspend fun eliminarToken(token: String): Result<Unit> {
            tokensEliminados += token
            return Result.success(Unit)
        }
    }
}

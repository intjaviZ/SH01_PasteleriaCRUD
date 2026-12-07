package com.javiviz.sh01_pasteleriacrud.features.main.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.model.Sesion
import com.javiviz.sh01_pasteleriacrud.core.model.Usuario
import com.javiviz.sh01_pasteleriacrud.features.login.domain.repository.LoginRepository
import com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase.CerrarSesionUseCase
import com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase.ObservarSesionUseCase
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.repository.DispositivosRepository
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.usecase.EliminarTokenDispositivoUseCase
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.usecase.RegistrarTokenDispositivoUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun sesionActiva_registraTokenFcmAutomaticamente() = runTest {
        val eventos = mutableListOf<String>()
        val sesionFlow = MutableStateFlow<Sesion?>(sesionActiva())
        val viewModel = crearViewModel(sesionFlow, eventos)

        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is MainUiState.Autenticado)
        assertEquals(listOf("registrar_token"), eventos)
        collector.cancel()
    }

    @Test
    fun cerrarSesion_eliminaTokenPrimeroYLuegoLimpiaSesion() = runTest {
        val eventos = mutableListOf<String>()
        val sesionFlow = MutableStateFlow<Sesion?>(sesionActiva())
        val viewModel = crearViewModel(sesionFlow, eventos)

        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        eventos.clear()

        viewModel.cerrarSesion()
        advanceUntilIdle()

        assertEquals(listOf("eliminar_token", "limpiar_sesion"), eventos)
        assertEquals(MainUiState.SinSesion, viewModel.uiState.value)
        collector.cancel()
    }

    @Test
    fun cerrarSesion_aunqueFalleEliminarToken_limpiaSesionLocal() = runTest {
        val eventos = mutableListOf<String>()
        val sesionFlow = MutableStateFlow<Sesion?>(sesionActiva())
        val viewModel = crearViewModel(sesionFlow, eventos, errorEliminarToken = DomainError.SinConexion)

        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        eventos.clear()

        viewModel.cerrarSesion()
        advanceUntilIdle()

        assertEquals(listOf("eliminar_token", "limpiar_sesion"), eventos)
        assertEquals(MainUiState.SinSesion, viewModel.uiState.value)
        collector.cancel()
    }

    private fun sesionActiva(): Sesion = Sesion(
        accessToken = "jwt-valido",
        expiraEn = Instant.now().plusSeconds(3600),
        usuario = Usuario(1, "Ana", null, "ana@test.com", Rol.CLIENTE)
    )

    private fun crearViewModel(
        sesionFlow: MutableStateFlow<Sesion?>,
        eventos: MutableList<String>,
        errorEliminarToken: Throwable? = null
    ): MainViewModel {
        val loginRepo = object : LoginRepository {
            override suspend fun login(email: String, password: String): Result<Sesion> =
                Result.failure(IllegalStateException())
            override fun observarSesion(): Flow<Sesion?> = sesionFlow
            override suspend fun cerrarSesion() {
                eventos += "limpiar_sesion"
                sesionFlow.value = null
            }
        }
        val dispositivosRepo = object : DispositivosRepository {
            override suspend fun obtenerTokenActual(): Result<String> = Result.success("fcm-1")
            override suspend fun registrarToken(token: String?): Result<Unit> {
                eventos += "registrar_token"
                return Result.success(Unit)
            }
            override suspend fun eliminarToken(token: String?): Result<Unit> {
                eventos += "eliminar_token"
                return errorEliminarToken?.let { Result.failure(it) } ?: Result.success(Unit)
            }
        }
        return MainViewModel(
            observarSesionUseCase = ObservarSesionUseCase(loginRepo),
            cerrarSesionUseCase = CerrarSesionUseCase(loginRepo),
            registrarTokenDispositivoUseCase = RegistrarTokenDispositivoUseCase(dispositivosRepo),
            eliminarTokenDispositivoUseCase = EliminarTokenDispositivoUseCase(dispositivosRepo)
        )
    }
}

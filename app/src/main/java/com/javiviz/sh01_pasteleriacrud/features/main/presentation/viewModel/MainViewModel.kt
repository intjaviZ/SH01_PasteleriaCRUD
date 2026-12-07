package com.javiviz.sh01_pasteleriacrud.features.main.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiviz.sh01_pasteleriacrud.core.model.Sesion
import com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase.CerrarSesionUseCase
import com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase.ObservarSesionUseCase
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.usecase.EliminarTokenDispositivoUseCase
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.usecase.RegistrarTokenDispositivoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

/**
 * Fuente de verdad de "¿hay sesión?" y ciclo de vida del token FCM:
 *  - Al iniciar sesión o reabrir con sesión activa: registra el token del dispositivo.
 *  - Al cerrar sesión: llama primero a `DELETE /dispositivos/token` con JWT vigente y luego limpia sesión.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    observarSesionUseCase: ObservarSesionUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase,
    private val registrarTokenDispositivoUseCase: RegistrarTokenDispositivoUseCase,
    private val eliminarTokenDispositivoUseCase: EliminarTokenDispositivoUseCase
) : ViewModel() {

    private var ultimoAccessTokenRegistrado: String? = null

    val uiState: StateFlow<MainUiState> = observarSesionUseCase()
        .map<Sesion?, MainUiState> { sesion ->
            when {
                sesion == null -> {
                    ultimoAccessTokenRegistrado = null
                    MainUiState.SinSesion
                }
                sesion.expiraEn.isBefore(Instant.now()) -> {
                    ultimoAccessTokenRegistrado = null
                    cerrarSesionUseCase() // sesión vencida: se limpia el almacenamiento
                    MainUiState.SinSesion
                }
                else -> {
                    if (sesion.accessToken != ultimoAccessTokenRegistrado) {
                        ultimoAccessTokenRegistrado = sesion.accessToken
                        sincronizarTokenDispositivo()
                    }
                    MainUiState.Autenticado(sesion.usuario)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Cargando)

    fun sincronizarTokenDispositivo() {
        viewModelScope.launch {
            runCatching { registrarTokenDispositivoUseCase() }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            // Primero desvinculamos el token FCM mientras el JWT sigue vigente;
            // si falla la red, igual limpiamos la sesión local.
            runCatching { eliminarTokenDispositivoUseCase() }
            ultimoAccessTokenRegistrado = null
            cerrarSesionUseCase()
        }
    }
}

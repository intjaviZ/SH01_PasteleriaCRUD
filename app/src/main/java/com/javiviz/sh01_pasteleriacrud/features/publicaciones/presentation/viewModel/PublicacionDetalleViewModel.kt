package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.navigation.Rutas
import com.javiviz.sh01_pasteleriacrud.core.ui.mensajeParaUsuario
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.DespublicarPublicacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ObtenerPublicacionDetalleUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.PublicarPublicacionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PublicacionDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerPublicacionDetalleUseCase: ObtenerPublicacionDetalleUseCase,
    private val publicarPublicacionUseCase: PublicarPublicacionUseCase,
    private val despublicarPublicacionUseCase: DespublicarPublicacionUseCase
) : ViewModel() {

    private val publicacionId: Int = savedStateHandle.get<Int>(Rutas.ARG_PUBLICACION_ID) ?: -1

    private val _uiState = MutableStateFlow(PublicacionDetalleUiState())
    val uiState: StateFlow<PublicacionDetalleUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            obtenerPublicacionDetalleUseCase(publicacionId).fold(
                onSuccess = { publicacion ->
                    _uiState.update { it.copy(cargando = false, publicacion = publicacion) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(cargando = false, error = error.mensajeParaUsuario()) }
                }
            )
        }
    }

    fun alternarVisibilidad() {
        val actual = _uiState.value.publicacion ?: return
        if (_uiState.value.procesando) return

        _uiState.update { it.copy(procesando = true, errorAccion = null) }
        viewModelScope.launch {
            val resultado = if (actual.activa) {
                despublicarPublicacionUseCase(actual.id)
            } else {
                publicarPublicacionUseCase(actual.id)
            }

            resultado.fold(
                onSuccess = { cambio ->
                    val refrescada = obtenerPublicacionDetalleUseCase(actual.id).getOrNull()
                    val texto = if (cambio.activa) {
                        "Publicación visible para clientes."
                    } else {
                        "Publicación ocultada del catálogo público."
                    }
                    _uiState.update { s ->
                        s.copy(
                            procesando = false,
                            publicacion = refrescada ?: actual.copy(
                                activa = cambio.activa,
                                fechaActualizacion = cambio.fechaActualizacion ?: actual.fechaActualizacion
                            ),
                            mensaje = texto,
                            publicacionModificada = true
                        )
                    }
                },
                onFailure = { error ->
                    val refrescada = if (error is DomainError.TransicionInvalida) {
                        obtenerPublicacionDetalleUseCase(actual.id).getOrNull()
                    } else null
                    _uiState.update { s ->
                        s.copy(
                            procesando = false,
                            publicacion = refrescada ?: s.publicacion,
                            errorAccion = error.mensajeParaUsuario(),
                            publicacionModificada = s.publicacionModificada || refrescada != null
                        )
                    }
                }
            )
        }
    }

    fun consumirMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    fun consumirModificada() {
        _uiState.update { it.copy(publicacionModificada = false) }
    }
}

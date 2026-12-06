package com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiviz.sh01_pasteleriacrud.core.ui.mensajeParaUsuario
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerCatalogoCompletoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogoViewModel @Inject constructor(
    private val obtenerCatalogoCompletoUseCase: ObtenerCatalogoCompletoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogoUiState())
    val uiState: StateFlow<CatalogoUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        val hayDatosPrevios = _uiState.value.pasteles.isNotEmpty() || _uiState.value.config != null
        _uiState.update {
            it.copy(
                cargando = !hayDatosPrevios,
                refrescando = hayDatosPrevios,
                error = null
            )
        }
        viewModelScope.launch {
            obtenerCatalogoCompletoUseCase().fold(
                onSuccess = { catalogo ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            refrescando = false,
                            pasteles = catalogo.pasteles,
                            rellenos = catalogo.rellenos,
                            config = catalogo.config,
                            modoSinConexion = catalogo.desdeCache,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            refrescando = false,
                            error = error.mensajeParaUsuario()
                        )
                    }
                }
            )
        }
    }
}

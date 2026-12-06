package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.ui.mensajeParaUsuario
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerPastelesUseCase
import com.javiviz.sh01_pasteleriacrud.features.login.domain.usecase.ObservarSesionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.FiltroPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.DespublicarPublicacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ListarPasteleriasUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ListarPublicacionesUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.PublicarPublicacionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Maneja el catálogo visual de publicaciones para ambos roles:
 *  - CLIENTE: explora publicaciones activas con filtro por pastelería, sabor y orden.
 *  - REPOSTERA: lista sus propias publicaciones (incluyendo ocultas) y alterna su visibilidad.
 */
@HiltViewModel
class PublicacionesViewModel @Inject constructor(
    private val listarPublicacionesUseCase: ListarPublicacionesUseCase,
    private val listarPasteleriasUseCase: ListarPasteleriasUseCase,
    private val obtenerPastelesUseCase: ObtenerPastelesUseCase,
    private val observarSesionUseCase: ObservarSesionUseCase,
    private val publicarPublicacionUseCase: PublicarPublicacionUseCase,
    private val despublicarPublicacionUseCase: DespublicarPublicacionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PublicacionesUiState())
    val uiState: StateFlow<PublicacionesUiState> = _uiState.asStateFlow()

    private var esRepostera: Boolean = false
    private var pasteleriaPropiaId: Int? = null
    private var cargaJob: Job? = null

    init {
        inicializar()
    }

    private fun inicializar() {
        viewModelScope.launch {
            val usuario = observarSesionUseCase().first()?.usuario
            esRepostera = usuario?.rol == Rol.REPOSTERA
            pasteleriaPropiaId = usuario?.pasteleriaId

            val saboresDeferred = async { obtenerPastelesUseCase().getOrDefault(emptyList()) }
            val pasteleriasDeferred = async {
                if (esRepostera) emptyList()
                else listarPasteleriasUseCase(limit = 50).getOrNull()?.data.orEmpty()
            }

            _uiState.update {
                it.copy(
                    sabores = saboresDeferred.await(),
                    pastelerias = pasteleriasDeferred.await()
                )
            }

            cargarPagina(1)
        }
    }

    fun onPasteleriaFiltroChange(pasteleriaId: Int?) {
        if (esRepostera || pasteleriaId == _uiState.value.pasteleriaFiltroId) return
        _uiState.update { it.copy(pasteleriaFiltroId = pasteleriaId, publicaciones = emptyList(), hayMas = false) }
        cargarPagina(1)
    }

    fun onSaborFiltroChange(saborId: Int?) {
        if (saborId == _uiState.value.saborFiltroId) return
        _uiState.update { it.copy(saborFiltroId = saborId, publicaciones = emptyList(), hayMas = false) }
        cargarPagina(1)
    }

    fun onOrdenChange(opcion: OpcionOrdenPublicaciones) {
        if (opcion == _uiState.value.ordenSeleccionado) return
        _uiState.update { it.copy(ordenSeleccionado = opcion, publicaciones = emptyList(), hayMas = false) }
        cargarPagina(1)
    }

    fun recargar() {
        viewModelScope.launch {
            if (_uiState.value.sabores.isEmpty()) {
                val sabores = obtenerPastelesUseCase().getOrDefault(emptyList())
                _uiState.update { it.copy(sabores = sabores) }
            }
            if (!esRepostera && _uiState.value.pastelerias.isEmpty()) {
                val pastelerias = listarPasteleriasUseCase(limit = 50).getOrNull()?.data.orEmpty()
                _uiState.update { it.copy(pastelerias = pastelerias) }
            }
        }
        cargarPagina(1)
    }

    fun cargarMas() {
        val actual = _uiState.value
        if (actual.cargando || actual.cargandoMas || !actual.hayMas) return
        cargarPagina(actual.paginaActual + 1)
    }

    fun alternarVisibilidad(publicacion: Publicacion) {
        if (!esRepostera || publicacion.id in _uiState.value.procesandoVisibilidadIds) return

        _uiState.update {
            it.copy(
                procesandoVisibilidadIds = it.procesandoVisibilidadIds + publicacion.id,
                error = null
            )
        }

        viewModelScope.launch {
            val resultado = if (publicacion.activa) {
                despublicarPublicacionUseCase(publicacion.id)
            } else {
                publicarPublicacionUseCase(publicacion.id)
            }

            resultado.fold(
                onSuccess = { cambio ->
                    val texto = if (cambio.activa) {
                        "Publicación activada."
                    } else {
                        "Publicación ocultada del catálogo público."
                    }
                    _uiState.update { s ->
                        s.copy(
                            procesandoVisibilidadIds = s.procesandoVisibilidadIds - publicacion.id,
                            publicaciones = s.publicaciones.map { item ->
                                if (item.id == publicacion.id) item.copy(activa = cambio.activa) else item
                            },
                            mensaje = texto
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update { s ->
                        s.copy(
                            procesandoVisibilidadIds = s.procesandoVisibilidadIds - publicacion.id,
                            mensaje = error.mensajeParaUsuario()
                        )
                    }
                    if (error is DomainError.TransicionInvalida) {
                        cargarPagina(1)
                    }
                }
            )
        }
    }

    fun consumirMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    private fun cargarPagina(pagina: Int) {
        cargaJob?.cancel()
        val esPrimera = pagina == 1

        _uiState.update {
            if (esPrimera) it.copy(cargando = true, cargandoMas = false, error = null)
            else it.copy(cargandoMas = true, error = null)
        }

        cargaJob = viewModelScope.launch {
            val estado = _uiState.value
            val filtro = FiltroPublicaciones(
                pasteleriaId = if (esRepostera) pasteleriaPropiaId else estado.pasteleriaFiltroId,
                saborId = estado.saborFiltroId,
                orden = estado.ordenSeleccionado.orden,
                direccion = estado.ordenSeleccionado.direccion,
                incluirInactivas = esRepostera,
                page = pagina,
                limit = TAMANO_PAGINA
            )

            listarPublicacionesUseCase(filtro).fold(
                onSuccess = { resultado ->
                    _uiState.update { s ->
                        s.copy(
                            cargando = false,
                            cargandoMas = false,
                            publicaciones = if (esPrimera) resultado.data else s.publicaciones + resultado.data,
                            paginaActual = resultado.page,
                            hayMas = resultado.page < resultado.totalPaginas,
                            totalRegistros = resultado.totalRegistros
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update { s ->
                        s.copy(
                            cargando = false,
                            cargandoMas = false,
                            error = error.mensajeParaUsuario()
                        )
                    }
                }
            )
        }
    }

    private companion object {
        const val TAMANO_PAGINA = 12
    }
}

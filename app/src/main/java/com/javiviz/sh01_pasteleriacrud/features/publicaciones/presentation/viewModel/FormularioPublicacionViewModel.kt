package com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiviz.sh01_pasteleriacrud.core.navigation.Rutas
import com.javiviz.sh01_pasteleriacrud.core.ui.mensajeParaUsuario
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerConfiguracionTamanosUseCase
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerPastelesUseCase
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.usecase.SubirImagenUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.NuevaPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.CrearPublicacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.EditarPublicacionUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ObtenerPublicacionDetalleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Formulario de creación y edición de publicaciones (solo REPOSTERA).
 * Incluye `porciones` y calcula en vivo el `precio_total` (`precio_base_porcion × porciones`).
 */
@HiltViewModel
class FormularioPublicacionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerPastelesUseCase: ObtenerPastelesUseCase,
    private val obtenerConfiguracionTamanosUseCase: ObtenerConfiguracionTamanosUseCase,
    private val obtenerPublicacionDetalleUseCase: ObtenerPublicacionDetalleUseCase,
    private val subirImagenUseCase: SubirImagenUseCase,
    private val crearPublicacionUseCase: CrearPublicacionUseCase,
    private val editarPublicacionUseCase: EditarPublicacionUseCase
) : ViewModel() {

    private val publicacionId: Int? = savedStateHandle.get<Int>(Rutas.ARG_PUBLICACION_ID)
        ?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(
        FormularioPublicacionUiState(esEdicion = publicacionId != null)
    )
    val uiState: StateFlow<FormularioPublicacionUiState> = _uiState.asStateFlow()

    private var publicacionOriginal: Publicacion? = null

    /** Cachea el id de la última imagen subida para esa URI por si el paso 2 falla por validación. */
    private var imagenSubidaId: Int? = null
    private var imagenSubidaUri: String? = null

    init {
        cargarInicial()
    }

    fun cargarInicial() {
        _uiState.update { it.copy(cargandoInicial = true, errorCarga = null) }
        viewModelScope.launch {
            val saboresDeferred = async { obtenerPastelesUseCase() }
            val configDeferred = async { obtenerConfiguracionTamanosUseCase() }
            val detalleDeferred = publicacionId?.let { id ->
                async { obtenerPublicacionDetalleUseCase(id) }
            }

            val resSabores = saboresDeferred.await()
            val resConfig = configDeferred.await()
            val resDetalle = detalleDeferred?.await()

            val error = resSabores.exceptionOrNull() ?: resDetalle?.exceptionOrNull()
            if (error != null) {
                _uiState.update {
                    it.copy(cargandoInicial = false, errorCarga = error.mensajeParaUsuario())
                }
                return@launch
            }

            val sabores = resSabores.getOrDefault(emptyList())
            val opcionesPorciones = resConfig.getOrNull()?.opcionesPorciones
                ?.takeIf { it.isNotEmpty() }
                ?: FormularioPublicacionUiState.OPCIONES_PORCIONES_DEFECTO
            val detalle = resDetalle?.getOrNull()
            publicacionOriginal = detalle

            _uiState.update { s ->
                s.copy(
                    cargandoInicial = false,
                    sabores = sabores,
                    opcionesPorciones = opcionesPorciones,
                    titulo = detalle?.titulo ?: s.titulo,
                    descripcion = detalle?.descripcion.orEmpty(),
                    saborId = detalle?.saborId ?: s.saborId,
                    porciones = detalle?.porciones ?: s.porciones ?: opcionesPorciones.firstOrNull(),
                    precioTexto = detalle?.precioBasePorcion?.stripTrailingZeros()?.toPlainString() ?: s.precioTexto,
                    imagenUrlActual = detalle?.imagenUrl
                )
            }
        }
    }

    fun onTituloChange(valor: String) {
        _uiState.update {
            it.copy(
                titulo = valor.take(ValidadorPublicacion.TITULO_MAX),
                errores = it.errores.copy(titulo = null),
                errorGeneral = null
            )
        }
    }

    fun onDescripcionChange(valor: String) {
        _uiState.update {
            it.copy(
                descripcion = valor.take(ValidadorPublicacion.DESCRIPCION_MAX),
                errores = it.errores.copy(descripcion = null),
                errorGeneral = null
            )
        }
    }

    fun onSaborChange(saborId: Int) {
        _uiState.update {
            it.copy(
                saborId = saborId,
                errores = it.errores.copy(sabor = null),
                errorGeneral = null
            )
        }
    }

    fun onPorcionesChange(porciones: Int) {
        _uiState.update {
            it.copy(
                porciones = porciones,
                errores = it.errores.copy(porciones = null),
                errorGeneral = null
            )
        }
    }

    fun onPrecioChange(valor: String) {
        val filtrado = valor.filter { it.isDigit() || it == '.' || it == ',' }
        _uiState.update {
            it.copy(
                precioTexto = filtrado,
                errores = it.errores.copy(precio = null),
                errorGeneral = null
            )
        }
    }

    fun onImagenSeleccionada(uriString: String) {
        if (uriString != imagenSubidaUri) {
            imagenSubidaId = null
            imagenSubidaUri = null
        }
        _uiState.update {
            it.copy(
                imagenUriLocal = uriString,
                errores = it.errores.copy(imagen = null),
                errorGeneral = null
            )
        }
    }

    fun onGuardarClick() {
        val actual = _uiState.value
        if (actual.guardando) return

        val errores = ValidadorPublicacion.validar(actual)
        if (errores.hayErrores()) {
            _uiState.update { it.copy(errores = errores) }
            return
        }

        val saborId = actual.saborId ?: return
        val porciones = actual.porciones ?: return
        val precio = ValidadorPublicacion.parsearPrecio(actual.precioTexto) ?: return

        _uiState.update { it.copy(guardando = true, errorGeneral = null, errores = errores) }

        viewModelScope.launch {
            val nuevoImagenId: Int? = if (!actual.imagenUriLocal.isNullOrBlank()) {
                obtenerOSubirImagen(actual.imagenUriLocal)
                    .getOrElse { error ->
                        _uiState.update {
                            it.copy(
                                guardando = false,
                                subiendoImagen = false,
                                errorGeneral = error.mensajeParaUsuario()
                            )
                        }
                        return@launch
                    }
            } else {
                null
            }

            val idEdicion = publicacionId
            val resultado = if (idEdicion == null) {
                val imagenId = nuevoImagenId ?: run {
                    _uiState.update {
                        it.copy(guardando = false, errorGeneral = "Debes seleccionar una imagen.")
                    }
                    return@launch
                }
                crearPublicacionUseCase(
                    NuevaPublicacion(
                        titulo = actual.titulo.trim(),
                        descripcion = actual.descripcion.trim().ifEmpty { null },
                        saborId = saborId,
                        porciones = porciones,
                        precioBasePorcion = precio,
                        imagenId = imagenId
                    )
                )
            } else {
                val orig = publicacionOriginal
                val tituloLimpio = actual.titulo.trim()
                val descLimpia = actual.descripcion.trim()
                val edicion = EditarPublicacion(
                    titulo = if (orig == null || tituloLimpio != orig.titulo) tituloLimpio else null,
                    descripcion = if (orig == null || descLimpia != orig.descripcion.orEmpty()) descLimpia else null,
                    saborId = if (orig == null || saborId != orig.saborId) saborId else null,
                    porciones = if (orig == null || porciones != orig.porciones) porciones else null,
                    precioBasePorcion = if (orig == null || precio.compareTo(orig.precioBasePorcion) != 0) precio else null,
                    imagenId = nuevoImagenId
                )
                if (edicion == EditarPublicacion()) {
                    _uiState.update { it.copy(guardando = false, guardadoExitoso = true) }
                    return@launch
                }
                editarPublicacionUseCase(idEdicion, edicion)
            }

            resultado.fold(
                onSuccess = {
                    imagenSubidaId = null
                    imagenSubidaUri = null
                    _uiState.update { it.copy(guardando = false, subiendoImagen = false, guardadoExitoso = true) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            subiendoImagen = false,
                            errorGeneral = error.mensajeParaUsuario()
                        )
                    }
                }
            )
        }
    }

    fun consumirGuardado() {
        _uiState.update { it.copy(guardadoExitoso = false) }
    }

    private suspend fun obtenerOSubirImagen(uriString: String): Result<Int> {
        val existente = imagenSubidaId
        if (existente != null && imagenSubidaUri == uriString) {
            return Result.success(existente)
        }
        _uiState.update { it.copy(subiendoImagen = true) }
        return subirImagenUseCase(uriString, PropositoImagen.PUBLICACION).map { subida ->
            imagenSubidaId = subida.id
            imagenSubidaUri = uriString
            _uiState.update { it.copy(subiendoImagen = false) }
            subida.id
        }
    }
}

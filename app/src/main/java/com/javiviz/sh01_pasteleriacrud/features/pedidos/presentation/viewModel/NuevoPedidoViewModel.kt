package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase.BuscarDireccionesUseCase
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase.ObtenerDireccionDeCoordenadasUseCase
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase.ObtenerUbicacionUseCase
import com.javiviz.sh01_pasteleriacrud.core.navigation.Rutas
import com.javiviz.sh01_pasteleriacrud.core.ui.mensajeParaUsuario
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerConfiguracionTamanosUseCase
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerPastelesUseCase
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.usecase.ObtenerRellenosUseCase
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.usecase.SubirImagenUseCase
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase.CrearPedidoUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ListarPasteleriasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/** Formulario de pedido nuevo v1.3 (solo CLIENTE). Consume únicamente casos de uso. */
@HiltViewModel
class NuevoPedidoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val listarPasteleriasUseCase: ListarPasteleriasUseCase,
    private val obtenerPastelesUseCase: ObtenerPastelesUseCase,
    private val obtenerRellenosUseCase: ObtenerRellenosUseCase,
    private val obtenerConfiguracionTamanosUseCase: ObtenerConfiguracionTamanosUseCase,
    private val obtenerUbicacionUseCase: ObtenerUbicacionUseCase,
    private val buscarDireccionesUseCase: BuscarDireccionesUseCase,
    private val obtenerDireccionDeCoordenadasUseCase: ObtenerDireccionDeCoordenadasUseCase,
    private val subirImagenUseCase: SubirImagenUseCase,
    private val crearPedidoUseCase: CrearPedidoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(crearEstadoInicial(savedStateHandle))
    val uiState: StateFlow<NuevoPedidoUiState> = _uiState.asStateFlow()

    /** El item inicial usa uid 0; los siguientes (items y filas de distribución) parten de aquí. */
    private var siguienteUid = 1
    private var ubicacionJob: Job? = null
    private var busquedaDireccionJob: Job? = null

    /** Cachea `(itemUid -> (uri, imagenId))` para evitar resubir fotos si falla el envío del pedido. */
    private val imagenesSubidasPorItem = mutableMapOf<Int, Pair<String, Int>>()

    init {
        cargarCatalogo()
    }

    private fun crearEstadoInicial(savedStateHandle: SavedStateHandle): NuevoPedidoUiState {
        val pasteleriaId = savedStateHandle.get<Int>(Rutas.ARG_PASTELERIA_ID)?.takeIf { it > 0 }
        val publicacionId = savedStateHandle.get<Int>(Rutas.ARG_PUBLICACION_ID)?.takeIf { it > 0 }
        val saborId = savedStateHandle.get<Int>(Rutas.ARG_SABOR_ID)?.takeIf { it > 0 }
        val porciones = savedStateHandle.get<Int>(Rutas.ARG_PORCIONES)?.takeIf { it > 0 }
        val precioBase = savedStateHandle.get<String>(Rutas.ARG_PRECIO_BASE)
            ?.takeIf { it.isNotBlank() }
            ?.let { Rutas.decodificar(it).toBigDecimalOrNull() }
        val titulo = savedStateHandle.get<String>(Rutas.ARG_PUBLICACION_TITULO)
            ?.takeIf { it.isNotBlank() }
            ?.let { Rutas.decodificar(it) }
        val imagenUrl = savedStateHandle.get<String>(Rutas.ARG_PUBLICACION_IMAGEN_URL)
            ?.takeIf { it.isNotBlank() }
            ?.let { Rutas.decodificar(it) }

        return NuevoPedidoUiState(
            pasteleriaId = pasteleriaId,
            pasteleriaBloqueada = publicacionId != null && pasteleriaId != null,
            items = listOf(
                ItemFormUi(
                    uid = 0,
                    pastelId = saborId,
                    porciones = porciones,
                    publicacionId = publicacionId,
                    publicacionTitulo = titulo,
                    publicacionImagenUrl = imagenUrl,
                    precioBasePublicacion = precioBase
                )
            )
        )
    }

    // ---------------- Catálogo y pastelerías ----------------

    fun cargarCatalogo() {
        _uiState.update { it.copy(cargandoCatalogo = true, errorCatalogo = null) }
        viewModelScope.launch {
            val pastelerias = async { listarPasteleriasUseCase(limit = 50) }
            val pasteles = async { obtenerPastelesUseCase() }
            val rellenos = async { obtenerRellenosUseCase() }
            val config = async { obtenerConfiguracionTamanosUseCase() }

            val resultadoPastelerias = pastelerias.await()
            val resultadoPasteles = pasteles.await()
            val resultadoRellenos = rellenos.await()
            val resultadoConfig = config.await()

            val error = listOf(resultadoPastelerias, resultadoPasteles, resultadoRellenos, resultadoConfig)
                .firstNotNullOfOrNull { it.exceptionOrNull() }

            val listaPastelerias = resultadoPastelerias.getOrNull()?.data.orEmpty()

            _uiState.update { actual ->
                val pasteleriaPorDefecto = actual.pasteleriaId
                    ?: listaPastelerias.singleOrNull()?.id
                actual.copy(
                    cargandoCatalogo = false,
                    pastelerias = listaPastelerias,
                    pasteleriaId = pasteleriaPorDefecto,
                    pasteles = resultadoPasteles.getOrDefault(emptyList()),
                    rellenos = resultadoRellenos.getOrDefault(emptyList()),
                    config = resultadoConfig.getOrNull(),
                    errorCatalogo = error?.mensajeParaUsuario()
                )
            }
        }
    }

    // ---------------- Pastelería y tipo de entrega ----------------

    fun onPasteleriaChange(pasteleriaId: Int) {
        if (_uiState.value.pasteleriaBloqueada) return
        _uiState.update {
            it.copy(
                pasteleriaId = pasteleriaId,
                errorPasteleria = null,
                errorGeneral = null
            )
        }
    }

    fun onTipoEntregaChange(tipoEntrega: TipoEntrega) {
        if (tipoEntrega == _uiState.value.tipoEntrega) return
        if (tipoEntrega == TipoEntrega.RECOGER_EN_LOCAL) {
            ubicacionJob?.cancel()
            busquedaDireccionJob?.cancel()
        }
        _uiState.update {
            it.copy(
                tipoEntrega = tipoEntrega,
                obteniendoUbicacion = if (tipoEntrega == TipoEntrega.RECOGER_EN_LOCAL) false else it.obteniendoUbicacion,
                buscandoDirecciones = if (tipoEntrega == TipoEntrega.RECOGER_EN_LOCAL) false else it.buscandoDirecciones,
                sugerenciasDireccion = if (tipoEntrega == TipoEntrega.RECOGER_EN_LOCAL) emptyList() else it.sugerenciasDireccion,
                errorUbicacion = null,
                erroresDireccion = ErroresDireccionEntrega(),
                errorGeneral = null
            )
        }
    }

    fun onDireccionChange(valor: String) {
        val acotado = valor.take(ValidadorNuevoPedido.DIRECCION_MAX)
        busquedaDireccionJob?.cancel()

        // Al escribir manualmente, invalidamos coordenadas previas para evitar desfase con el texto.
        _uiState.update {
            it.copy(
                direccionTexto = acotado,
                latitud = null,
                longitud = null,
                errorUbicacion = null,
                erroresDireccion = it.erroresDireccion.copy(direccion = null, ubicacion = null),
                errorGeneral = null,
                sugerenciasDireccion = if (acotado.trim().length < 3) emptyList() else it.sugerenciasDireccion,
                buscandoDirecciones = acotado.trim().length >= 3
            )
        }

        if (acotado.trim().length < 3) return

        busquedaDireccionJob = viewModelScope.launch {
            delay(DEBOUNCE_BUSQUEDA_MS)
            val sugerencias = buscarDireccionesUseCase(acotado).getOrDefault(emptyList())
            _uiState.update { actual ->
                if (actual.direccionTexto == acotado) {
                    actual.copy(
                        buscandoDirecciones = false,
                        sugerenciasDireccion = sugerencias
                    )
                } else {
                    actual
                }
            }
        }
    }

    fun onSugerenciaDireccionClick(sugerencia: SugerenciaDireccion) {
        busquedaDireccionJob?.cancel()
        _uiState.update {
            it.copy(
                direccionTexto = sugerencia.direccionCompleta.take(ValidadorNuevoPedido.DIRECCION_MAX),
                latitud = sugerencia.latitud,
                longitud = sugerencia.longitud,
                sugerenciasDireccion = emptyList(),
                buscandoDirecciones = false,
                errorUbicacion = null,
                erroresDireccion = it.erroresDireccion.copy(direccion = null, ubicacion = null),
                errorGeneral = null
            )
        }
    }

    fun limpiarDireccion() {
        busquedaDireccionJob?.cancel()
        _uiState.update {
            it.copy(
                direccionTexto = "",
                latitud = null,
                longitud = null,
                sugerenciasDireccion = emptyList(),
                buscandoDirecciones = false,
                errorUbicacion = null,
                erroresDireccion = it.erroresDireccion.copy(direccion = null, ubicacion = null)
            )
        }
    }

    fun onReferenciasDireccionChange(valor: String) {
        _uiState.update {
            it.copy(
                referenciasDireccion = valor.take(ValidadorNuevoPedido.REFERENCIAS_MAX),
                erroresDireccion = it.erroresDireccion.copy(referencias = null),
                errorGeneral = null
            )
        }
    }

    fun obtenerUbicacionActual() {
        if (_uiState.value.obteniendoUbicacion) return
        ubicacionJob?.cancel()
        busquedaDireccionJob?.cancel()
        _uiState.update {
            it.copy(
                obteniendoUbicacion = true,
                buscandoDirecciones = false,
                sugerenciasDireccion = emptyList(),
                errorUbicacion = null,
                erroresDireccion = it.erroresDireccion.copy(ubicacion = null)
            )
        }

        ubicacionJob = viewModelScope.launch {
            obtenerUbicacionUseCase().fold(
                onSuccess = { ubicacion ->
                    val direccionLegible = obtenerDireccionDeCoordenadasUseCase(
                        latitud = ubicacion.latitud,
                        longitud = ubicacion.longitud
                    ).getOrNull()?.take(ValidadorNuevoPedido.DIRECCION_MAX)

                    _uiState.update { actual ->
                        actual.copy(
                            obteniendoUbicacion = false,
                            direccionTexto = direccionLegible?.takeIf { it.isNotBlank() }
                                ?: actual.direccionTexto,
                            latitud = ubicacion.latitud,
                            longitud = ubicacion.longitud,
                            errorUbicacion = null,
                            erroresDireccion = actual.erroresDireccion.copy(
                                direccion = if (!direccionLegible.isNullOrBlank()) null else actual.erroresDireccion.direccion,
                                ubicacion = null
                            )
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            obteniendoUbicacion = false,
                            errorUbicacion = error.mensajeParaUsuario()
                        )
                    }
                }
            )
        }
    }

    // ---------------- Datos generales ----------------

    fun onFechaSeleccionada(fecha: LocalDate) {
        _uiState.update {
            it.copy(
                fechaEntrega = fecha,
                erroresFecha = it.erroresFecha.copy(fecha = null),
                errorGeneral = null
            )
        }
    }

    fun onHoraSeleccionada(hora: Int) {
        _uiState.update {
            it.copy(
                horaEntrega = hora,
                erroresFecha = it.erroresFecha.copy(hora = null),
                errorGeneral = null
            )
        }
    }

    fun onNotasChange(valor: String) {
        _uiState.update { it.copy(notas = valor, errorGeneral = null) }
    }

    // ---------------- Items ----------------

    fun agregarItem() {
        _uiState.update { it.copy(items = it.items + ItemFormUi(uid = siguienteUid++)) }
    }

    fun quitarItem(uid: Int) {
        imagenesSubidasPorItem.remove(uid)
        _uiState.update { s ->
            if (s.items.size <= 1) s
            else {
                val restantes = s.items.filterNot { it.uid == uid }
                val sigueBloqueada = restantes.any { it.publicacionId != null }
                s.copy(items = restantes, pasteleriaBloqueada = sigueBloqueada)
            }
        }
    }

    fun onPastelChange(uid: Int, pastelId: Int) {
        val pastel = _uiState.value.pasteles.firstOrNull { it.id == pastelId }
        actualizarItem(uid) { item ->
            item.copy(
                pastelId = pastelId,
                // Si el pastel nuevo no admite relleno, se descarta el que hubiera elegido.
                rellenoId = if (pastel?.permiteRelleno == true) item.rellenoId else null,
                errores = item.errores.copy(pastel = null, relleno = null)
            )
        }
    }

    fun onRellenoChange(uid: Int, rellenoId: Int) {
        actualizarItem(uid) { it.copy(rellenoId = rellenoId, errores = it.errores.copy(relleno = null)) }
    }

    fun onPorcionesChange(uid: Int, porciones: Int) {
        val umbral = _uiState.value.config?.umbralDistribucion ?: Int.MAX_VALUE
        actualizarItem(uid) { item ->
            val sigueDividiendo = item.dividirEnTortas && porciones >= umbral
            item.copy(
                porciones = porciones,
                dividirEnTortas = sigueDividiendo,
                distribucion = if (sigueDividiendo) item.distribucion else emptyList(),
                errores = item.errores.copy(porciones = null, distribucion = null)
            )
        }
    }

    fun onColorPrimarioChange(uid: Int, hex: String) {
        actualizarItem(uid) { it.copy(colorPrimario = hex, errores = it.errores.copy(colorPrimario = null)) }
    }

    fun onColorSecundarioChange(uid: Int, hex: String) {
        actualizarItem(uid) { it.copy(colorSecundario = hex, errores = it.errores.copy(colorSecundario = null)) }
    }

    fun onDedicatoriaChange(uid: Int, valor: String) {
        val maximo = _uiState.value.config?.dedicatoriaMaxCaracteres ?: 50
        actualizarItem(uid) {
            it.copy(dedicatoria = valor.take(maximo), errores = it.errores.copy(dedicatoria = null))
        }
    }

    fun onImagenReferenciaSeleccionada(uid: Int, uriString: String) {
        val existente = _uiState.value.items.firstOrNull { it.uid == uid } ?: return
        // Contrato v1.3: no se puede combinar publicacion_id con imagen_referencia_id.
        if (existente.publicacionId != null) return

        val cacheado = imagenesSubidasPorItem[uid]
        if (cacheado != null && cacheado.first != uriString) {
            imagenesSubidasPorItem.remove(uid)
        }

        actualizarItem(uid) { item ->
            item.copy(
                imagenReferenciaUriLocal = uriString,
                errores = item.errores.copy(colorPrimario = null, colorSecundario = null, origen = null)
            )
        }
    }

    fun quitarImagenReferencia(uid: Int) {
        imagenesSubidasPorItem.remove(uid)
        actualizarItem(uid) { item ->
            item.copy(
                imagenReferenciaUriLocal = null,
                errores = item.errores.copy(origen = null)
            )
        }
    }

    // ---------------- Distribución de tortas ----------------

    fun onDividirChange(uid: Int, activo: Boolean) {
        actualizarItem(uid) { item ->
            if (activo) {
                item.copy(
                    dividirEnTortas = true,
                    distribucion = item.distribucion.ifEmpty {
                        listOf(FilaDistribucionUi(uid = siguienteUid++, porcionesTorta = item.porciones))
                    }
                )
            } else {
                item.copy(
                    dividirEnTortas = false,
                    distribucion = emptyList(),
                    errores = item.errores.copy(distribucion = null)
                )
            }
        }
    }

    fun agregarFila(uid: Int) {
        actualizarItem(uid) {
            it.copy(
                distribucion = it.distribucion + FilaDistribucionUi(uid = siguienteUid++),
                errores = it.errores.copy(distribucion = null)
            )
        }
    }

    fun quitarFila(uid: Int, filaUid: Int) {
        actualizarItem(uid) {
            it.copy(
                distribucion = it.distribucion.filterNot { fila -> fila.uid == filaUid },
                errores = it.errores.copy(distribucion = null)
            )
        }
    }

    fun onFilaPorcionesChange(uid: Int, filaUid: Int, porciones: Int) {
        actualizarFila(uid, filaUid) { it.copy(porcionesTorta = porciones) }
    }

    fun onFilaCantidadChange(uid: Int, filaUid: Int, texto: String) {
        actualizarFila(uid, filaUid) { it.copy(cantidad = texto.filter { c -> c.isDigit() }.take(2)) }
    }

    // ---------------- Envío ----------------

    fun onEnviarClick() {
        val actual = _uiState.value
        if (actual.enviando) return
        val config = actual.config ?: return
        val zona = ZoneId.systemDefault()

        val errorPasteleria = ValidadorNuevoPedido.pasteleria(actual.pasteleriaId)
        val erroresDireccion = ValidadorNuevoPedido.direccionEntrega(
            tipoEntrega = actual.tipoEntrega,
            direccion = actual.direccionTexto,
            referencias = actual.referenciasDireccion,
            latitud = actual.latitud,
            longitud = actual.longitud
        )
        val erroresFecha = ValidadorNuevoPedido.fechaEntrega(
            fecha = actual.fechaEntrega,
            hora = actual.horaEntrega,
            margenHoras = config.margenMinimoEntregaHoras,
            ahora = Instant.now(),
            zona = zona
        )
        val itemsValidados = actual.items.map { item ->
            val pastel = actual.pasteles.firstOrNull { it.id == item.pastelId }
            item.copy(errores = ValidadorNuevoPedido.item(item, pastel, config))
        }

        if (errorPasteleria != null ||
            erroresDireccion.hayErrores() ||
            erroresFecha.hayErrores() ||
            itemsValidados.any { it.errores.hayErrores() }
        ) {
            _uiState.update {
                it.copy(
                    errorPasteleria = errorPasteleria,
                    erroresDireccion = erroresDireccion,
                    erroresFecha = erroresFecha,
                    items = itemsValidados
                )
            }
            return
        }

        val pasteleriaId = actual.pasteleriaId ?: return
        val fecha = actual.fechaEntrega ?: return
        val hora = actual.horaEntrega ?: return

        _uiState.update {
            it.copy(
                enviando = true,
                subiendoImagenes = false,
                sugerenciasDireccion = emptyList(),
                errorGeneral = null,
                errorPasteleria = null,
                erroresDireccion = erroresDireccion,
                erroresFecha = erroresFecha,
                items = itemsValidados
            )
        }

        viewModelScope.launch {
            val idsImagenesPorUid = mutableMapOf<Int, Int>()
            val itemsConImagen = itemsValidados.filter {
                it.publicacionId == null && !it.imagenReferenciaUriLocal.isNullOrBlank()
            }

            if (itemsConImagen.isNotEmpty()) {
                _uiState.update { it.copy(subiendoImagenes = true) }
                for (item in itemsConImagen) {
                    val uri = item.imagenReferenciaUriLocal ?: continue
                    val cacheado = imagenesSubidasPorItem[item.uid]
                    if (cacheado != null && cacheado.first == uri) {
                        idsImagenesPorUid[item.uid] = cacheado.second
                    } else {
                        val subida = subirImagenUseCase(uri, PropositoImagen.REFERENCIA_PEDIDO)
                            .getOrElse { error ->
                                _uiState.update {
                                    it.copy(
                                        enviando = false,
                                        subiendoImagenes = false,
                                        errorGeneral = error.mensajeParaUsuario()
                                    )
                                }
                                return@launch
                            }
                        imagenesSubidasPorItem[item.uid] = uri to subida.id
                        idsImagenesPorUid[item.uid] = subida.id
                    }
                }
                _uiState.update { it.copy(subiendoImagenes = false) }
            }

            val nuevoPedido = NuevoPedido(
                pasteleriaId = pasteleriaId,
                fechaEntregaEsperada = fecha.atTime(hora, 0).atZone(zona).toInstant(),
                tipoEntrega = actual.tipoEntrega,
                direccionEntrega = ValidadorNuevoPedido.construirDireccionEntrega(
                    tipoEntrega = actual.tipoEntrega,
                    direccion = actual.direccionTexto,
                    referencias = actual.referenciasDireccion,
                    latitud = actual.latitud,
                    longitud = actual.longitud
                ),
                notasEntrega = actual.notas.trim().ifEmpty { null },
                items = itemsValidados.mapNotNull { item ->
                    ValidadorNuevoPedido.aNuevoItem(
                        item = item,
                        config = config,
                        imagenReferenciaId = idsImagenesPorUid[item.uid]
                    )
                }
            )

            crearPedidoUseCase(nuevoPedido).fold(
                onSuccess = { pedido ->
                    imagenesSubidasPorItem.clear()
                    _uiState.update { it.copy(enviando = false, pedidoCreadoId = pedido.id) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(enviando = false, errorGeneral = error.mensajeParaUsuario()) }
                }
            )
        }
    }

    fun consumirPedidoCreado() {
        _uiState.update { it.copy(pedidoCreadoId = null) }
    }

    // ---------------- Utilidades ----------------

    private fun actualizarItem(uid: Int, transformar: (ItemFormUi) -> ItemFormUi) {
        _uiState.update { s ->
            s.copy(
                items = s.items.map { if (it.uid == uid) transformar(it) else it },
                errorGeneral = null
            )
        }
    }

    private fun actualizarFila(uid: Int, filaUid: Int, transformar: (FilaDistribucionUi) -> FilaDistribucionUi) {
        actualizarItem(uid) { item ->
            item.copy(
                distribucion = item.distribucion.map { if (it.uid == filaUid) transformar(it) else it },
                errores = item.errores.copy(distribucion = null)
            )
        }
    }

    private companion object {
        const val DEBOUNCE_BUSQUEDA_MS = 400L
    }
}

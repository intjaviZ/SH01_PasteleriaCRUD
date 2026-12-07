package com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.model.Usuario
import com.javiviz.sh01_pasteleriacrud.core.ui.mensajeParaUsuario
import com.javiviz.sh01_pasteleriacrud.core.ui.validation.Validadores
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.NuevoMensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.usecase.EnviarMensajeContactoUseCase
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.usecase.ListarMensajesContactoUseCase
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.usecase.ObtenerContactoInfoUseCase
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.usecase.ListarPasteleriasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactoViewModel @Inject constructor(
    private val obtenerContactoInfoUseCase: ObtenerContactoInfoUseCase,
    private val enviarMensajeContactoUseCase: EnviarMensajeContactoUseCase,
    private val listarMensajesContactoUseCase: ListarMensajesContactoUseCase,
    private val listarPasteleriasUseCase: ListarPasteleriasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactoUiState())
    val uiState: StateFlow<ContactoUiState> = _uiState.asStateFlow()

    private var usuarioInicializado = false

    init {
        cargarInfoContacto()
        cargarHistorial()
    }

    fun inicializarConUsuario(usuario: Usuario) {
        if (usuarioInicializado) return
        usuarioInicializado = true

        _uiState.update { actual ->
            actual.copy(
                nombre = actual.nombre.ifBlank { usuario.nombre },
                email = actual.email.ifBlank { usuario.email },
                telefono = actual.telefono.ifBlank { usuario.telefono.orEmpty() }
            )
        }

        if (usuario.rol == Rol.CLIENTE) {
            cargarPastelerias()
        }
    }

    fun cargarInfoContacto() {
        _uiState.update { it.copy(cargandoInfo = true, errorInfo = null) }
        viewModelScope.launch {
            obtenerContactoInfoUseCase()
                .onSuccess { info ->
                    _uiState.update { it.copy(cargandoInfo = false, infoContacto = info, errorInfo = null) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(cargandoInfo = false, errorInfo = error.mensajeParaUsuario())
                    }
                }
        }
    }

    fun cargarHistorial() {
        _uiState.update { it.copy(cargandoHistorial = true, errorHistorial = null) }
        viewModelScope.launch {
            listarMensajesContactoUseCase()
                .onSuccess { lista ->
                    _uiState.update {
                        it.copy(cargandoHistorial = false, mensajes = lista, errorHistorial = null)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(cargandoHistorial = false, errorHistorial = error.mensajeParaUsuario())
                    }
                }
        }
    }

    private fun cargarPastelerias() {
        viewModelScope.launch {
            listarPasteleriasUseCase(limit = 50)
                .onSuccess { pagina ->
                    _uiState.update { it.copy(pastelerias = pagina.data) }
                }
        }
    }

    fun onNombreChange(valor: String) {
        _uiState.update {
            it.copy(nombre = valor.take(MAX_NOMBRE), nombreError = null, errorEnvio = null, mensajeExito = null)
        }
    }

    fun onEmailChange(valor: String) {
        _uiState.update {
            it.copy(email = valor.take(MAX_EMAIL), emailError = null, errorEnvio = null, mensajeExito = null)
        }
    }

    fun onTelefonoChange(valor: String) {
        val filtrado = valor.filter { it.isDigit() || it in "+- ()" }.take(MAX_TELEFONO)
        _uiState.update {
            it.copy(telefono = filtrado, telefonoError = null, errorEnvio = null, mensajeExito = null)
        }
    }

    fun onPasteleriaChange(pasteleriaId: Int?) {
        _uiState.update {
            it.copy(pasteleriaSeleccionadaId = pasteleriaId, errorEnvio = null, mensajeExito = null)
        }
    }

    fun onAsuntoChange(valor: String) {
        _uiState.update {
            it.copy(asunto = valor.take(MAX_ASUNTO), asuntoError = null, errorEnvio = null, mensajeExito = null)
        }
    }

    fun onMensajeChange(valor: String) {
        _uiState.update {
            it.copy(mensaje = valor.take(MAX_MENSAJE), mensajeError = null, errorEnvio = null, mensajeExito = null)
        }
    }

    fun onEnviarClick() {
        val actual = _uiState.value
        if (actual.enviando) return

        val nombreError = validarNombre(actual.nombre)
        val emailError = validarEmail(actual.email)
        val telefonoError = validarTelefonoOpcional(actual.telefono)
        val asuntoError = validarAsunto(actual.asunto)
        val mensajeError = validarMensaje(actual.mensaje)

        if (listOf(nombreError, emailError, telefonoError, asuntoError, mensajeError).any { it != null }) {
            _uiState.update {
                it.copy(
                    nombreError = nombreError,
                    emailError = emailError,
                    telefonoError = telefonoError,
                    asuntoError = asuntoError,
                    mensajeError = mensajeError
                )
            }
            return
        }

        _uiState.update { it.copy(enviando = true, errorEnvio = null, mensajeExito = null) }
        viewModelScope.launch {
            val solicitud = NuevoMensajeContacto(
                nombre = actual.nombre,
                email = actual.email,
                telefono = actual.telefono.takeIf { it.isNotBlank() },
                asunto = actual.asunto,
                mensaje = actual.mensaje,
                pasteleriaId = actual.pasteleriaSeleccionadaId
            )

            enviarMensajeContactoUseCase(solicitud)
                .onSuccess { creado ->
                    _uiState.update { estado ->
                        estado.copy(
                            enviando = false,
                            asunto = "",
                            mensaje = "",
                            pasteleriaSeleccionadaId = null,
                            errorEnvio = null,
                            mensajeExito = "Mensaje enviado correctamente. Te responderemos pronto.",
                            mensajes = listOf(creado) + estado.mensajes,
                            errorHistorial = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { estado -> aplicarErrorEnvio(estado, error) }
                }
        }
    }

    fun limpiarMensajeExito() {
        _uiState.update { it.copy(mensajeExito = null) }
    }

    private fun aplicarErrorEnvio(estado: ContactoUiState, error: Throwable): ContactoUiState {
        if (error is DomainError.SolicitudInvalida) {
            val campo = error.campos.firstOrNull()
            return when {
                error.codigo == "NOMBRE_INVALIDO" || campo == "nombre" ->
                    estado.copy(enviando = false, nombreError = error.detalle)
                error.codigo == "EMAIL_INVALIDO" || campo == "email" ->
                    estado.copy(enviando = false, emailError = error.detalle)
                error.codigo == "TELEFONO_INVALIDO" || campo == "telefono" ->
                    estado.copy(enviando = false, telefonoError = error.detalle)
                error.codigo == "ASUNTO_INVALIDO" || campo == "asunto" ->
                    estado.copy(enviando = false, asuntoError = error.detalle)
                error.codigo == "MENSAJE_INVALIDO" || campo == "mensaje" ->
                    estado.copy(enviando = false, mensajeError = error.detalle)
                else ->
                    estado.copy(enviando = false, errorEnvio = error.detalle)
            }
        }
        return estado.copy(enviando = false, errorEnvio = error.mensajeParaUsuario())
    }

    private fun validarNombre(valor: String): String? {
        val limpio = valor.trim()
        return when {
            limpio.isEmpty() -> "El nombre es obligatorio."
            limpio.length < MIN_NOMBRE -> "El nombre debe tener al menos $MIN_NOMBRE caracteres."
            limpio.length > MAX_NOMBRE -> "Máximo $MAX_NOMBRE caracteres."
            else -> null
        }
    }

    private fun validarEmail(valor: String): String? =
        Validadores.email(valor) ?: if (valor.trim().length > MAX_EMAIL) {
            "Máximo $MAX_EMAIL caracteres."
        } else {
            null
        }

    private fun validarTelefonoOpcional(valor: String): String? {
        val limpio = valor.trim()
        if (limpio.isEmpty()) return null
        val digitos = limpio.count { it.isDigit() }
        return when {
            limpio.length > MAX_TELEFONO -> "Máximo $MAX_TELEFONO caracteres."
            digitos < MIN_DIGITOS_TELEFONO -> "Ingresa un teléfono válido de al menos $MIN_DIGITOS_TELEFONO dígitos."
            else -> null
        }
    }

    private fun validarAsunto(valor: String): String? {
        val limpio = valor.trim()
        return when {
            limpio.isEmpty() -> "El asunto es obligatorio."
            limpio.length < MIN_ASUNTO -> "El asunto debe tener al menos $MIN_ASUNTO caracteres."
            limpio.length > MAX_ASUNTO -> "Máximo $MAX_ASUNTO caracteres."
            else -> null
        }
    }

    private fun validarMensaje(valor: String): String? {
        val limpio = valor.trim()
        return when {
            limpio.isEmpty() -> "El mensaje es obligatorio."
            limpio.length < MIN_MENSAJE -> "El mensaje debe tener al menos $MIN_MENSAJE caracteres."
            limpio.length > MAX_MENSAJE -> "Máximo $MAX_MENSAJE caracteres."
            else -> null
        }
    }

    companion object {
        const val MIN_NOMBRE = 2
        const val MAX_NOMBRE = 100
        const val MAX_EMAIL = 150
        const val MIN_DIGITOS_TELEFONO = 7
        const val MAX_TELEFONO = 20
        const val MIN_ASUNTO = 3
        const val MAX_ASUNTO = 120
        const val MIN_MENSAJE = 10
        const val MAX_MENSAJE = 1000
    }
}

package com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.ContactoInfo
import com.javiviz.sh01_pasteleriacrud.features.contacto.domain.model.MensajeContacto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria

data class ContactoUiState(
    val cargandoInfo: Boolean = true,
    val infoContacto: ContactoInfo? = null,
    val errorInfo: String? = null,
    val pastelerias: List<Pasteleria> = emptyList(),
    val pasteleriaSeleccionadaId: Int? = null,
    val nombre: String = "",
    val nombreError: String? = null,
    val email: String = "",
    val emailError: String? = null,
    val telefono: String = "",
    val telefonoError: String? = null,
    val asunto: String = "",
    val asuntoError: String? = null,
    val mensaje: String = "",
    val mensajeError: String? = null,
    val enviando: Boolean = false,
    val errorEnvio: String? = null,
    val mensajeExito: String? = null,
    val cargandoHistorial: Boolean = true,
    val mensajes: List<MensajeContacto> = emptyList(),
    val errorHistorial: String? = null
)

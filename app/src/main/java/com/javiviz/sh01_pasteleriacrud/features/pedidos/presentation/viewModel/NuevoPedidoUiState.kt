package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import java.math.BigDecimal
import java.time.LocalDate

data class FilaDistribucionUi(
    val uid: Int,
    val porcionesTorta: Int? = null,
    /** Texto porque el usuario lo escribe; se valida como entero >= 1. */
    val cantidad: String = "1"
)

data class ErroresItem(
    val pastel: String? = null,
    val relleno: String? = null,
    val porciones: String? = null,
    val colorPrimario: String? = null,
    val colorSecundario: String? = null,
    val dedicatoria: String? = null,
    val distribucion: String? = null,
    val origen: String? = null
) {
    fun hayErrores(): Boolean = listOf(
        pastel,
        relleno,
        porciones,
        colorPrimario,
        colorSecundario,
        dedicatoria,
        distribucion,
        origen
    ).any { it != null }
}

data class ItemFormUi(
    val uid: Int,
    val pastelId: Int? = null,
    val rellenoId: Int? = null,
    val porciones: Int? = null,
    /** Colores como hex ("#F7D774"). Opcionales si tiene publicacionId o imagenReferenciaUriLocal. */
    val colorPrimario: String = "",
    val colorSecundario: String = "",
    val dedicatoria: String = "",
    val publicacionId: Int? = null,
    val publicacionTitulo: String? = null,
    val publicacionImagenUrl: String? = null,
    val precioBasePublicacion: BigDecimal? = null,
    val imagenReferenciaUriLocal: String? = null,
    val dividirEnTortas: Boolean = false,
    val distribucion: List<FilaDistribucionUi> = emptyList(),
    val errores: ErroresItem = ErroresItem()
) {
    val coloresOpcionales: Boolean
        get() = publicacionId != null || !imagenReferenciaUriLocal.isNullOrBlank()

    fun sumaDistribucion(): Int =
        distribucion.sumOf { (it.porcionesTorta ?: 0) * (it.cantidad.toIntOrNull() ?: 0) }
}

data class ErroresFechaEntrega(
    val fecha: String? = null,
    val hora: String? = null
) {
    fun hayErrores(): Boolean = fecha != null || hora != null
}

data class ErroresDireccionEntrega(
    val direccion: String? = null,
    val referencias: String? = null,
    val ubicacion: String? = null
) {
    fun hayErrores(): Boolean = direccion != null || referencias != null || ubicacion != null
}

data class NuevoPedidoUiState(
    val cargandoCatalogo: Boolean = true,
    val errorCatalogo: String? = null,
    val pastelerias: List<Pasteleria> = emptyList(),
    val pasteles: List<PastelCatalogo> = emptyList(),
    val rellenos: List<Relleno> = emptyList(),
    val config: ConfiguracionTamanos? = null,

    /** Pastelería destino (obligatoria en v1.3; bloqueada si proviene de una publicación). */
    val pasteleriaId: Int? = null,
    val pasteleriaBloqueada: Boolean = false,
    val errorPasteleria: String? = null,

    /** Datos de entrega (RECOGER_EN_LOCAL vs DOMICILIO + buscador de direcciones / GPS). */
    val tipoEntrega: TipoEntrega = TipoEntrega.RECOGER_EN_LOCAL,
    val direccionTexto: String = "",
    val referenciasDireccion: String = "",
    /** Coordenadas guardadas internamente (nunca se exponen como números crudos al usuario). */
    val latitud: Double? = null,
    val longitud: Double? = null,
    val sugerenciasDireccion: List<SugerenciaDireccion> = emptyList(),
    val buscandoDirecciones: Boolean = false,
    val obteniendoUbicacion: Boolean = false,
    val errorUbicacion: String? = null,
    val erroresDireccion: ErroresDireccionEntrega = ErroresDireccionEntrega(),

    val fechaEntrega: LocalDate? = null,
    val horaEntrega: Int? = null,
    val erroresFecha: ErroresFechaEntrega = ErroresFechaEntrega(),
    val notas: String = "",
    val items: List<ItemFormUi> = listOf(ItemFormUi(uid = 0)),

    val enviando: Boolean = false,
    val subiendoImagenes: Boolean = false,
    val errorGeneral: String? = null,
    /** La pantalla lo consume una vez para navegar al detalle del pedido creado. */
    val pedidoCreadoId: Int? = null
) {
    val tieneImagenReferencia: Boolean
        get() = items.any { !it.imagenReferenciaUriLocal.isNullOrBlank() }

    /** Regla de negocio: el pedido pasa a cotización si es a domicilio O contiene imagen de referencia. */
    val requiereCotizacion: Boolean
        get() = tieneImagenReferencia || tipoEntrega == TipoEntrega.DOMICILIO

    val ubicacionConfirmada: Boolean
        get() = latitud != null && longitud != null

    /** Vista previa: null si el pedido requiere cotización (domicilio o imagen de referencia). */
    val totalEstimado: BigDecimal?
        get() {
            if (requiereCotizacion) return null
            return items.fold(BigDecimal.ZERO) { acumulado, item ->
                val porciones = item.porciones
                val precioPorcion = if (item.publicacionId != null && item.precioBasePublicacion != null) {
                    item.precioBasePublicacion
                } else {
                    pasteles.firstOrNull { it.id == item.pastelId }?.precioBasePorcion
                }
                if (precioPorcion != null && porciones != null) {
                    acumulado + precioPorcion.multiply(BigDecimal(porciones))
                } else {
                    acumulado
                }
            }
        }
}

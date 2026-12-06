package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.DireccionEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.DistribucionTorta
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoItemPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Reglas de negocio del contrato v1.3 validadas en el cliente antes de llamar a la API
 * (pastelería, domicilio/GPS, fechas, relleno, porciones, colores opcionales por origen y distribución).
 */
object ValidadorNuevoPedido {

    const val DIRECCION_MAX = 200
    const val REFERENCIAS_MAX = 200

    fun pasteleria(pasteleriaId: Int?): String? =
        if (pasteleriaId == null) "Selecciona la pastelería donde harás tu pedido." else null

    fun direccionEntrega(
        tipoEntrega: TipoEntrega,
        direccion: String,
        referencias: String,
        latitud: Double?,
        longitud: Double?
    ): ErroresDireccionEntrega {
        if (tipoEntrega != TipoEntrega.DOMICILIO) return ErroresDireccionEntrega()

        val dirLimpia = direccion.trim()
        val errorDireccion = when {
            dirLimpia.isEmpty() -> "Ingresa la dirección de entrega."
            dirLimpia.length > DIRECCION_MAX -> "Máximo $DIRECCION_MAX caracteres."
            else -> null
        }

        val errorReferencias = if (referencias.trim().length > REFERENCIAS_MAX) {
            "Máximo $REFERENCIAS_MAX caracteres."
        } else null

        val soloUnaCoordenada = (latitud == null) != (longitud == null)
        val fueraDeRango = (latitud != null && latitud !in -90.0..90.0) ||
            (longitud != null && longitud !in -180.0..180.0)
        val errorUbicacion = when {
            soloUnaCoordenada -> "Las coordenadas GPS deben incluir latitud y longitud juntas."
            fueraDeRango -> "Las coordenadas GPS no son válidas."
            else -> null
        }

        return ErroresDireccionEntrega(
            direccion = errorDireccion,
            referencias = errorReferencias,
            ubicacion = errorUbicacion
        )
    }

    fun construirDireccionEntrega(
        tipoEntrega: TipoEntrega,
        direccion: String,
        referencias: String,
        latitud: Double?,
        longitud: Double?
    ): DireccionEntrega? {
        if (tipoEntrega != TipoEntrega.DOMICILIO) return null
        val conCoords = latitud != null && longitud != null
        return DireccionEntrega(
            direccion = direccion.trim(),
            referencias = referencias.trim().ifEmpty { null },
            latitud = if (conCoords) latitud else null,
            longitud = if (conCoords) longitud else null
        )
    }

    fun fechaEntrega(
        fecha: LocalDate?,
        hora: Int?,
        margenHoras: Int,
        ahora: Instant,
        zona: ZoneId
    ): ErroresFechaEntrega {
        val errorFecha = if (fecha == null) "Selecciona la fecha de entrega." else null
        val errorHora = if (hora == null) "Selecciona la hora de entrega." else null
        if (fecha == null || hora == null) return ErroresFechaEntrega(errorFecha, errorHora)

        val entrega = fecha.atTime(hora, 0).atZone(zona).toInstant()
        val minimo = ahora.plus(Duration.ofHours(margenHoras.toLong()))
        return if (entrega.isBefore(minimo)) {
            ErroresFechaEntrega(fecha = "La entrega debe ser al menos $margenHoras horas después de ahora.")
        } else {
            ErroresFechaEntrega()
        }
    }

    fun item(item: ItemFormUi, pastel: PastelCatalogo?, config: ConfiguracionTamanos): ErroresItem {
        val porciones = item.porciones
        val multiploValido = config.multiplo > 0
        val mezclaOrigen = item.publicacionId != null && !item.imagenReferenciaUriLocal.isNullOrBlank()
        val requiereColores = !item.coloresOpcionales

        return ErroresItem(
            pastel = if (pastel == null) "Selecciona un pastel." else null,
            relleno = when {
                pastel == null -> null
                pastel.permiteRelleno && item.rellenoId == null -> "Selecciona un relleno."
                !pastel.permiteRelleno && item.rellenoId != null -> "Este pastel no admite relleno."
                else -> null
            },
            porciones = when {
                porciones == null -> "Selecciona las porciones."
                porciones < config.porcionesMinimas ||
                    porciones > config.porcionesMaximas ||
                    (multiploValido && porciones % config.multiplo != 0) ->
                    "Debe ser múltiplo de ${config.multiplo} entre ${config.porcionesMinimas} y ${config.porcionesMaximas}."
                else -> null
            },
            colorPrimario = if (requiereColores && item.colorPrimario.isBlank()) "Elige un color." else null,
            colorSecundario = if (requiereColores && item.colorSecundario.isBlank()) "Elige un color." else null,
            dedicatoria = if (item.dedicatoria.length > config.dedicatoriaMaxCaracteres) {
                "Máximo ${config.dedicatoriaMaxCaracteres} caracteres."
            } else null,
            distribucion = distribucion(item, porciones, config),
            origen = if (mezclaOrigen) {
                "No puedes combinar una publicación con una imagen de referencia en el mismo pastel."
            } else null
        )
    }

    private fun distribucion(item: ItemFormUi, porciones: Int?, config: ConfiguracionTamanos): String? {
        if (!item.dividirEnTortas || porciones == null || porciones < config.umbralDistribucion) return null
        if (item.distribucion.isEmpty()) return "Agrega al menos un tamaño de torta."

        var suma = 0
        for (fila in item.distribucion) {
            val porcionesTorta = fila.porcionesTorta ?: return "Elige las porciones de cada torta."
            val cantidad = fila.cantidad.toIntOrNull()
            if (cantidad == null || cantidad < 1) return "La cantidad de cada torta debe ser 1 o más."
            if (config.multiplo > 0 && porcionesTorta % config.multiplo != 0) {
                return "Las porciones de cada torta deben ser múltiplo de ${config.multiplo}."
            }
            suma += porcionesTorta * cantidad
        }
        return if (suma != porciones) "La suma de las tortas es $suma y debe ser $porciones." else null
    }

    /** Convierte el item del formulario al modelo que se envía. Solo se llama con items ya validados. */
    fun aNuevoItem(
        item: ItemFormUi,
        config: ConfiguracionTamanos,
        imagenReferenciaId: Int? = null
    ): NuevoItemPedido? {
        val pastelId = item.pastelId ?: return null
        val porciones = item.porciones ?: return null
        val requiereColores = !item.coloresOpcionales && imagenReferenciaId == null
        if (requiereColores && (item.colorPrimario.isBlank() || item.colorSecundario.isBlank())) return null

        val distribucion = if (item.dividirEnTortas && porciones >= config.umbralDistribucion) {
            item.distribucion.mapNotNull { fila ->
                val porcionesTorta = fila.porcionesTorta
                val cantidad = fila.cantidad.toIntOrNull()
                if (porcionesTorta != null && cantidad != null) DistribucionTorta(porcionesTorta, cantidad) else null
            }
        } else null

        return NuevoItemPedido(
            pastelId = pastelId,
            rellenoId = item.rellenoId,
            porcionesTotales = porciones,
            colorPrimario = item.colorPrimario.trim().ifEmpty { null },
            colorSecundario = item.colorSecundario.trim().ifEmpty { null },
            dedicatoria = item.dedicatoria.trim().ifEmpty { null },
            publicacionId = item.publicacionId,
            imagenReferenciaId = if (item.publicacionId == null) imagenReferenciaId else null,
            distribucion = distribucion
        )
    }
}

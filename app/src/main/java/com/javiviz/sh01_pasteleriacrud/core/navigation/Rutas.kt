package com.javiviz.sh01_pasteleriacrud.core.navigation

import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** Todas las rutas de la app en un solo lugar. */
object Rutas {

    // ----- Navegación raíz (sin drawer) -----
    const val LOGIN_PATRON = "login?registrado={registrado}"
    const val ARG_REGISTRADO = "registrado"
    fun login(registrado: Boolean = false) = "login?registrado=$registrado"

    const val SIGNUP = "signup"

    /** Contenedor autenticado: MainScreen con drawer y su propio NavHost. */
    const val MAIN = "main"

    // ----- Destinos dentro de MainScreen -----
    const val PUBLICACIONES = "publicaciones"
    const val CATALOGO = "catalogo"
    const val PEDIDOS = "pedidos"
    const val REPORTES = "reportes"
    const val CONTACTO = "contacto"

    // ----- Publicaciones (subpantallas) -----
    const val ARG_PUBLICACION_ID = "publicacionId"
    const val DETALLE_PUBLICACION_PATRON = "publicacion_detalle/{publicacionId}"
    fun detallePublicacion(id: Int) = "publicacion_detalle/$id"

    const val CREAR_PUBLICACION = "publicacion_nueva"
    const val EDITAR_PUBLICACION_PATRON = "publicacion_editar/{publicacionId}"
    fun editarPublicacion(id: Int) = "publicacion_editar/$id"

    // ----- Nuevo pedido (con precarga opcional desde una publicación) -----
    const val ARG_PASTELERIA_ID = "pasteleriaId"
    const val ARG_SABOR_ID = "saborId"
    const val ARG_PORCIONES = "porciones"
    const val ARG_PRECIO_BASE = "precioBase"
    const val ARG_PUBLICACION_TITULO = "publicacionTitulo"
    const val ARG_PUBLICACION_IMAGEN_URL = "publicacionImagenUrl"

    const val NUEVO_PEDIDO = "pedido_nuevo"
    const val NUEVO_PEDIDO_PATRON =
        "pedido_nuevo?pasteleriaId={pasteleriaId}&publicacionId={publicacionId}&saborId={saborId}&porciones={porciones}&precioBase={precioBase}&publicacionTitulo={publicacionTitulo}&publicacionImagenUrl={publicacionImagenUrl}"

    fun nuevoPedido(
        pasteleriaId: Int? = null,
        publicacionId: Int? = null,
        saborId: Int? = null,
        porciones: Int? = null,
        precioBase: String? = null,
        publicacionTitulo: String? = null,
        publicacionImagenUrl: String? = null
    ): String {
        val params = buildList {
            if (pasteleriaId != null) add("$ARG_PASTELERIA_ID=$pasteleriaId")
            if (publicacionId != null) add("$ARG_PUBLICACION_ID=$publicacionId")
            if (saborId != null) add("$ARG_SABOR_ID=$saborId")
            if (porciones != null) add("$ARG_PORCIONES=$porciones")
            if (!precioBase.isNullOrBlank()) add("$ARG_PRECIO_BASE=${codificar(precioBase)}")
            if (!publicacionTitulo.isNullOrBlank()) add("$ARG_PUBLICACION_TITULO=${codificar(publicacionTitulo)}")
            if (!publicacionImagenUrl.isNullOrBlank()) add("$ARG_PUBLICACION_IMAGEN_URL=${codificar(publicacionImagenUrl)}")
        }
        return if (params.isEmpty()) NUEVO_PEDIDO else "$NUEVO_PEDIDO?${params.joinToString("&")}"
    }

    const val ARG_PEDIDO_ID = "pedidoId"
    const val DETALLE_PEDIDO_PATRON = "pedido_detalle/{pedidoId}"
    fun detallePedido(id: Int) = "pedido_detalle/$id"

    /** Claves en el SavedStateHandle para avisar a listas/detalles que deben recargarse. */
    const val CLAVE_REFRESCAR_PEDIDOS = "refrescar_pedidos"
    const val CLAVE_REFRESCAR_PUBLICACIONES = "refrescar_publicaciones"
    const val CLAVE_REFRESCAR_DETALLE_PUBLICACION = "refrescar_detalle_publicacion"

    fun codificar(valor: String): String =
        URLEncoder.encode(valor, StandardCharsets.UTF_8.name())

    fun decodificar(valor: String): String =
        runCatching { URLDecoder.decode(valor, StandardCharsets.UTF_8.name()) }.getOrDefault(valor)
}

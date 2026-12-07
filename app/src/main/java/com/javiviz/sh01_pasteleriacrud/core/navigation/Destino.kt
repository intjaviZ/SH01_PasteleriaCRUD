package com.javiviz.sh01_pasteleriacrud.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.javiviz.sh01_pasteleriacrud.core.model.Rol

/**
 * Un destino de MainScreen y quién puede entrar.
 * Todos requieren sesión; rolesPermitidos restringe además por Rol.
 */
data class Destino(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector? = null,
    val rolesPermitidos: Set<Rol> = Rol.entries.toSet(),
    val enDrawer: Boolean = false,
    val rutaPatron: String? = null
) {
    fun permiteA(rol: Rol): Boolean = rol in rolesPermitidos

    fun coincideCon(rutaActual: String?): Boolean =
        rutaActual != null && (rutaActual == ruta || rutaActual == rutaPatron)
}

object Destinos {

    val Publicaciones = Destino(
        ruta = Rutas.PUBLICACIONES,
        titulo = "Publicaciones",
        icono = Icons.Default.PhotoLibrary,
        enDrawer = true
    )

    val DetallePublicacion = Destino(
        ruta = Rutas.DETALLE_PUBLICACION_PATRON,
        titulo = "Detalle de publicación"
    )

    val CrearPublicacion = Destino(
        ruta = Rutas.CREAR_PUBLICACION,
        titulo = "Nueva publicación",
        rolesPermitidos = setOf(Rol.REPOSTERA)
    )

    val EditarPublicacion = Destino(
        ruta = Rutas.EDITAR_PUBLICACION_PATRON,
        titulo = "Editar publicación",
        rolesPermitidos = setOf(Rol.REPOSTERA)
    )

    val Catalogo = Destino(
        ruta = Rutas.CATALOGO,
        titulo = "Catálogo",
        icono = Icons.Default.Star,
        enDrawer = true
    )

    val Pedidos = Destino(
        ruta = Rutas.PEDIDOS,
        titulo = "Pedidos",
        icono = Icons.Default.ShoppingCart,
        enDrawer = true
    )

    val NuevoPedido = Destino(
        ruta = Rutas.NUEVO_PEDIDO,
        rutaPatron = Rutas.NUEVO_PEDIDO_PATRON,
        titulo = "Nuevo pedido",
        icono = Icons.Default.Add,
        rolesPermitidos = setOf(Rol.CLIENTE),
        enDrawer = true
    )

    /** Ambos roles pueden verlo, pero no aparece en el drawer: se abre desde la lista de pedidos. */
    val DetallePedido = Destino(
        ruta = Rutas.DETALLE_PEDIDO_PATRON,
        titulo = "Detalle del pedido"
    )

    val Reportes = Destino(
        ruta = Rutas.REPORTES,
        titulo = "Reportes de ventas",
        icono = Icons.Default.DateRange,
        rolesPermitidos = setOf(Rol.REPOSTERA),
        enDrawer = true
    )

    val Contacto = Destino(
        ruta = Rutas.CONTACTO,
        titulo = "Contáctame",
        icono = Icons.Default.Email,
        enDrawer = true
    )

    val todos = listOf(
        Publicaciones,
        DetallePublicacion,
        CrearPublicacion,
        EditarPublicacion,
        Catalogo,
        Pedidos,
        NuevoPedido,
        DetallePedido,
        Reportes,
        Contacto
    )

    fun paraDrawer(rol: Rol): List<Destino> = todos.filter { it.enDrawer && it.permiteA(rol) }

    fun deRuta(ruta: String?): Destino? = todos.firstOrNull { it.coincideCon(ruta) }
}

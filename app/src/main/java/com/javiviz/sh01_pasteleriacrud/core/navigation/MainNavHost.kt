package com.javiviz.sh01_pasteleriacrud.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.javiviz.sh01_pasteleriacrud.core.model.Usuario
import com.javiviz.sh01_pasteleriacrud.features.catalogo.presentation.screens.CatalogoScreen
import com.javiviz.sh01_pasteleriacrud.features.contacto.presentation.screens.ContactoScreen
import com.javiviz.sh01_pasteleriacrud.features.main.presentation.components.RutaProtegida
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.screens.NuevoPedidoScreen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.screens.PedidoDetalleScreen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.screens.PedidosScreen
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.screens.FormularioPublicacionScreen
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.screens.PublicacionDetalleScreen
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.presentation.screens.PublicacionesScreen
import com.javiviz.sh01_pasteleriacrud.features.reportes.presentation.screens.ReportesScreen

/**
 * NavHost interno de MainScreen. Cada ruta pasa por RutaProtegida, que revisa el Rol.
 */
@Composable
fun MainNavHost(
    navController: NavHostController,
    usuario: Usuario,
    pedidoIdNotificacion: Int? = null,
    onPedidoNotificacionConsumido: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val rol = usuario.rol
    val volverAInicio: () -> Unit = {
        navController.popBackStack(Rutas.PEDIDOS, inclusive = false)
    }

    // Deep-link desde notificación push: abre pedido_detalle/{pedidoId} fresco y refresca la lista.
    LaunchedEffect(pedidoIdNotificacion) {
        val id = pedidoIdNotificacion ?: return@LaunchedEffect
        navController.marcarPedidosParaRefrescar()
        navController.navigate(Rutas.detallePedido(id)) {
            popUpTo(Rutas.PEDIDOS) { inclusive = false }
        }
        onPedidoNotificacionConsumido()
    }

    NavHost(
        navController = navController,
        startDestination = Rutas.PEDIDOS,
        modifier = modifier
    ) {
        composable(Rutas.PUBLICACIONES) { entry ->
            val refrescar by entry.savedStateHandle
                .getStateFlow(Rutas.CLAVE_REFRESCAR_PUBLICACIONES, false)
                .collectAsStateWithLifecycle()

            RutaProtegida(Destinos.Publicaciones, rol, volverAInicio) {
                PublicacionesScreen(
                    rol = rol,
                    pasteleriaNombre = usuario.pasteleriaNombre,
                    refrescar = refrescar,
                    onRefrescado = {
                        entry.savedStateHandle[Rutas.CLAVE_REFRESCAR_PUBLICACIONES] = false
                    },
                    onPublicacionClick = { id ->
                        navController.navigate(Rutas.detallePublicacion(id))
                    },
                    onNuevaPublicacion = {
                        navController.navigate(Rutas.CREAR_PUBLICACION)
                    }
                )
            }
        }

        composable(
            route = Rutas.DETALLE_PUBLICACION_PATRON,
            arguments = listOf(navArgument(Rutas.ARG_PUBLICACION_ID) { type = NavType.IntType })
        ) { entry ->
            val refrescar by entry.savedStateHandle
                .getStateFlow(Rutas.CLAVE_REFRESCAR_DETALLE_PUBLICACION, false)
                .collectAsStateWithLifecycle()

            RutaProtegida(Destinos.DetallePublicacion, rol, volverAInicio) {
                PublicacionDetalleScreen(
                    rol = rol,
                    refrescar = refrescar,
                    onRefrescado = {
                        entry.savedStateHandle[Rutas.CLAVE_REFRESCAR_DETALLE_PUBLICACION] = false
                    },
                    onPublicacionModificada = { navController.marcarPublicacionesParaRefrescar() },
                    onPedirEstePastel = { publicacion ->
                        navController.navigate(
                            Rutas.nuevoPedido(
                                pasteleriaId = publicacion.pasteleriaId,
                                publicacionId = publicacion.id,
                                saborId = publicacion.saborId,
                                porciones = publicacion.porciones,
                                precioBase = publicacion.precioBasePorcion.toPlainString(),
                                publicacionTitulo = publicacion.titulo,
                                publicacionImagenUrl = publicacion.imagenUrl
                            )
                        )
                    },
                    onEditarPublicacion = { id ->
                        navController.navigate(Rutas.editarPublicacion(id))
                    }
                )
            }
        }

        composable(Rutas.CREAR_PUBLICACION) {
            RutaProtegida(Destinos.CrearPublicacion, rol, volverAInicio) {
                FormularioPublicacionScreen(
                    onGuardadoExitoso = {
                        navController.marcarPublicacionesParaRefrescar()
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(
            route = Rutas.EDITAR_PUBLICACION_PATRON,
            arguments = listOf(navArgument(Rutas.ARG_PUBLICACION_ID) { type = NavType.IntType })
        ) {
            RutaProtegida(Destinos.EditarPublicacion, rol, volverAInicio) {
                FormularioPublicacionScreen(
                    onGuardadoExitoso = {
                        navController.marcarPublicacionesParaRefrescar()
                        navController.marcarDetallePublicacionParaRefrescar()
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Rutas.CATALOGO) {
            RutaProtegida(Destinos.Catalogo, rol, volverAInicio) {
                CatalogoScreen(
                    rol = rol,
                    onHacerPedido = { navController.navigate(Rutas.NUEVO_PEDIDO) }
                )
            }
        }

        composable(Rutas.PEDIDOS) { entry ->
            // Otras pantallas dejan aquí una marca cuando modifican un pedido; la lista la lee y se recarga.
            val refrescar by entry.savedStateHandle
                .getStateFlow(Rutas.CLAVE_REFRESCAR_PEDIDOS, false)
                .collectAsStateWithLifecycle()

            RutaProtegida(Destinos.Pedidos, rol, volverAInicio) {
                PedidosScreen(
                    rol = rol,
                    pasteleriaNombre = usuario.pasteleriaNombre,
                    refrescar = refrescar,
                    onRefrescado = { entry.savedStateHandle[Rutas.CLAVE_REFRESCAR_PEDIDOS] = false },
                    onPedidoClick = { id -> navController.navigate(Rutas.detallePedido(id)) },
                    onNuevoPedido = { navController.navigate(Rutas.NUEVO_PEDIDO) }
                )
            }
        }

        composable(
            route = Rutas.NUEVO_PEDIDO_PATRON,
            arguments = listOf(
                navArgument(Rutas.ARG_PASTELERIA_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(Rutas.ARG_PUBLICACION_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(Rutas.ARG_SABOR_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(Rutas.ARG_PORCIONES) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(Rutas.ARG_PRECIO_BASE) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(Rutas.ARG_PUBLICACION_TITULO) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(Rutas.ARG_PUBLICACION_IMAGEN_URL) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) {
            RutaProtegida(Destinos.NuevoPedido, rol, volverAInicio) {
                NuevoPedidoScreen(
                    onPedidoCreado = { id ->
                        navController.marcarPedidosParaRefrescar()
                        // El formulario sale del historial: al volver desde el detalle no reaparece.
                        navController.navigate(Rutas.detallePedido(id)) {
                            popUpTo(Rutas.NUEVO_PEDIDO_PATRON) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(
            route = Rutas.DETALLE_PEDIDO_PATRON,
            arguments = listOf(navArgument(Rutas.ARG_PEDIDO_ID) { type = NavType.IntType })
        ) {
            RutaProtegida(Destinos.DetallePedido, rol, volverAInicio) {
                PedidoDetalleScreen(
                    rol = rol,
                    onPedidoModificado = { navController.marcarPedidosParaRefrescar() }
                )
            }
        }

        composable(Rutas.REPORTES) {
            RutaProtegida(Destinos.Reportes, rol, volverAInicio) {
                ReportesScreen()
            }
        }

        composable(Rutas.CONTACTO) {
            RutaProtegida(Destinos.Contacto, rol, volverAInicio) {
                ContactoScreen(usuario = usuario)
            }
        }
    }
}

/** Si la lista de pedidos no está en el historial, no hay nada que refrescar. */
private fun NavHostController.marcarPedidosParaRefrescar() {
    runCatching {
        getBackStackEntry(Rutas.PEDIDOS).savedStateHandle[Rutas.CLAVE_REFRESCAR_PEDIDOS] = true
    }
}

private fun NavHostController.marcarPublicacionesParaRefrescar() {
    runCatching {
        getBackStackEntry(Rutas.PUBLICACIONES)
            .savedStateHandle[Rutas.CLAVE_REFRESCAR_PUBLICACIONES] = true
    }
}

private fun NavHostController.marcarDetallePublicacionParaRefrescar() {
    runCatching {
        previousBackStackEntry
            ?.savedStateHandle
            ?.set(Rutas.CLAVE_REFRESCAR_DETALLE_PUBLICACION, true)
    }
}

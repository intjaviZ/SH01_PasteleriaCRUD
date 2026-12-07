package com.javiviz.sh01_pasteleriacrud.features.main.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.BannerPermisoDenegado
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.EstadoPermiso
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.rememberControlPermisoNotificaciones
import com.javiviz.sh01_pasteleriacrud.core.model.Usuario
import com.javiviz.sh01_pasteleriacrud.core.navigation.Destinos
import com.javiviz.sh01_pasteleriacrud.core.navigation.MainNavHost
import com.javiviz.sh01_pasteleriacrud.features.main.presentation.components.DrawerContenido
import kotlinx.coroutines.launch

/** Contenedor autenticado: drawer lateral, permiso de notificaciones en contexto y Scaffold principal. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    usuario: Usuario,
    pedidoIdNotificacion: Int? = null,
    onPedidoNotificacionConsumido: () -> Unit = {},
    onPermisoNotificacionesConcedido: () -> Unit = {},
    onCerrarSesion: () -> Unit
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var permisoSolicitadoEstaSesion by rememberSaveable { mutableStateOf(false) }
    val permisoNotificaciones = rememberControlPermisoNotificaciones(
        onPermisoConcedido = onPermisoNotificacionesConcedido
    )

    // En Android 13+, solicitamos POST_NOTIFICATIONS en contexto al entrar autenticado.
    LaunchedEffect(permisoNotificaciones.estado, permisoSolicitadoEstaSesion) {
        if (!permisoSolicitadoEstaSesion && permisoNotificaciones.estado == EstadoPermiso.NO_SOLICITADO) {
            permisoSolicitadoEstaSesion = true
            permisoNotificaciones.solicitar()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    val destinoActual = Destinos.deRuta(rutaActual)
    val esSubpantalla = destinoActual != null && !destinoActual.enDrawer

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContenido(
                usuario = usuario,
                destinos = Destinos.paraDrawer(usuario.rol),
                rutaActual = rutaActual,
                onDestinoClick = { destino ->
                    scope.launch { drawerState.close() }
                    navController.navegarADestino(destino.ruta)
                },
                onCerrarSesion = {
                    scope.launch { drawerState.close() }
                    onCerrarSesion()
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(destinoActual?.titulo ?: "Pastelería") },
                    navigationIcon = {
                        if (esSubpantalla) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        } else {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                            }
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                BannerPermisoDenegado(
                    estado = permisoNotificaciones.estado,
                    mensajeRechazo = "Activa las notificaciones para recibir avisos de cotizaciones y entregas.",
                    mensajeRechazoPermanente = "Las notificaciones están desactivadas. Actívalas en Ajustes para recibir avisos de tus pedidos.",
                    onSolicitarDeNuevo = permisoNotificaciones.solicitar,
                    onAbrirAjustes = permisoNotificaciones.abrirAjustes,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                MainNavHost(
                    navController = navController,
                    usuario = usuario,
                    pedidoIdNotificacion = pedidoIdNotificacion,
                    onPedidoNotificacionConsumido = onPedidoNotificacionConsumido,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Navegación entre secciones del drawer: conserva el estado de cada una y evita duplicados. */
private fun NavHostController.navegarADestino(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

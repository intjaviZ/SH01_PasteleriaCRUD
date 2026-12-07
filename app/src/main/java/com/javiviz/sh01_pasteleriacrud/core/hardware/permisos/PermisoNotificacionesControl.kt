package com.javiviz.sh01_pasteleriacrud.core.hardware.permisos

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.fcm.NotificacionSistemaHelper

@Immutable
class ControlPermisoNotificaciones(
    val estado: EstadoPermiso,
    val solicitar: () -> Unit,
    val abrirAjustes: () -> Unit
)

/**
 * Maneja la solicitud en runtime de `POST_NOTIFICATIONS` en Android 13+ (API 33+),
 * con soporte para rechazo simple, rechazo permanente (enlace a Ajustes) y refresco en `ON_RESUME`.
 */
@Composable
fun rememberControlPermisoNotificaciones(
    onPermisoConcedido: () -> Unit = {}
): ControlPermisoNotificaciones {
    val context = LocalContext.current
    val onConcedidoActual by rememberUpdatedState(onPermisoConcedido)

    var estado by remember {
        mutableStateOf(
            if (NotificacionSistemaHelper.tienePermisoNotificaciones(context)) {
                EstadoPermiso.CONCEDIDO
            } else {
                EstadoPermiso.NO_SOLICITADO
            }
        )
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (NotificacionSistemaHelper.tienePermisoNotificaciones(context)) {
            if (estado != EstadoPermiso.CONCEDIDO) {
                estado = EstadoPermiso.CONCEDIDO
                onConcedidoActual()
            }
        } else if (estado == EstadoPermiso.CONCEDIDO) {
            estado = EstadoPermiso.NO_SOLICITADO
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido || NotificacionSistemaHelper.tienePermisoNotificaciones(context)) {
            estado = EstadoPermiso.CONCEDIDO
            onConcedidoActual()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val activity = context.encontrarActivity()
            val puedeMostrarExplicacion = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            estado = if (puedeMostrarExplicacion) {
                EstadoPermiso.RECHAZADO
            } else {
                EstadoPermiso.RECHAZADO_PERMANENTEMENTE
            }
        }
    }

    return remember(estado, context, launcher) {
        ControlPermisoNotificaciones(
            estado = estado,
            solicitar = {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    NotificacionSistemaHelper.tienePermisoNotificaciones(context)
                ) {
                    estado = EstadoPermiso.CONCEDIDO
                    onConcedidoActual()
                } else {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            abrirAjustes = { context.abrirAjustesDeApp() }
        )
    }
}

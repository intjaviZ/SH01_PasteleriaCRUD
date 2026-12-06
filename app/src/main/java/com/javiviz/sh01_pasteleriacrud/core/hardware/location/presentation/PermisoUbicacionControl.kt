package com.javiviz.sh01_pasteleriacrud.core.hardware.location.presentation

import android.Manifest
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
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.EstadoPermiso
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.abrirAjustesDeApp
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.encontrarActivity
import com.javiviz.sh01_pasteleriacrud.core.hardware.permisos.tienePermisoUbicacion

@Immutable
class ControlPermisoUbicacion(
    val estado: EstadoPermiso,
    val solicitar: () -> Unit,
    val abrirAjustes: () -> Unit
)

/**
 * Encapsula la solicitud en runtime de `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`,
 * distinguiendo rechazo simple vs rechazo permanente y actualizando el estado al volver de Ajustes.
 */
@Composable
fun rememberControlPermisoUbicacion(
    onPermisoConcedido: () -> Unit
): ControlPermisoUbicacion {
    val context = LocalContext.current
    val onConcedidoActual by rememberUpdatedState(onPermisoConcedido)

    var estado by remember {
        mutableStateOf(
            if (context.tienePermisoUbicacion()) EstadoPermiso.CONCEDIDO else EstadoPermiso.NO_SOLICITADO
        )
    }

    // Si el usuario habilita el permiso desde Ajustes y vuelve a la app, el estado se sincroniza.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (context.tienePermisoUbicacion()) {
            estado = EstadoPermiso.CONCEDIDO
        } else if (estado == EstadoPermiso.CONCEDIDO) {
            estado = EstadoPermiso.NO_SOLICITADO
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        val concedido = resultados[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            resultados[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            context.tienePermisoUbicacion()

        if (concedido) {
            estado = EstadoPermiso.CONCEDIDO
            onConcedidoActual()
        } else {
            val activity = context.encontrarActivity()
            val puedeMostrarExplicacion = activity != null && (
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            estado = if (puedeMostrarExplicacion) {
                EstadoPermiso.RECHAZADO
            } else {
                EstadoPermiso.RECHAZADO_PERMANENTEMENTE
            }
        }
    }

    return remember(estado, context, launcher) {
        ControlPermisoUbicacion(
            estado = estado,
            solicitar = {
                if (context.tienePermisoUbicacion()) {
                    estado = EstadoPermiso.CONCEDIDO
                    onConcedidoActual()
                } else {
                    launcher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            abrirAjustes = { context.abrirAjustesDeApp() }
        )
    }
}

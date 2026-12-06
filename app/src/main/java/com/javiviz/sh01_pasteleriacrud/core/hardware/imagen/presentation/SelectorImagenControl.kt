package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

@Immutable
class SelectorImagenControl(
    val abrirGaleria: () -> Unit
)

/**
 * Envuelve el Android Photo Picker (`PickVisualMedia`, solo imágenes) para seleccionar fotos
 * de galería sin solicitar permisos invasivos de almacenamiento.
 */
@Composable
fun rememberSelectorImagen(
    onImagenSeleccionada: (uriString: String) -> Unit
): SelectorImagenControl {
    val onSeleccionActual by rememberUpdatedState(onImagenSeleccionada)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSeleccionActual(uri.toString())
        }
    }

    return remember(launcher) {
        SelectorImagenControl(
            abrirGaleria = {
                launcher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        )
    }
}

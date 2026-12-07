package com.javiviz.sh01_pasteleriacrud

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiviz.sh01_pasteleriacrud.core.navigation.AppNavHost
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.fcm.NotificacionSistemaHelper
import com.javiviz.sh01_pasteleriacrud.ui.theme.SH01_PasteleriaCRUDTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val pedidoIdNotificacion = MutableStateFlow<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        procesarIntentNotificacion(intent)
        enableEdgeToEdge()
        setContent {
            SH01_PasteleriaCRUDTheme {
                val pedidoPendiente by pedidoIdNotificacion.collectAsStateWithLifecycle()
                AppNavHost(
                    pedidoIdNotificacion = pedidoPendiente,
                    onPedidoNotificacionConsumido = { pedidoIdNotificacion.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarIntentNotificacion(intent)
    }

    private fun procesarIntentNotificacion(intent: Intent?) {
        val pedidoId = NotificacionSistemaHelper.extraerPedidoIdDeIntent(intent) ?: return
        pedidoIdNotificacion.value = pedidoId
        NotificacionSistemaHelper.limpiarExtrasDeNotificacion(intent)
    }
}

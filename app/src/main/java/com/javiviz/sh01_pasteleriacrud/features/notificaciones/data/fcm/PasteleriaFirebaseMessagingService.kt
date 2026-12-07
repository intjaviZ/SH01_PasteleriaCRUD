package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.fcm

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.javiviz.sh01_pasteleriacrud.core.storage.TokenProvider
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.usecase.RegistrarTokenDispositivoUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Servicio FCM inyectado por Hilt:
 *  - `onRegistered` / `onNewToken`: re-registra el token en la API si existe una sesión activa.
 *  - `onMessageReceived`: muestra la notificación local con deep-link hacia `pedido_detalle/{pedidoId}`.
 */
@AndroidEntryPoint
class PasteleriaFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var registrarTokenDispositivoUseCase: RegistrarTokenDispositivoUseCase

    @Inject
    lateinit var tokenProvider: TokenProvider

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onRegistered(token: String) {
        super.onRegistered(token)
        registrarTokenSiHaySesion(token)
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        registrarTokenSiHaySesion(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val payload = NotificacionPayloadParser.parsear(
            data = message.data,
            tituloNotificacion = message.notification?.title,
            cuerpoNotificacion = message.notification?.body
        ) ?: return

        NotificacionSistemaHelper.mostrarNotificacionPedido(
            context = applicationContext,
            payload = payload
        )
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun registrarTokenSiHaySesion(token: String) {
        if (token.isBlank()) return
        serviceScope.launch {
            if (tokenProvider.obtenerToken() != null) {
                runCatching { registrarTokenDispositivoUseCase(token) }
            }
        }
    }
}

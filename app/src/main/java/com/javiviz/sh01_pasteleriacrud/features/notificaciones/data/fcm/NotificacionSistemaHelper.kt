package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.fcm

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.javiviz.sh01_pasteleriacrud.MainActivity
import com.javiviz.sh01_pasteleriacrud.R
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.domain.model.NotificacionPedidoPayload

/** Crea el NotificationChannel de importancia alta, muestra avisos locales y lee extras de deep-link. */
object NotificacionSistemaHelper {

    const val CHANNEL_ID = "pasteleria_pedidos_channel"
    private const val CHANNEL_NAME = "Actualizaciones de pedidos"
    private const val CHANNEL_DESC = "Avisos de nuevos pedidos, cotizaciones, entregas y cancelaciones."

    fun crearCanal(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val canal = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESC
            enableVibration(true)
        }
        manager.createNotificationChannel(canal)
    }

    fun tienePermisoNotificaciones(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Extrae `pedido_id` desde:
     *  - Nuestro PendingIntent (notificación generada en primer plano), o
     *  - El intent directo del sistema FCM (notificación tocada desde segundo plano / app cerrada).
     */
    fun extraerPedidoIdDeIntent(intent: Intent?): Int? {
        val extras = intent?.extras ?: return null
        val comoTexto = extras.getString(NotificacionPayloadParser.CLAVE_PEDIDO_ID)
            ?.trim()
            ?.toIntOrNull()
        if (comoTexto != null && comoTexto > 0) return comoTexto

        val comoEntero = extras.getInt(NotificacionPayloadParser.CLAVE_PEDIDO_ID, -1)
        return comoEntero.takeIf { it > 0 }
    }

    fun limpiarExtrasDeNotificacion(intent: Intent?) {
        intent?.removeExtra(NotificacionPayloadParser.CLAVE_PEDIDO_ID)
        intent?.removeExtra(NotificacionPayloadParser.CLAVE_TIPO)
        intent?.removeExtra(NotificacionPayloadParser.CLAVE_ESTADO)
    }

    @SuppressLint("MissingPermission")
    fun mostrarNotificacionPedido(
        context: Context,
        payload: NotificacionPedidoPayload
    ) {
        if (!tienePermisoNotificaciones(context)) return

        crearCanal(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NotificacionPayloadParser.CLAVE_PEDIDO_ID, payload.pedidoId.toString())
            payload.tipo?.let { putExtra(NotificacionPayloadParser.CLAVE_TIPO, it.name) }
            payload.estado?.let { putExtra(NotificacionPayloadParser.CLAVE_ESTADO, it) }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            payload.pedidoId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(payload.titulo)
            .setContentText(payload.cuerpo)
            .setStyle(NotificationCompat.BigTextStyle().bigText(payload.cuerpo))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(payload.pedidoId, notificacion)
        }
    }
}

package com.example.tecnoescapebike

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class NotificacionPago {

    fun mostrar(contexto: Context, titulo: String, texto: String) {
        // Permiso de notificaciones
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val canalId = "tienda"
        val gestor = contexto.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Desde Android 8 las notificaciones necesitan un canal
        if (Build.VERSION.SDK_INT >= 26) {
            val canal = NotificationChannel(
                canalId, "Avisos de la tienda", NotificationManager.IMPORTANCE_DEFAULT
            )
            gestor.createNotificationChannel(canal)
        }

        // Al tocar la notificación se abre la pantalla Pedidos
        val intent = Intent(contexto, PedidosActivity::class.java)
        val pendiente = PendingIntent.getActivity(contexto, 1, intent, PendingIntent.FLAG_IMMUTABLE)

        val notificacion = NotificationCompat.Builder(contexto, canalId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setAutoCancel(true)
            .setContentIntent(pendiente)
            .build()

        gestor.notify(System.currentTimeMillis().toInt(), notificacion)
    }
}